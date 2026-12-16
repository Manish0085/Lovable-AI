package com.lovable.lovable_ai.security;

import com.lovable.lovable_ai.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.UUID;

/**
 * Utility component responsible for JWT authentication operations.
 *
 * Provides methods to generate access tokens, validate JWT tokens,
 * extract authenticated user information, and retrieve the current user ID.
 */
@Component
public class AuthUtil {

    @Value("${jwt.secret-key}")
    private String jwtSecret;

    /**
     * JWT expiration duration in milliseconds.
     */
    @Value("${jwt.expiration}")
    private long jwtExpiration;

    /**
     * Validates JWT configuration during application startup.
     */
    @PostConstruct
    public void validateConfiguration() {

        if (jwtSecret == null ||
                jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "JWT secret key must contain at least 32 bytes for HS256"
            );
        }

        if (jwtExpiration <= 0) {
            throw new IllegalStateException(
                    "JWT expiration must be greater than zero"
            );
        }
    }

    /**
     * Generates the signing key used for JWT operations.
     *
     * @return HMAC signing key
     */
    public SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(
                jwtSecret.getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * Generates an access token for the specified user.
     *
     * @param user authenticated application user
     * @return signed JWT access token
     */
    public String generateAccessToken(User user) {

        Date issuedAt = new Date();
        Date expiration = new Date(
                issuedAt.getTime() + jwtExpiration
        );

        return Jwts.builder()
                .subject(user.getUsername())
                .claim("userId", user.getId().toString())
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * Verifies a JWT access token and extracts user information.
     *
     * @param token JWT access token
     * @return authenticated JWT user principal
     */
    public JwtUserPrinciple verifyAccessToken(String token) {

        Claims claims = Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        UUID userId = UUID.fromString(
                claims.get("userId", String.class)
        );

        String username = claims.getSubject();

        return new JwtUserPrinciple(
                userId,
                username,
                Collections.emptyList()
        );
    }

    /**
     * Retrieves the ID of the currently authenticated user.
     *
     * @return authenticated user's UUID
     * @throws AuthenticationCredentialsNotFoundException
     *         if the authentication principal is unavailable
     */
    public UUID getCurrentUserId() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof JwtUserPrinciple principal)) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authenticated user not found"
            );
        }

        return principal.userId();
    }
}