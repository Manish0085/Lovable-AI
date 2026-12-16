package com.lovable.lovable_ai.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.List;
import java.util.UUID;

/**
 * Represents the authenticated user information extracted from a JWT.
 *
 * Stores the user's unique identifier, username, and granted authorities
 * for Spring Security authentication and authorization.
 */
public record JwtUserPrinciple(

        UUID userId,

        String username,

        List<GrantedAuthority> authorities

) {

    /**
     * Validates and creates an immutable authorities list.
     */
    public JwtUserPrinciple {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        authorities = authorities == null
                ? List.of()
                : List.copyOf(authorities);
    }
}