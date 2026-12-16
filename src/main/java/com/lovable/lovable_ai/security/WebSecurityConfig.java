package com.lovable.lovable_ai.security;

import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Central security configuration for the application.
 *
 * Configures stateless JWT authentication, endpoint authorization,
 * CORS, password encoding, and centralized security exception handling.
 */
@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class WebSecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final HandlerExceptionResolver handlerExceptionResolver;

    /**
     * Configures the Spring Security filter chain.
     *
     * @param http Spring Security HTTP configuration
     * @return configured security filter chain
     * @throws Exception if security configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // JWT-based stateless authentication does not require CSRF protection.
                .csrf(csrf -> csrf.disable())

                // Uses the application's configured CORS policy.
                .cors(Customizer.withDefaults())

                // Disable HTTP session creation.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Configure endpoint authorization.
                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ASYNC,
                                DispatcherType.ERROR
                        ).permitAll()

                        // Swagger UI and OpenAPI documentation.
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Public authentication endpoints.
                        .requestMatchers(
                                "/api/auth/signup",
                                "/api/auth/login"
                        ).permitAll()

                        // Stripe webhook endpoint.
                        // Stripe signature verification must happen in the controller.
                        .requestMatchers("/webhooks/**").permitAll()

                        // All remaining endpoints require authentication.
                        .anyRequest().authenticated()
                )

                // Configure authentication and authorization failures.
                .exceptionHandling(exception -> exception

                        // HTTP 401 - Unauthenticated requests.
                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        handlerExceptionResolver.resolveException(
                                                request,
                                                response,
                                                null,
                                                authException
                                        )
                        )

                        // HTTP 403 - Insufficient permissions.
                        .accessDeniedHandler(
                                (request, response, accessDeniedException) ->
                                        handlerExceptionResolver.resolveException(
                                                request,
                                                response,
                                                null,
                                                accessDeniedException
                                        )
                        )
                )

                // Execute JWT authentication before username/password authentication.
                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    /**
     * Provides BCrypt password encoding for user credentials.
     *
     * @return BCrypt password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Exposes the application's AuthenticationManager.
     *
     * @param authenticationConfiguration Spring authentication configuration
     * @return configured AuthenticationManager
     * @throws Exception if authentication manager initialization fails
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration
    ) throws Exception {

        return authenticationConfiguration.getAuthenticationManager();
    }
}