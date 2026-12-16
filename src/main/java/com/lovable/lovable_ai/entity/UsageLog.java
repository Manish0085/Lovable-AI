
package com.lovable.lovable_ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.UUID;

@Schema(
        name = "UsageLog",
        description = "Tracks daily AI token consumption for a user, ensuring one usage record per user per date."
)
@Entity
@Table(
        name = "usage_logs",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user_id", "date"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UsageLog {

    @Schema(
            description = "Unique identifier of the usage log",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Schema(
            description = "Unique identifier of the user whose usage is being tracked",
            example = "123e4567-e89b-12d3-a456-426614174000",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Column(name = "user_id", nullable = false)
    UUID userId;

    @Schema(
            description = "Date on which the token consumption was recorded",
            example = "2026-12-16",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Column(nullable = false)
    LocalDate date;

    @Schema(
            description = "Total number of AI tokens consumed by the user on the specified date",
            example = "15000"
    )
    Integer tokensUsed;
}
