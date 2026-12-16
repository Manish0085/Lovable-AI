
package com.lovable.lovable_ai.dto.chat;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(
        name = "ChatRequest",
        description = "Request payload for sending a message to the AI assistant within a specific project."
)
public record ChatRequest(

        @Schema(
                description = "Message or prompt submitted by the user",
                example = "Create a Spring Boot REST API for user authentication.",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String message,

        @Schema(
                description = "Unique identifier of the project associated with the chat",
                example = "550e8400-e29b-41d4-a716-446655440000",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        UUID projectId

) {
}
