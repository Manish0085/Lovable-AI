package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.ChatMessage;
import com.lovable.lovable_ai.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

/**
 * Repository for managing ChatMessage entities.
 *
 * Provides database operations for retrieving and managing
 * messages associated with AI chat sessions.
 */
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    /**
     * Retrieves all messages belonging to a chat session,
     * including their associated events.
     *
     * Messages are ordered chronologically by creation time.
     *
     * @param chatSession chat session whose messages are requested
     * @return messages with their associated events
     */
    @Query("""
            SELECT DISTINCT m
            FROM ChatMessage m
            LEFT JOIN FETCH m.events e
            WHERE m.chatSession = :chatSession
            ORDER BY m.createdAt ASC, e.sequenceOrder ASC
            """)
    List<ChatMessage> findByChatSession(ChatSession chatSession);
}