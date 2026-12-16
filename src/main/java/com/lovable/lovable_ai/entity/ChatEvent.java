
package com.lovable.lovable_ai.entity;

import com.lovable.lovable_ai.constants.ChatEventType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Schema(
        name = "ChatEvent",
        description = "Represents an individual event associated with a chat message, including its type, sequence, content, and optional file information."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Table(name = "chat_events")
@Entity
public class ChatEvent {

    @Schema(description = "Unique identifier of the chat event", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Schema(description = "Chat message associated with this event")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    ChatMessage chatMessage;

    @Schema(description = "Type of chat event", example = "MESSAGE_CREATED")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    ChatEventType type;

    @Schema(description = "Sequence number determining the order of events", example = "1")
    @Column(nullable = false)
    Integer sequenceOrder;

    @Schema(description = "Text content of the event", example = "Hello! How can I help you?")
    @Column(columnDefinition = "text")
    String content;

    @Schema(description = "Path of the edited file, null when no file is associated", example = "/files/updated-file.java", nullable = true)
    String filePath;

    @Schema(description = "Additional event metadata in text format", example = "{\"source\":\"AI\",\"status\":\"completed\"}")
    @Column(columnDefinition = "text")
    String metadata;
}
