package com.lovable.lovable_ai.exception;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Represents an individual field-level validation error.
 *
 * Used inside ApiError to identify which request field failed
 * validation and why.
 */
@Schema(
        name = "ApiFieldError",
        description = "Details of an individual request field validation error"
)
public record ApiFieldError(

        @Schema(
                description = "Name of the field that failed validation",
                example = "email"
        )
        String field,

        @Schema(
                description = "Reason why the field validation failed",
                example = "Email must be a valid email address"
        )
        String message

) {
}