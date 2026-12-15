package com.lovable.lovable_ai.controller;

import com.lovable.lovable_ai.dto.chat.ChatRequest;
import com.lovable.lovable_ai.dto.chat.ChatResponse;
import com.lovable.lovable_ai.service.AiGenerationService;
import com.lovable.lovable_ai.service.ChatService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatController {

    AiGenerationService aiGenerationService;
    ChatService chatService;


    @PostMapping(value = "/api/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamChat(
            @RequestBody ChatRequest chatRequest
    ) {
        return aiGenerationService.streamResponse(chatRequest.message(), chatRequest.projectId())
                .map(data -> ServerSentEvent.<String>builder()
                        .data(data)
                        .build());
    }

    @GetMapping(value = "/projects/{projectId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<List<ChatResponse>> getChatHistory(
            @PathVariable UUID projectId
    ) {
        return ResponseEntity.ok(chatService.getProjectChatHistory(projectId));
    }
}
