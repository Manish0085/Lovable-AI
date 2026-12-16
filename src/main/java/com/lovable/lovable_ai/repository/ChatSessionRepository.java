package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.ChatSession;
import com.lovable.lovable_ai.entity.ChatSessionId;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing ChatSession entities.
 *
 * Provides standard CRUD operations for chat sessions,
 * using a composite primary key consisting of project ID and user ID.
 */
public interface ChatSessionRepository
        extends JpaRepository<ChatSession, ChatSessionId> {
}