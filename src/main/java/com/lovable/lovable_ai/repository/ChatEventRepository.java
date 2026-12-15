package com.lovable.lovable_ai.repository;

import com.lovable.lovable_ai.entity.ChatEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;


@Repository
public interface ChatEventRepository extends JpaRepository<ChatEvent, UUID> {
}
