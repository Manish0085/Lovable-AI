package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.ChatMessage;
import com.lovable.lovable_ai.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    @Query("""
        SELECT  DISTINCT m FROM ChatMessage m
        LEFT JOIN FETCH m.events e
        WHERE m.chatSession = :chatSession
        ORDER BY m.createdAt ASC, e.sequenceOrder ASC
        """)
    List<ChatMessage> findByChatSession(ChatSession chatSession);
}
