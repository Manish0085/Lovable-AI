
package com.lovable.lovable_ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Schema(
        name = "Plan",
        description = "Represents a subscription plan with project limits, AI usage limits, preview limits, and Stripe integration details."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
@Entity
public class Plan {

    @Schema(
            description = "Unique identifier of the subscription plan",
            accessMode = Schema.AccessMode.READ_ONLY,
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Schema(
            description = "Name of the subscription plan",
            example = "PRO"
    )
    String name;

    @Schema(
            description = "Unique Stripe price or plan identifier associated with this plan",
            example = "price_1AbCdEfGhIjKlMnO"
    )
    @Column(unique = true)
    String stripePlanId;

    @Schema(
            description = "Maximum number of projects allowed under this plan",
            example = "10"
    )
    Integer maxProjects;

    @Schema(
            description = "Maximum number of AI tokens allowed per day",
            example = "100000"
    )
    Integer maxTokenPerDay;

    @Schema(
            description = "Maximum number of previews allowed under this plan",
            example = "50"
    )
    Integer maxPreviews;

    @Schema(
            description = "Indicates whether the plan provides unlimited AI usage",
            example = "false"
    )
    Boolean unlimitedAi;

    @Schema(
            description = "Indicates whether the subscription plan is currently active",
            example = "true"
    )
    Boolean active;
}
