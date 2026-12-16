
package com.lovable.lovable_ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Schema(
        name = "ChatSessionId",
        description = "Composite identifier for a chat session, consisting of project ID and user ID."
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode
@Embeddable
public class ChatSessionId implements Serializable {

    @Schema(
            description = "Unique identifier of the project associated with the chat session",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    private UUID projectId;

    @Schema(
            description = "Unique identifier of the user who owns the chat session",
            example = "123e4567-e89b-12d3-a456-426614174000"
    )
    private UUID userId;
}
