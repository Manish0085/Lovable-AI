package com.lovable.lovable_ai.dto.chat;

import com.lovable.lovable_ai.constants.MessageRole;
import com.lovable.lovable_ai.entity.ChatEvent;
import com.lovable.lovable_ai.entity.ChatSession;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChatResponse (

        UUID id,

        ChatSession chatSession,

        String content,


        List<ChatEventResponse> events,

        MessageRole role,  // USER, ASSISTANT

        String toolCalls, // JSON Array of tools called
        Integer tokensUsed,

        Instant createdAt

) {


}
