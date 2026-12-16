package com.lovable.lovable_ai.constants;

/**
 * Represents the lifecycle status of a user's subscription.
 *
 * These statuses help track subscription payments, renewals,
 * cancellations, and incomplete billing operations.
 */
public enum SubscriptionStatus {

    /**
     * Subscription is active and provides access to its plan features.
     */
    ACTIVE,

    /**
     * Subscription is in a trial period.
     */
    TRAILING,

    /**
     * Subscription has been canceled.
     */
    CANCELED,

    /**
     * Payment for the subscription is overdue or unsuccessful.
     */
    PAST_DUE,

    /**
     * Subscription creation or initial payment is incomplete.
     */
    INCOMPLETE
}