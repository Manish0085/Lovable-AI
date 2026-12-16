
package com.lovable.lovable_ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Schema(
        name = "Project",
        description = "Represents a user project with visibility settings, creation and update timestamps, and soft-delete support."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Entity
@Table(
        name = "projects",
        indexes = {
                @Index(name = "idx_projects_updated_at_desc", columnList = "updated_at DESC, deleted_at"),
                @Index(name = "idx_project_deleted_at", columnList = "deleted_at")
        }
)
public class Project {

    @Schema(
            description = "Unique identifier of the project",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Schema(
            description = "Name of the project",
            example = "AI Code Assistant",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Column(nullable = false)
    String name;

    @Schema(
            description = "Indicates whether the project is publicly accessible",
            example = "false"
    )
    Boolean isPublic = false;

    @Schema(
            description = "Timestamp when the project was created",
            example = "2026-12-16T12:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @CreationTimestamp
    Instant createAt;

    @Schema(
            description = "Timestamp when the project was last updated",
            example = "2026-12-16T13:45:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @UpdateTimestamp
    Instant updatedAt;

    @Schema(
            description = "Timestamp when the project was soft deleted. Null indicates that the project is active.",
            example = "2026-12-16T14:00:00Z",
            nullable = true
    )
    Instant deletedAt;
}
