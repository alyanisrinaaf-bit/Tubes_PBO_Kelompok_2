package com.f1merchandise.exception;

/**
 * Exception thrown when authentication or authorization fails.
 * Results in HTTP 401 Unauthorized response.
 */
public class UnauthorizedException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    /**
     * Constructs a new UnauthorizedException with a message.
     *
     * @param message the error message
     */
    public UnauthorizedException(String message) {
        super(message);
    }
}
