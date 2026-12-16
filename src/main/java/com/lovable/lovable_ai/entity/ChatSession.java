
package com.lovable.lovable_ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Schema(
        name = "ChatSession",
        description = "Represents a chat session associated with a specific project and user, including creation, update, and soft-deletion timestamps."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
@Table(name = "chat_sessions")
@Builder
@Entity
public class ChatSession {

    @Schema(
            description = "Composite primary key containing project ID and user ID",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @EmbeddedId
    ChatSessionId id;

    @Schema(
            description = "Project associated with this chat session"
    )
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("projectId")
    @JoinColumn(name = "project_id", nullable = false, updatable = false)
    Project project;

    @Schema(
            description = "User who owns this chat session"
    )
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    User user;

    // String title;

    @Schema(
            description = "Timestamp when the chat session was created",
            accessMode = Schema.AccessMode.READ_ONLY,
            example = "2026-12-16T12:30:00Z"
    )
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    Instant createdAt;

    @Schema(
            description = "Timestamp when the chat session was last updated",
            accessMode = Schema.AccessMode.READ_ONLY,
            example = "2026-12-16T13:45:00Z"
    )
    @UpdateTimestamp
    Instant updatedAt;

    @Schema(
            description = "Timestamp when the chat session was soft deleted. Null indicates an active session.",
            example = "2026-12-16T14:00:00Z",
            nullable = true
    )
    Instant deletedAt;
}
