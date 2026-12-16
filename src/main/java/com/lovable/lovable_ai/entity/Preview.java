
package com.lovable.lovable_ai.entity;

import com.lovable.lovable_ai.constants.PreviewStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Schema(
        name = "Preview",
        description = "Represents a project preview environment, including its Kubernetes namespace, pod details, preview URL, lifecycle status, and timestamps."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
public class Preview {

    @Schema(
            description = "Unique identifier of the preview environment",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    UUID id;

    @Schema(
            description = "Project associated with this preview environment"
    )
    Project project;

    @Schema(
            description = "Kubernetes namespace where the preview environment is deployed",
            example = "project-preview-namespace"
    )
    String namespace;

    @Schema(
            description = "Name of the Kubernetes pod running the preview",
            example = "preview-pod-7f8d9c6b5-x2k9m"
    )
    String podName;

    @Schema(
            description = "URL used to access the deployed project preview",
            example = "https://preview.example.com"
    )
    String previewUrl;

    @Schema(
            description = "Current lifecycle status of the preview environment",
            example = "RUNNING"
    )
    PreviewStatus status;

    @Schema(
            description = "Timestamp when the preview environment started",
            example = "2026-12-16T12:30:00Z"
    )
    Instant startedAt;

    @Schema(
            description = "Timestamp when the preview record was created",
            example = "2026-12-16T12:00:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant createdAt;

    @Schema(
            description = "Timestamp when the preview environment was terminated",
            example = "2026-12-16T14:30:00Z",
            nullable = true
    )
    Instant terminatedAt;
}
