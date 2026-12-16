package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.ChatEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repository for managing ChatEvent entities.
 *
 * Provides standard CRUD operations for chat events,
 * including persistence, retrieval, deletion, and updates.
 */
public interface ChatEventRepository extends JpaRepository<ChatEvent, UUID> {
}