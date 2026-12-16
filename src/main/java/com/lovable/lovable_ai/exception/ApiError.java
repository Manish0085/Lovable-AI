package com.lovable.lovable_ai.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

/**
 * Standard API error response returned when an API request fails.
 *
 * Provides HTTP status, error message, timestamp, and optional
 * field-level validation errors.
 */
@Schema(
        name = "ApiError",
        description = "Standard error response returned by the application"
)
public record ApiError(

        @Schema(
                description = "HTTP status associated with the error",
                example = "BAD_REQUEST"
        )
        HttpStatus status,

        @Schema(
                description = "Human-readable error message",
                example = "Validation failed for the submitted request"
        )
        String message,

        @Schema(
                description = "Timestamp when the error occurred",
                example = "2026-12-16T12:30:00Z"
        )
        Instant timestamp,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(
                description = "List of field-level validation errors",
                nullable = true
        )
        List<ApiFieldError> errors
) {

    /**
     * Creates an API error response without field-level errors.
     *
     * @param status HTTP status
     * @param message error message
     */
    public ApiError(HttpStatus status, String message) {
        this(status, message, Instant.now(), null);
    }

    /**
     * Creates an API error response with field-level validation errors.
     *
     * @param status HTTP status
     * @param message error message
     * @param errors validation errors
     */
    public ApiError(HttpStatus status, String message, List<ApiFieldError> errors) {
        this(status, message, Instant.now(), errors);
    }
}