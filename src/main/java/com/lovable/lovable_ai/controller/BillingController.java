package com.lovable.lovable_ai.controller;

import com.lovable.lovable_ai.dto.subscription.*;
import com.lovable.lovable_ai.service.PaymentProcessor;
import com.lovable.lovable_ai.service.PlanService;
import com.lovable.lovable_ai.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Validated
public class BillingController {

    PlanService planService;
    SubscriptionService subscriptionService;

    PaymentProcessor paymentProcessor;

    @GetMapping("/api/plans")
    public ResponseEntity<List<PlanResponse>> getAllPlans() {
        return ResponseEntity
                .ok(planService.getAllActivePlans());
    }

    @GetMapping("/api/me/subscription")
    public ResponseEntity<SubscriptionResponse> getMySubscription() {

        return ResponseEntity
                .ok(subscriptionService.getMySubscription());
    }

    @PostMapping("/api/payments/checkout")
    public ResponseEntity<CheckoutResponse> createCheckoutResponse(@RequestBody @Valid CheckoutRequest request) {

        return ResponseEntity
                .ok(paymentProcessor.createCheckoutSessionUrl(request));
    }

    @PostMapping("/api/payments/portal")
    public ResponseEntity<PortalResponse> openCustomerPortal(@RequestBody @Valid CheckoutRequest request) {
        return ResponseEntity
                .ok(paymentProcessor.openCustomerPortal());
    }
}
