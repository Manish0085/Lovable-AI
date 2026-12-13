package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.constants.SubscriptionStatus;
import com.lovable.lovable_ai.dto.subscription.CheckoutRequest;
import com.lovable.lovable_ai.dto.subscription.CheckoutResponse;
import com.lovable.lovable_ai.dto.subscription.PortalResponse;
import com.lovable.lovable_ai.dto.subscription.SubscriptionResponse;
import com.lovable.lovable_ai.service.SubscriptionService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {


    @Override
    public SubscriptionResponse getMySubscription() {
        return null;
    }


    @Override
    public void activateSubscription(UUID userId, UUID planId, String subscriptionId, String customerId) {

    }

    @Override
    public void updateSubscription(String subscriptionId, SubscriptionStatus status, Instant periodStart, Instant periodEnd, Boolean cancelAtPeriodEnd, UUID planId) {

    }

    @Override
    public void cancelSubscription(String subscriptionId) {

    }

    @Override
    public void renewSubscriptionPeriod(String subId, Instant periodStart, Instant periodEnd) {

    }

    @Override
    public void markSubscriptionPastDue(String subId) {

    }


}
