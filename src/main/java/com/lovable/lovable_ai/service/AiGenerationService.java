package com.lovable.lovable_ai.service;

import aj.org.objectweb.asm.commons.Remapper;
import reactor.core.publisher.Flux;

import java.util.UUID;

public interface AiGenerationService {
    Flux<String> streamResponse(String message, UUID projectId);
}
