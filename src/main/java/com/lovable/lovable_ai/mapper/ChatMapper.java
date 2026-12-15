package com.lovable.lovable_ai.mapper;

import com.lovable.lovable_ai.dto.chat.ChatResponse;
import com.lovable.lovable_ai.entity.ChatMessage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring ")
public interface ChatMapper {

    List<ChatResponse> fromListOfChatMessage(List<ChatMessage> chatMessages);
}
