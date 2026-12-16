package com.lovable.lovable_ai.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a request contains invalid data
 * or violates application-level validation rules.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    /**
     * Creates a bad request exception with a descriptive message.
     *
     * @param message explanation of the request error
     */
    public BadRequestException(String message) {
        super(message);
    }
}