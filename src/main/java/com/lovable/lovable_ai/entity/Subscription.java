
package com.lovable.lovable_ai.entity;

import com.lovable.lovable_ai.constants.SubscriptionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Schema(
        name = "Subscription",
        description = "Represents a user's subscription to a pricing plan, including subscription status, payment gateway details, billing period, and cancellation settings."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Schema(
            description = "Unique identifier of the subscription",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Schema(
            description = "User who owns this subscription"
    )
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "user_id")
    User user;

    @Schema(
            description = "Pricing plan associated with this subscription"
    )
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "plan_id")
    Plan plan;

    @Schema(
            description = "Current status of the subscription",
            example = "ACTIVE"
    )
    @Enumerated(EnumType.STRING)
    SubscriptionStatus status;

    // String stripeCustomerID;

    @Schema(
            description = "Subscription identifier provided by the payment gateway (Stripe)",
            example = "sub_1AbCdEfGhIjKlMnO"
    )
    String stripeSubscriptionId;

    @Schema(
            description = "Start timestamp of the current billing period",
            example = "2026-12-01T00:00:00Z"
    )
    Instant currentPeriodStart;

    @Schema(
            description = "End timestamp of the current billing period",
            example = "2027-01-01T00:00:00Z"
    )
    Instant currentPeriodEnd;

    @Schema(
            description = "Indicates whether the subscription will be cancelled at the end of the current billing period",
            example = "false"
    )
    Boolean cancelAtPeriodEnd;

    @Schema(
            description = "Timestamp when the subscription record was created",
            example = "2026-12-16T12:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @CreationTimestamp
    Instant createdAt;

    @Schema(
            description = "Timestamp when the subscription record was last updated",
            example = "2026-12-16T13:45:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @UpdateTimestamp
    Instant updatedAt;
}
