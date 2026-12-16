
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
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Handles chat-related operations, including retrieving project chat history.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final AuthUtil authUtil;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMapper chatMapper;

    /**
     * Retrieves the authenticated user's chat history for a project.
     *
     * @param projectId project identifier
     * @return list of chat messages, or an empty list if no session exists
     */
    @Override
    @Transactional(readOnly = true)
    public List<ChatResponse> getProjectChatHistory(UUID projectId) {

        UUID userId = authUtil.getCurrentUserId();

        log.debug(
                "Fetching chat history for project: {}",
                projectId
        );

        ChatSessionId sessionId = new ChatSessionId(projectId, userId);

        ChatSession chatSession = chatSessionRepository.findById(sessionId)
                .orElse(null);

        if (chatSession == null) {
            log.debug(
                    "No chat session found for project: {}",
                    projectId
            );

            return List.of();
        }

        List<ChatMessage> chatMessages =
                chatMessageRepository.findByChatSession(chatSession);

        List<ChatResponse> responses =
                chatMapper.fromListOfChatMessage(chatMessages);

        log.debug(
                "Chat history retrieved successfully. Project: {}, Message count: {}",
                projectId,
                responses.size()
        );

        return responses;
    }
}
