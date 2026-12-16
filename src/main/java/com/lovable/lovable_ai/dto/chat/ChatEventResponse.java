
package com.lovable.lovable_ai.dto.chat;

import com.lovable.lovable_ai.constants.ChatEventType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(
        name = "ChatEventResponse",
        description = "Response containing details of a chat event, including its type, sequence order, content, file information, and metadata."
)
public record ChatEventResponse(

        @Schema(
                description = "Unique identifier of the chat event",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID id,

        @Schema(
                description = "Type of chat event",
                example = "MESSAGE_CREATED"
        )
        ChatEventType type,

        @Schema(
                description = "Sequence number indicating the event order",
                example = "1"
        )
        Integer sequenceOrder,

        @Schema(
                description = "Content associated with the chat event",
                example = "Generating project files..."
        )
        String content,

        @Schema(
                description = "Path of the edited file. Null if no file was edited.",
                example = "src/main/java/Application.java",
                nullable = true
        )
        String filePath,

        @Schema(
                description = "Additional event metadata in string format",
                example = "{\"status\":\"completed\",\"language\":\"java\"}",
                nullable = true
        )
        String metadata

) {
}
