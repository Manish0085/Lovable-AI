package com.lovable.lovable_ai.service;

import com.lovable.lovable_ai.dto.subscription.CheckoutRequest;
import com.lovable.lovable_ai.dto.subscription.CheckoutResponse;
import com.lovable.lovable_ai.dto.subscription.PortalResponse;
import com.stripe.model.StripeObject;

import java.util.Map;

public interface PaymentProcessor {

    CheckoutResponse createCheckoutSessionUrl(CheckoutRequest request);

    PortalResponse openCustomerPortal();

    void handleWebhookEvent(String type, StripeObject stripeObject, Map<String, String> metaData);
}
