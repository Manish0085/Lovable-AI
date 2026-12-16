package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.constants.SubscriptionStatus;
import com.lovable.lovable_ai.dto.subscription.CheckoutRequest;
import com.lovable.lovable_ai.dto.subscription.CheckoutResponse;
import com.lovable.lovable_ai.dto.subscription.PortalResponse;
import com.lovable.lovable_ai.entity.Plan;
import com.lovable.lovable_ai.entity.User;
import com.lovable.lovable_ai.exception.BadRequestException;
import com.lovable.lovable_ai.exception.ResourceNotFoundException;
import com.lovable.lovable_ai.repository.PlanRepository;
import com.lovable.lovable_ai.repository.UserRepository;
import com.lovable.lovable_ai.security.AuthUtil;
import com.lovable.lovable_ai.service.PaymentProcessor;
import com.lovable.lovable_ai.service.SubscriptionService;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Slf4j
public class StripePaymentProcessorImpl implements PaymentProcessor {

    AuthUtil authUtil;
    PlanRepository planRepository;
    UserRepository userRepository;
    SubscriptionService subscriptionService;

    @NonFinal
//    @Value("${client.url:http://localhost:8080}")
    String frontendUrl = "http://localhost:8080";

    @Override
    public CheckoutResponse createCheckoutSessionUrl(CheckoutRequest request) {
        Plan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new ResourceNotFoundException("PLAN_NOT_FOUND", "Plan with Id " + request.planId() + " not found"));
        UUID userId = authUtil.getCurrentUserId();
        User user = getUser(userId);
        var params =
                SessionCreateParams.builder()
                        .addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setPrice(plan.getStripePlanId())
                                    .setQuantity(1L)
                                    .build()
                        )
                        .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                        .setSubscriptionData(
                                new SessionCreateParams.SubscriptionData.Builder()
                                        .setBillingMode(SessionCreateParams.SubscriptionData.BillingMode.builder()
                                                .setType(SessionCreateParams.SubscriptionData.BillingMode.Type.FLEXIBLE)
                                                .build())
                                        .build()
                        )
                        .setSuccessUrl(frontendUrl + "/success.html?session_id={CHECKOUT_SESSION_ID}")
                        .setCancelUrl(frontendUrl + "/cancel.html")
                        .putMetadata("user_id", userId.toString())
                        .putMetadata("plan_id", plan.getId().toString());


        try {
            String stripeCustomerId = user.getStripeCustomerId();
            if (stripeCustomerId == null || stripeCustomerId.isEmpty()) {
                params.setCustomerEmail(user.getUsername());
            } else {
                params.setCustomer(stripeCustomerId);
            }

            Session session = Session.create(params.build());
            return new CheckoutResponse(session.getUrl());
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public PortalResponse openCustomerPortal() {
        UUID userId = authUtil.getCurrentUserId();
        User user = getUser(userId);

        String stripeCustomerId = user.getStripeCustomerId();
        if(stripeCustomerId == null || stripeCustomerId.isEmpty()) {
            throw new BadRequestException("User does not have a Stripe Customer Id, userId: " + userId);
        }

        try {
            var portalSession = com.stripe.model.billingportal.Session.create(
                    com.stripe.param.billingportal.SessionCreateParams.builder()
                            .setCustomer(stripeCustomerId)
                            .setReturnUrl(frontendUrl)
                            .build()
            );
            return new PortalResponse(portalSession.getUrl());
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void handleWebhookEvent(String type, StripeObject stripeObject, Map<String, String> metaData) {
        log.info("Handling stripe event: {}", type);

        switch (type) {
            case "checkout.session.completed" -> handleCheckoutSessionCompleted((Session) stripeObject, metaData);  // One-time, on checkout completed
            case "customer.subscription.updated" -> handleCustomerSubscriptionUpdated((Subscription) stripeObject); // when user cancels, upgrades or any updates
            case "customer.subscription.deleted" -> handleCustomerSubscriptionDeleted((Subscription) stripeObject); // when subscription ends
            case "invoice.paid" -> handleInvoicePaid((Invoice) stripeObject); // when invoice is paid
            case "invoice.payment_failed" -> handleInvoicePaymentFailed((Invoice) stripeObject); // when invoice is not paid
            default -> log.debug("Ignoring the event: {}", type);
        }
    }



    private void handleCheckoutSessionCompleted(Session session, Map<String, String> metadata) {

        if (session == null) {
            log.info("Session object is null inside handleCheckoutSessionCompleted");
            return;
        }
        UUID userId = UUID.fromString(metadata.get("user_id"));
        UUID planId = UUID.fromString(metadata.get("plan_id"));

        String subscriptionId = session.getSubscription();
        String customerId = session.getCustomer();

        User user = getUser(userId);
        if (user.getStripeCustomerId() == null) {
            user.setStripeCustomerId(customerId);
            userRepository.save(user);
        }

        subscriptionService.activateSubscription(userId, planId, subscriptionId, customerId);
    }


    private void handleCustomerSubscriptionUpdated(Subscription subscription) {
        if (subscription == null) {
            log.info("Subscription object is null inside handleCustomerSubscriptionUpdated");
            return;
        }

        SubscriptionStatus status = mapStripeStatusToEnum(subscription.getStatus());
        if (status == null) {
            log.warn("Unknown status '{}' for subscription {}", subscription.getStatus(), subscription.getId());
            return;
        }

        SubscriptionItem item = subscription.getItems().getData().get(0);
        Instant periodStart = toInstant(item.getCurrentPeriodStart());
        Instant periodEnd = toInstant(item.getCurrentPeriodEnd());

        UUID planId = resolvePlanId(item.getPrice());

        subscriptionService.updateSubscription(
            subscription.getId(), status, periodStart, periodEnd,
                subscription.getCancelAtPeriodEnd(), planId
        );
    }


    private void handleCustomerSubscriptionDeleted(Subscription subscription) {
        if (subscription == null) {
            log.info("Subscription object is null");
            return;
        }
        subscriptionService.cancelSubscription(subscription.getId());
    }

    private void handleInvoicePaid(Invoice invoice) {
        String subId = extractSubscriptionId(invoice);
        if (subId == null) return;

        try {
            Subscription subscription = Subscription.retrieve(subId);
            var item = subscription.getItems().getData().get(0);

            Instant periodStart = toInstant(item.getCurrentPeriodStart());
            Instant periodEnd = toInstant(item.getCurrentPeriodEnd() );

            subscriptionService.renewSubscriptionPeriod(subId, periodStart, periodEnd);

        } catch (StripeException ex) {
            throw new RuntimeException(ex);
        }
    }

    private void handleInvoicePaymentFailed(Invoice invoice) {
        String subId = extractSubscriptionId(invoice);
        if (subId == null) return;

        subscriptionService.markSubscriptionPastDue(subId);
    }

    public User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUN", "User not found with Id: " + userId));
    }

    private SubscriptionStatus mapStripeStatusToEnum(String status) {
        return switch (status) {
            case "active" -> SubscriptionStatus.ACTIVE;
            case "trialing" -> SubscriptionStatus.TRAILING;
            case "past_due" -> SubscriptionStatus.PAST_DUE;
            case "incomplete" -> SubscriptionStatus.INCOMPLETE;
            default -> {
                log.warn("Unmapped Stripe status: {}", status);
                yield null;
            }
        };
    }

    private Instant toInstant(Long epoch) {
        return epoch != null? Instant.ofEpochSecond(epoch): null;
    }

    private UUID resolvePlanId(Price price) {
        if (price == null || price.getId() == null)  return null;
        return planRepository.findByStripePlanId(price.getId())
                .map(Plan::getId)
                .orElse(null);
    }

      private String extractSubscriptionId(Invoice invoice) {
        var parent = invoice.getParent();
        if(parent == null) {
            return null;
        }

        var subDetails = parent.getSubscriptionDetails();
        if (subDetails == null) return null;

        return subDetails.getSubscription();
      }
}
