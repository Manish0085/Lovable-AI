package com.lovable.lovable_ai.exception;

import io.jsonwebtoken.JwtException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Centralized exception handler for REST API endpoints.
 *
 * Converts application exceptions into consistent ApiError responses
 * and provides appropriate logging for production environments.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles application-level bad request exceptions.
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> handleBadRequest(BadRequestException ex) {

        log.warn("Bad request: {}", ex.getMessage());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    /**
     * Handles resource not found exceptions.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFound(
            ResourceNotFoundException ex) {

        log.warn("Resource not found: {}", ex.getResourceName());

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getResourceName() + " not found"
        );
    }

    /**
     * Handles request body validation failures.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleInputValidation(
            MethodArgumentNotValidException ex) {

        List<ApiFieldError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::mapFieldError)
                .toList();

        log.warn("Request validation failed. Error count: {}", errors.size());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                errors
        );
    }

    /**
     * Handles invalid request parameters.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException ex) {

        List<ApiFieldError> errors = ex.getConstraintViolations()
                .stream()
                .map(error -> new ApiFieldError(
                        error.getPropertyPath().toString(),
                        error.getMessage()
                ))
                .toList();

        log.warn("Request constraint validation failed");

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                errors
        );
    }

    /**
     * Handles malformed JSON or unreadable request bodies.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableRequest(
            HttpMessageNotReadableException ex) {

        log.warn("Request body is missing or malformed");

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid or malformed request body"
        );
    }

    /**
     * Handles missing required request parameters.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParameter(
            MissingServletRequestParameterException ex) {

        log.warn("Required request parameter is missing: {}", ex.getParameterName());

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Required request parameter is missing: " + ex.getParameterName()
        );
    }

    /**
     * Handles username lookup failures without exposing account existence.
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiError> handleUsernameNotFound(
            UsernameNotFoundException ex) {

        log.warn("Authentication failed: user lookup unsuccessful");

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "Invalid username or password"
        );
    }

    /**
     * Handles authentication failures.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(
            AuthenticationException ex) {

        log.warn("Authentication failed");

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "Authentication failed. Please provide valid credentials."
        );
    }

    /**
     * Handles JWT-related exceptions.
     */
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiError> handleJwt(JwtException ex) {

        log.warn("JWT authentication failed");

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "Invalid or expired authentication token"
        );
    }

    /**
     * Handles Spring Security authorization failures.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            AccessDeniedException ex) {

        log.warn("Access denied: insufficient permissions");

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Access denied. You do not have permission to perform this action."
        );
    }

    /**
     * Handles filesystem access-denied exceptions.
     */
    @ExceptionHandler(java.nio.file.AccessDeniedException.class)
    public ResponseEntity<ApiError> handleFileAccessDenied(
            java.nio.file.AccessDeniedException ex) {

        log.warn("Filesystem access denied");

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Access to the requested file is denied"
        );
    }

    /**
     * Handles unexpected application exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedException(Exception ex) {

        log.error("Unexpected application error occurred", ex);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later."
        );
    }

    /**
     * Maps Spring validation errors to API field errors.
     */
    private ApiFieldError mapFieldError(FieldError error) {
        return new ApiFieldError(
                error.getField(),
                error.getDefaultMessage() != null
                        ? error.getDefaultMessage()
                        : "Invalid value"
        );
    }

    /**
     * Creates a standard API error response.
     */
    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String message) {

        ApiError apiError = new ApiError(status, message);

        return ResponseEntity.status(status).body(apiError);
    }

    /**
     * Creates a standard API error response with field errors.
     */
    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String message,
            List<ApiFieldError> errors) {

        ApiError apiError = new ApiError(status, message, errors);

        return ResponseEntity.status(status).body(apiError);
    }
}