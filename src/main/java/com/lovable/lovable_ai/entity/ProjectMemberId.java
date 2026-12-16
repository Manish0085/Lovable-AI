
package com.lovable.lovable_ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Embeddable;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Schema(
        name = "ProjectMemberId",
        description = "Composite primary key identifying a project membership using the project ID and user ID."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
@Embeddable
public class ProjectMemberId {

    @Schema(
            description = "Unique identifier of the project",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    UUID projectId;

    @Schema(
            description = "Unique identifier of the user who belongs to the project",
            example = "123e4567-e89b-12d3-a456-426614174000"
    )
    UUID userId;
}
