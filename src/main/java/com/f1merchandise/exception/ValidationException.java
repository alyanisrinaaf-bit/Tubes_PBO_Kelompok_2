package com.f1merchandise.exception;

/**
 * Exception thrown when input validation fails.
 * Results in HTTP 400 Bad Request response.
 */
public class ValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    /**
     * Constructs a new ValidationException with a message.
     *
     * @param message the validation error message
     */
    public ValidationException(String message) {
        super(message);
    }
}
