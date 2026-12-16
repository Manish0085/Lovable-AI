
package com.lovable.lovable_ai.controller;

import com.lovable.lovable_ai.dto.chat.ChatRequest;
import com.lovable.lovable_ai.dto.chat.ChatResponse;
import com.lovable.lovable_ai.service.AiGenerationService;
import com.lovable.lovable_ai.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(
        name = "Chat",
        description = "APIs for AI-powered project conversations, streaming responses, and chat history management."
)
public class ChatController {

    AiGenerationService aiGenerationService;
    ChatService chatService;

    @Operation(
            summary = "Stream AI chat response",
            description = "Sends a user message to the AI assistant and streams the generated response using Server-Sent Events (SSE).",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "AI response stream established successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid chat request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "User does not have access to the project"),
            @ApiResponse(responseCode = "500", description = "AI response generation failed")
    })
    @PostMapping(
            value = "/api/chat/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<ServerSentEvent<String>> streamChat(
            @RequestBody @Valid ChatRequest chatRequest
    ) {

        log.info("Starting AI chat stream for project: {}", chatRequest.projectId());

        return aiGenerationService.streamResponse(
                        chatRequest.message(),
                        chatRequest.projectId()
                )
                .map(data -> ServerSentEvent.<String>builder()
                        .data(data)
                        .build())
                .doOnComplete(() ->
                        log.debug(
                                "AI chat stream completed for project: {}",
                                chatRequest.projectId()
                        )
                )
                .doOnError(ex ->
                        log.error(
                                "AI chat stream failed for project: {}",
                                chatRequest.projectId(),
                                ex
                        )
                )
                .doOnCancel(() ->
                        log.debug(
                                "AI chat stream cancelled by client for project: {}",
                                chatRequest.projectId()
                        )
                );
    }

    @Operation(
            summary = "Get project chat history",
            description = "Retrieves the conversation history associated with a specific project.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chat history retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "User does not have access to the project"),
            @ApiResponse(responseCode = "404", description = "Project or chat history not found")
    })
    @GetMapping(
            value = "/api/projects/{projectId}/chat",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<ChatResponse>> getChatHistory(
            @PathVariable UUID projectId
    ) {

        log.debug("Fetching chat history for project: {}", projectId);

        List<ChatResponse> history =
                chatService.getProjectChatHistory(projectId);

        log.debug(
                "Retrieved {} chat messages for project: {}",
                history.size(),
                projectId
        );

        return ResponseEntity.ok(history);
    }
}
