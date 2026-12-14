package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.service.AiGenerationService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Service
public class AiGenerationServiceImpl implements AiGenerationService {
    @Override
    public Flux<String> streamResponse(String message, UUID uuid) {
        return null;
    }
}
