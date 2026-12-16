package com.lovable.lovable_ai.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Spring AI ChatClient.
 *
 * Defines the default ChatClient bean used by the application
 * to interact with the configured AI model.
 */
@Slf4j
@Configuration
public class AiConfig {

    /**
     * Creates and configures the application's ChatClient.
     *
     * @param builder Spring AI ChatClient builder
     * @return configured ChatClient instance
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {

        log.info("Initializing Spring AI ChatClient");

        return builder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }
}