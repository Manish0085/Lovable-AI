package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.ChatSession;
import com.lovable.lovable_ai.entity.ChatSessionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, ChatSessionId> {
}
