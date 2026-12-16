package com.lovable.lovable_ai.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

/**
 * JWT authentication filter responsible for validating bearer tokens
 * and establishing authentication in the Spring Security context.
 *
 * Executes once per request and delegates authentication failures
 * to the configured exception resolver.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final AuthUtil authUtil;
    private final HandlerExceptionResolver handlerExceptionResolver;

    /**
     * Extracts and validates the JWT from the Authorization header.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param filterChain Spring Security filter chain
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        // Continue without authentication when no Bearer token is provided.
        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7).trim();

        if (token.isEmpty()) {
            handleAuthenticationFailure(
                    request,
                    response,
                    new BadCredentialsException("Bearer token is missing")
            );
            return;
        }

        try {
            // Avoid replacing an existing authentication.
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                JwtUserPrinciple user = authUtil.verifyAccessToken(token);

                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                user.authorities()
                        );

                authenticationToken.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(authenticationToken);

                log.debug("JWT authentication successful for request: {}",
                        request.getRequestURI());
            }

        } catch (JwtException | IllegalArgumentException ex) {

            log.warn("JWT validation failed for request: {}",
                    request.getRequestURI());

            handleAuthenticationFailure(
                    request,
                    response,
                    new BadCredentialsException(
                            "Invalid or expired authentication token",
                            ex
                    )
            );

            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Clears the security context and delegates authentication failures
     * to the configured exception resolver.
     */
    private void handleAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            Exception exception
    ) throws ServletException, IOException {

        SecurityContextHolder.clearContext();

        handlerExceptionResolver.resolveException(
                request,
                response,
                null,
                exception
        );
    }
}