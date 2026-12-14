package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.llm.PromptUtils;
import com.lovable.lovable_ai.llm.advisors.FileTreeContextAdvisor;
import com.lovable.lovable_ai.llm.tools.CodeGenerationTools;
import com.lovable.lovable_ai.security.AuthUtil;
import com.lovable.lovable_ai.service.AiGenerationService;
import com.lovable.lovable_ai.service.ProjectFileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AiGenerationServiceImpl implements AiGenerationService {

    ChatClient chatClient;
    AuthUtil authUtil;
    ProjectFileService projectFileService;
    FileTreeContextAdvisor fileTreeContextAdvisor;

    static Pattern FILE_TAG_PATTERN = Pattern.compile("<file path=\"([^\"]+)\">(.*?)</file>", Pattern.DOTALL);
    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public Flux<String> streamResponse(String userMessage, UUID projectId) {
        UUID userId = authUtil.getCurrentUserId();
        createChatSessionIfNotExists(projectId, userId);
        Map<String, Object> advisorParams = Map.of(
                "userId", userId,
                "projectId", projectId
        );

        StringBuilder fullResponseBuffer = new StringBuilder();

        CodeGenerationTools codeGenerationTool = new CodeGenerationTools(projectFileService, projectId);

        return chatClient.prompt()
                .system(PromptUtils.CODE_GENERATION_SYSTEM_PROMPT)
                .user(userMessage)
                .tools(codeGenerationTool)
                .advisors(
                        advisorSpec -> {
                            advisorSpec.params(advisorParams);
                            advisorSpec.advisors(fileTreeContextAdvisor);
                        }

                )
                .stream()
                .chatResponse()
                .doOnNext(response -> {
                    String context = response.getResult().getOutput().getText();
                    fullResponseBuffer.append(context);
                })
                .doOnComplete(() -> {
                    Schedulers.boundedElastic().schedule(() -> {
                        parseAndSaveFiles(fullResponseBuffer.toString(), projectId);
                    });
                })
                .doOnError(error -> log.error("Error  during Streaming for project: {}", projectId))
                .map(response -> Objects.requireNonNull(response.getResult().getOutput().getText()));
    }

    private void parseAndSaveFiles(String fullResponse, UUID projectId) {
//        String dummy = """
//                <message> I'm going to read the file code </messag>
//                <file path = "src/App.jsx">
//                    import App from './App.jsx'
//                    ......
//                </file>
//                <message> I'm going to read the file code </messag>
//                <file path = "src/App.jsx">
//                    import App from './App.jsx'
//                    ......
//                </file>
//                """;

        Matcher matcher = FILE_TAG_PATTERN.matcher(fullResponse);
        while (matcher.find()) {
            String filePath = matcher.group(1);
            String fileContent = matcher.group(2).trim();

            projectFileService.saveFile(projectId, filePath, fileContent);
        }
    }

    private void createChatSessionIfNotExists(UUID projectId, UUID userId) {

    }
}


