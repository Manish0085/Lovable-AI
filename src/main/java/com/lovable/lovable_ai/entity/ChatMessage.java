
package com.lovable.lovable_ai.entity;

import com.lovable.lovable_ai.constants.MessageRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Schema(
        name = "ChatMessage",
        description = "Represents a message exchanged between a user and an AI assistant within a chat session."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Entity
public class ChatMessage {

    @Schema(
            description = "Unique identifier of the chat message",
            accessMode = Schema.AccessMode.READ_ONLY,
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Schema(description = "Chat session to which this message belongs")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
            @JoinColumn(name = "project_id", referencedColumnName = "project_id", nullable = false),
            @JoinColumn(name = "user_id", referencedColumnName = "user_Id", nullable = false)
    })
    ChatSession chatSession;

    @Schema(
            description = "Text content of the chat message",
            example = "Explain how Spring Boot dependency injection works."
    )
    @Column(columnDefinition = "text")
    String content;

    @Schema(
            description = "List of events associated with this message, ordered by sequence number",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @OneToMany(
            mappedBy = "chatMessage",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    @OrderBy("sequenceOrder ASC")
    List<ChatEvent> events;

    @Schema(
            description = "Role of the message sender",
            example = "USER",
            allowableValues = {"USER", "ASSISTANT"}
    )
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    MessageRole role;

    @Schema(
            description = "JSON array containing details of tools invoked during message processing",
            example = "[{\"name\":\"search\",\"arguments\":{\"query\":\"Spring Boot\"}}]"
    )
    String toolCalls;

    @Schema(
            description = "Number of tokens consumed while processing the message",
            example = "250"
    )
    Integer tokensUsed = 0;

    @Schema(
            description = "Timestamp when the message was created",
            accessMode = Schema.AccessMode.READ_ONLY,
            example = "2026-12-16T12:30:00Z"
    )
    @CreationTimestamp
    Instant createdAt;
}
