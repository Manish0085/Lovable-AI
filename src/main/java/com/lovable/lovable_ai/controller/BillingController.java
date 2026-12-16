
package com.lovable.lovable_ai.controller;

import com.lovable.lovable_ai.dto.subscription.*;
import com.lovable.lovable_ai.service.PaymentProcessor;
import com.lovable.lovable_ai.service.PlanService;
import com.lovable.lovable_ai.service.SubscriptionService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Validated
@Slf4j
@Tag(
        name = "Billing & Subscription",
        description = "APIs for subscription management, pricing plans, Stripe checkout, customer portal, and payment webhooks."
)
public class BillingController {

    PlanService planService;
    SubscriptionService subscriptionService;
    PaymentProcessor paymentProcessor;

    @NonFinal
    @Value("${stripe.webhook.secret}")
    String webhookSecret;

    @Operation(
            summary = "Get all active plans",
            description = "Retrieves all currently active subscription plans available to users."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Active plans retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/api/plans")
    public ResponseEntity<List<PlanResponse>> getAllPlans() {

        log.debug("Fetching all active subscription plans");

        List<PlanResponse> plans = planService.getAllActivePlans();

        log.debug("Successfully retrieved {} active subscription plans", plans.size());

        return ResponseEntity.ok(plans);
    }

    @Operation(
            summary = "Get current user's subscription",
            description = "Retrieves the subscription details of the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subscription retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Subscription not found")
    })
    @GetMapping("/api/me/subscription")
    public ResponseEntity<SubscriptionResponse> getMySubscription() {

        log.debug("Fetching subscription for authenticated user");

        SubscriptionResponse response = subscriptionService.getMySubscription();

        log.debug("Successfully retrieved current user's subscription");

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Create checkout session",
            description = "Creates a Stripe checkout session for purchasing a subscription plan.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Checkout session created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid checkout request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Unable to create checkout session")
    })
    @PostMapping("/api/payments/checkout")
    public ResponseEntity<CheckoutResponse> createCheckoutResponse(
            @RequestBody @Valid CheckoutRequest request
    ) {

        log.info("Creating Stripe checkout session");

        CheckoutResponse response = paymentProcessor.createCheckoutSessionUrl(request);

        log.info("Stripe checkout session created successfully");

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Open Stripe customer portal",
            description = "Creates a Stripe customer portal session for managing an existing subscription.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer portal session created successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Unable to create customer portal session")
    })
    @PostMapping("/api/payments/portal")
    public ResponseEntity<PortalResponse> openCustomerPortal() {

        log.info("Creating Stripe customer portal session");

        PortalResponse response = paymentProcessor.openCustomerPortal();

        log.info("Stripe customer portal session created successfully");

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Handle Stripe payment webhook",
            description = "Receives and verifies Stripe webhook events, then processes subscription and payment-related events. This endpoint is called directly by Stripe and does not require JWT authentication."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Webhook processed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid Stripe signature or webhook payload"),
            @ApiResponse(responseCode = "500", description = "Webhook processing failed")
    })
    @PostMapping("/webhooks/payment")
    public ResponseEntity<String> handlePaymentWebhooks(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader
    ) {

        log.debug("Received Stripe webhook request");

        try {

            // Verify Stripe webhook signature
            Event event = Webhook.constructEvent(
                    payload,
                    sigHeader,
                    webhookSecret
            );

            log.info("Verified Stripe webhook event: {}", event.getType());

            // Deserialize Stripe event object
            EventDataObjectDeserializer deserializer =
                    event.getDataObjectDeserializer();

            StripeObject stripeObject = deserializer.getObject()
                    .orElseGet(() -> {
                        log.warn(
                                "Standard deserialization unavailable for Stripe event: {}. Attempting fallback deserialization.",
                                event.getType()
                        );

                        try {
                            return deserializer.deserializeUnsafe();
                        } catch (Exception ex) {
                            throw new IllegalStateException(
                                    "Unable to deserialize Stripe webhook event",
                                    ex
                            );
                        }
                    });

            if (stripeObject == null) {
                log.warn(
                        "Stripe event object is empty. Event type: {}",
                        event.getType()
                );

                return ResponseEntity.badRequest()
                        .body("Unable to deserialize webhook event");
            }

            // Extract metadata when the event contains a Checkout Session
            Map<String, String> metaData = new HashMap<>();

            if (stripeObject instanceof Session session
                    && session.getMetadata() != null) {

                metaData = session.getMetadata();
            }

            // Process webhook event
            paymentProcessor.handleWebhookEvent(
                    event.getType(),
                    stripeObject,
                    metaData
            );

            log.info(
                    "Successfully processed Stripe webhook event: {}",
                    event.getType()
            );

            return ResponseEntity.ok("Webhook processed successfully");

        } catch (SignatureVerificationException ex) {

            log.warn("Stripe webhook signature verification failed");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid webhook signature");

        } catch (IllegalStateException ex) {

            log.error("Failed to deserialize Stripe webhook event", ex);

            return ResponseEntity.badRequest()
                    .body("Invalid webhook payload");

        } catch (Exception ex) {

            log.error("Unexpected error while processing Stripe webhook", ex);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Webhook processing failed");
        }
    }
}
