
package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.constants.ChatEventType;
import com.lovable.lovable_ai.constants.MessageRole;
import com.lovable.lovable_ai.entity.ChatEvent;
import com.lovable.lovable_ai.entity.ChatMessage;
import com.lovable.lovable_ai.entity.ChatSession;
import com.lovable.lovable_ai.entity.ChatSessionId;
import com.lovable.lovable_ai.entity.Project;
import com.lovable.lovable_ai.entity.User;
import com.lovable.lovable_ai.exception.ResourceNotFoundException;
import com.lovable.lovable_ai.llm.LlmResponseParser;
import com.lovable.lovable_ai.llm.PromptUtils;
import com.lovable.lovable_ai.llm.advisors.FileTreeContextAdvisor;
import com.lovable.lovable_ai.llm.tools.CodeGenerationTools;
import com.lovable.lovable_ai.repository.ChatEventRepository;
import com.lovable.lovable_ai.repository.ChatMessageRepository;
import com.lovable.lovable_ai.repository.ChatSessionRepository;
import com.lovable.lovable_ai.repository.ProjectRepository;
import com.lovable.lovable_ai.repository.UserRepository;
import com.lovable.lovable_ai.security.AuthUtil;
import com.lovable.lovable_ai.service.AiGenerationService;
import com.lovable.lovable_ai.service.ProjectFileService;
import com.lovable.lovable_ai.service.UsageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Service responsible for AI-powered project code generation.
 *
 * Handles AI streaming, chat session management, conversation persistence,
 * generated file processing, and token usage tracking.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiGenerationServiceImpl implements AiGenerationService {

    ChatClient chatClient;
    AuthUtil authUtil;
    ProjectFileService projectFileService;
    FileTreeContextAdvisor fileTreeContextAdvisor;
    LlmResponseParser llmResponseParser;
    ChatSessionRepository chatSessionRepository;
    ProjectRepository projectRepository;
    UserRepository userRepository;
    ChatMessageRepository chatMessageRepository;
    ChatEventRepository chatEventRepository;
    UsageService usageService;

    /**
     * Streams an AI-generated response for a project.
     *
     * @param userMessage user prompt
     * @param projectId project identifier
     * @return streaming AI response
     */
    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public Flux<String> streamResponse(String userMessage, UUID projectId) {

        UUID userId = authUtil.getCurrentUserId();

        log.info("Starting AI generation for project: {}", projectId);

        // Check the user's daily token allowance before starting generation.
        usageService.checkDailyTokensUsage();

        ChatSession chatSession =
                createChatSessionIfNotExists(projectId, userId);

        Map<String, Object> advisorParams = Map.of(
                "userId", userId,
                "projectId", projectId
        );

        StringBuilder fullResponseBuffer = new StringBuilder();

        CodeGenerationTools codeGenerationTool =
                new CodeGenerationTools(projectFileService, projectId);

        long startTime = System.nanoTime();

        AtomicLong firstTokenTime = new AtomicLong(0L);
        AtomicReference<Usage> usageRef = new AtomicReference<>();

        return chatClient.prompt()
                .system(PromptUtils.CODE_GENERATION_SYSTEM_PROMPT)
                .user(userMessage)
                .tools(codeGenerationTool)
                .advisors(advisorSpec -> {
                    advisorSpec.params(advisorParams);
                    advisorSpec.advisors(fileTreeContextAdvisor);
                })
                .stream()
                .chatResponse()

                // Capture response metadata and generated content.
                .doOnNext(response -> {

                    if (response == null || response.getResult() == null
                            || response.getResult().getOutput() == null) {
                        return;
                    }

                    String content = response.getResult()
                            .getOutput()
                            .getText();

                    if (content != null && !content.isEmpty()) {

                        firstTokenTime.compareAndSet(
                                0L,
                                System.nanoTime()
                        );

                        fullResponseBuffer.append(content);
                    }

                    if (response.getMetadata() != null
                            && response.getMetadata().getUsage() != null) {

                        usageRef.set(response.getMetadata().getUsage());
                    }
                })

                // Convert AI responses into strings for the frontend.
//                .map(response -> {
//                    if (response == null
//                            || response.getResult() == null
//                            || response.getResult().getOutput() == null) {
//                        return null;
//                    }
//
//                    return response.getResult().getOutput().getText();
//                })

                .mapNotNull(response -> {
                    if (response.getResult() == null
                            || response.getResult().getOutput() == null) {
                        return null;
                    }

                    return response.getResult().getOutput().getText();
                })


                .filter(Objects::nonNull)

                // Persist the conversation before completing the stream.
                .concatWith(
                        Flux.defer(() -> {

                            long endTime = System.nanoTime();

                            long duration = TimeUnit.NANOSECONDS.toSeconds(
                                    endTime - startTime
                            );

                            long firstTokenLatency = firstTokenTime.get() == 0L
                                    ? 0L
                                    : TimeUnit.NANOSECONDS.toMillis(
                                    firstTokenTime.get() - startTime
                            );

                            finalizeChats(
                                    userMessage,
                                    chatSession,
                                    fullResponseBuffer.toString(),
                                    duration,
                                    usageRef.get()
                            );

                            log.info(
                                    "AI generation completed for project: {}. Duration: {} seconds, first token latency: {} ms",
                                    projectId,
                                    duration,
                                    firstTokenLatency
                            );

                            return Flux.<String>empty();
                        }).subscribeOn(Schedulers.boundedElastic())
                )

                .doOnError(error ->
                        log.error(
                                "AI generation failed for project: {}",
                                projectId,
                                error
                        )
                )

                .doOnCancel(() ->
                        log.warn(
                                "AI generation stream cancelled for project: {}",
                                projectId
                        )
                );
    }

    /**
     * Persists the user message, assistant response, generated events,
     * generated files, and AI token usage.
     *
     * @param userMessage original user prompt
     * @param chatSession associated chat session
     * @param fullText complete assistant response
     * @param duration generation duration in seconds
     * @param usage AI token usage metadata
     */
    private void finalizeChats(
            String userMessage,
            ChatSession chatSession,
            String fullText,
            Long duration,
            Usage usage
    ) {

        UUID projectId = chatSession.getProject().getId();
        UUID userId = chatSession.getUser().getId();

        int promptTokens = usage != null && usage.getPromptTokens() != null
                ? usage.getPromptTokens()
                : 0;

        int completionTokens = usage != null
                && usage.getCompletionTokens() != null
                ? usage.getCompletionTokens()
                : 0;

        int totalTokens = usage != null && usage.getTotalTokens() != null
                ? usage.getTotalTokens()
                : 0;

        log.debug(
                "Persisting AI conversation for project: {} and user: {}",
                projectId,
                userId
        );

        // Record token usage when metadata is available.
        if (usage != null && totalTokens > 0) {
            usageService.recordTokenUsage(userId, totalTokens);
        }

        // Persist user message.
        chatMessageRepository.save(
                ChatMessage.builder()
                        .chatSession(chatSession)
                        .role(MessageRole.USER)
                        .content(userMessage)
                        .tokensUsed(promptTokens)
                        .build()
        );

        // Persist the actual assistant response.
        ChatMessage assistantChatMessage = ChatMessage.builder()
                .role(MessageRole.ASSISTANT)
                .content(fullText)
                .chatSession(chatSession)
                .tokensUsed(completionTokens)
                .build();

        assistantChatMessage =
                chatMessageRepository.save(assistantChatMessage);

        // Parse structured events from the assistant response.
        List<ChatEvent> chatEventList = new ArrayList<>(
                llmResponseParser.parseChatEvents(
                        fullText,
                        assistantChatMessage
                )
        );

        // Add generation metadata as an event.
        chatEventList.addFirst(
                ChatEvent.builder()
                        .type(ChatEventType.THOUGHT)
                        .chatMessage(assistantChatMessage)
                        .content("Generation completed in " + duration + " seconds")
                        .sequenceOrder(0)
                        .build()
        );

        // Persist generated files.
        chatEventList.stream()
                .filter(event -> event.getType() == ChatEventType.FILE_EDIT)
                .forEach(event -> {

                    if (event.getFilePath() == null
                            || event.getFilePath().isBlank()) {

                        log.warn(
                                "Skipping generated file event with missing path for project: {}",
                                projectId
                        );

                        return;
                    }

                    projectFileService.saveFile(
                            projectId,
                            event.getFilePath(),
                            event.getContent()
                    );
                });

        // Persist all chat events.
        chatEventRepository.saveAll(chatEventList);

        log.info(
                "Chat conversation persisted successfully for project: {}",
                projectId
        );
    }

    /**
     * Retrieves an existing chat session or creates a new one.
     *
     * @param projectId project identifier
     * @param userId user identifier
     * @return existing or newly created chat session
     */
    private ChatSession createChatSessionIfNotExists(
            UUID projectId,
            UUID userId
    ) {

        ChatSessionId chatSessionId =
                new ChatSessionId(projectId, userId);

        return chatSessionRepository.findById(chatSessionId)
                .orElseGet(() -> {

                    log.debug(
                            "Creating chat session for project: {} and user: {}",
                            projectId,
                            userId
                    );

                    Project project = projectRepository.findById(projectId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Project",
                                            projectId.toString()
                                    )
                            );

                    User user = userRepository.findById(userId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "User",
                                            userId.toString()
                                    )
                            );

                    ChatSession chatSession = ChatSession.builder()
                            .id(chatSessionId)
                            .project(project)
                            .user(user)
                            .build();

                    ChatSession savedSession =
                            chatSessionRepository.save(chatSession);

                    log.info(
                            "Chat session created for project: {}",
                            projectId
                    );

                    return savedSession;
                });
    }
}
