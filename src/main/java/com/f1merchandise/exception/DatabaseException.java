package com.f1merchandise.exception;

/**
 * Exception thrown when a database operation fails.
 * Results in HTTP 500 Internal Server Error response.
 */
public class DatabaseException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    /**
     * Constructs a new DatabaseException with a message and cause.
     *
     * @param message the error message
     * @param cause   the underlying cause
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new DatabaseException with a message.
     *
     * @param message the error message
     */
    public DatabaseException(String message) {
        super(message);
    }
}
