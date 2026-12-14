package com.lovable.lovable_ai.service;

import com.lovable.lovable_ai.constants.SubscriptionStatus;
import com.lovable.lovable_ai.dto.subscription.CheckoutRequest;
import com.lovable.lovable_ai.dto.subscription.CheckoutResponse;
import com.lovable.lovable_ai.dto.subscription.PortalResponse;
import com.lovable.lovable_ai.dto.subscription.SubscriptionResponse;

import java.time.Instant;
import java.util.UUID;

public interface SubscriptionService {

    SubscriptionResponse getMySubscription();


    void activateSubscription(UUID userId, UUID planId, String subscriptionId, String customerId);

    void updateSubscription(String gatewaySubscriptionId, SubscriptionStatus status, Instant periodStart, Instant periodEnd, Boolean cancelAtPeriodEnd, UUID planId);

    void cancelSubscription(String gatewaySubscriptionId);

    void renewSubscriptionPeriod(String subId, Instant periodStart, Instant periodEnd);

    void markSubscriptionPastDue(String subId);

    boolean canCreateNewProject();



}
