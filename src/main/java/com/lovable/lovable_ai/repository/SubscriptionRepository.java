package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.constants.SubscriptionStatus;
import com.lovable.lovable_ai.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Repository for managing user subscriptions.
 *
 * Provides database operations for retrieving subscriptions,
 * checking subscription existence, and looking up Stripe subscriptions.
 */
public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    /**
     * Retrieves a user's subscription matching any of the supplied statuses.
     *
     * @param userId user identifier
     * @param statuses subscription statuses to search for
     * @return matching subscription, if available
     */
    Optional<Subscription> findByUserIdAndStatusIn(
            UUID userId,
            Set<SubscriptionStatus> statuses
    );

    /**
     * Checks whether a subscription exists with the given Stripe subscription ID.
     *
     * @param subscriptionId Stripe subscription identifier
     * @return true if the subscription exists
     */
    boolean existsByStripeSubscriptionId(String subscriptionId);

    /**
     * Retrieves a subscription using its Stripe subscription ID.
     *
     * @param stripeSubscriptionId Stripe subscription identifier
     * @return matching subscription, if available
     */
    Optional<Subscription> findByStripeSubscriptionId(String stripeSubscriptionId);
}