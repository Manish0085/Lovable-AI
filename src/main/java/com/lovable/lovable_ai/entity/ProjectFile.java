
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
        name = "ProjectFile",
        description = "Represents a file associated with a project, including its storage path, storage key, and creation and update timestamps."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
@Entity
@Builder
public class ProjectFile {

    @Schema(
            description = "Unique identifier of the project file",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @Id
    @GeneratedValue
    UUID id;

    @Schema(
            description = "Project to which this file belongs"
    )
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    Project project;

    @Schema(
            description = "File path relative to the project root directory",
            example = "src/main/java/com/example/Application.java",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Column(nullable = false)
    String path;

    @Schema(
            description = "Unique storage key used to identify the file in the configured storage system",
            example = "projects/550e8400/files/Application.java"
    )
    String storageKey;

    @Schema(
            description = "Timestamp when the project file was created",
            example = "2026-12-16T12:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @CreationTimestamp
    Instant createdAt;

    @Schema(
            description = "Timestamp when the project file was last updated",
            example = "2026-12-16T13:45:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @UpdateTimestamp
    Instant updatedAt;

    // User createdBy;
    // User updatedBy;
}
