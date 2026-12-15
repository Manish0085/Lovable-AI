package com.lovable.lovable_ai.dto.chat;

import com.lovable.lovable_ai.constants.ChatEventType;
import com.lovable.lovable_ai.constants.MessageRole;
import com.lovable.lovable_ai.entity.ChatEvent;
import com.lovable.lovable_ai.entity.ChatMessage;
import com.lovable.lovable_ai.entity.ChatSession;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChatEventResponse(

        UUID id,
        ChatEventType type,
        Integer sequenceOrder,
        String content,
        String filePath, // NULL unless any file edited
        String metadata

) {


}
