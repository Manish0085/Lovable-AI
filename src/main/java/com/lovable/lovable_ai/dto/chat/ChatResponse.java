
package com.lovable.lovable_ai.dto.chat;

import com.lovable.lovable_ai.constants.MessageRole;
import com.lovable.lovable_ai.entity.ChatSession;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Schema(
        name = "ChatResponse",
        description = "Response containing the details of a chat message, including its session, content, associated events, sender role, tool calls, token usage, and creation timestamp."
)
public record ChatResponse(

        @Schema(
                description = "Unique identifier of the chat message",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID id,

        @Schema(
                description = "Chat session associated with this message"
        )
        ChatSession chatSession,

        @Schema(
                description = "Text content of the chat message",
                example = "Hello! How can I help you today?"
        )
        String content,

        @Schema(
                description = "List of events associated with this chat message, ordered by sequence number"
        )
        List<ChatEventResponse> events,

        @Schema(
                description = "Role of the message sender",
                example = "ASSISTANT"
        )
        MessageRole role,

        @Schema(
                description = "JSON array containing details of tools invoked during message processing",
                example = "[{\"name\":\"search\",\"arguments\":{\"query\":\"Spring Boot\"}}]"
        )
        String toolCalls,

        @Schema(
                description = "Number of tokens consumed while processing the message",
                example = "250"
        )
        Integer tokensUsed,

        @Schema(
                description = "Timestamp when the chat message was created",
                example = "2026-12-16T12:30:00Z"
        )
        Instant createdAt

) {
}
