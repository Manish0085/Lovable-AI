package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.dto.chat.ChatResponse;
import com.lovable.lovable_ai.entity.ChatMessage;
import com.lovable.lovable_ai.entity.ChatSession;
import com.lovable.lovable_ai.entity.ChatSessionId;
import com.lovable.lovable_ai.mapper.ChatMapper;
import com.lovable.lovable_ai.repository.ChatMessageRepository;
import com.lovable.lovable_ai.repository.ChatSessionRepository;
import com.lovable.lovable_ai.security.AuthUtil;
import com.lovable.lovable_ai.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final AuthUtil authUtil;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMapper chatMapper;
    @Override
    public List<ChatResponse> getProjectChatHistory(UUID projectId) {
        UUID userId = authUtil.getCurrentUserId();


        ChatSession chatSession = chatSessionRepository.getReferenceById(
                new ChatSessionId(projectId, userId)
        );

        List<ChatMessage> chatMessages = chatMessageRepository.findByChatSession(chatSession);
        return chatMapper.fromListOfChatMessage(chatMessages);
    }
}
