package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.constants.SubscriptionStatus;
import com.lovable.lovable_ai.dto.subscription.SubscriptionResponse;
import com.lovable.lovable_ai.entity.Plan;
import com.lovable.lovable_ai.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    /*
    * Get the current Active Subscription
    * */
    Optional<Subscription > findByUserIdAndStatusIn(UUID userId, Set<SubscriptionStatus> statuses);

    boolean existsByStripeSubscriptionId(String subscriptionId);

    Optional<Subscription> findByStripeSubscriptionId(String gatewaySubscriptionId);
}
