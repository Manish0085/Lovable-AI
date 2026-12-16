package com.lovable.lovable_ai.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode
@Embeddable
public class ChatSessionId implements Serializable {

    private UUID projectId;
    private UUID userId;
}