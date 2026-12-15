package com.lovable.lovable_ai.service;

import com.lovable.lovable_ai.dto.chat.ChatResponse;

import java.util.List;
import java.util.UUID;

public interface ChatService {

    List<ChatResponse> getProjectChatHistory(UUID projectId);


}
