package com.f1merchandise.dto.response;

import java.time.Instant;
import java.util.List;

/**
 * Standard API response wrapper for all endpoints.
 * Provides consistent response structure across the API.
 *
 * @param <T> the type of data payload
 */
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private List<FieldError> errors;
    private String timestamp;

    /**
     * Default constructor.
     */
    public ApiResponse() {
        this.timestamp = Instant.now().toString();
    }

    /**
     * Creates a successful response with data.
     *
     * @param message the success message
     * @param data    the data payload
     * @param <T>     the type of data
     * @return the API response
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.message = message;
        response.data = data;
        return response;
    }

    /**
     * Creates a successful response without data.
     *
     * @param message the success message
     * @param <T>     the type of data
     * @return the API response
     */
    public static <T> ApiResponse<T> success(String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.message = message;
        return response;
    }

    /**
     * Creates an error response.
     *
     * @param message the error message
     * @param <T>     the type of data
     * @return the API response
     */
    public static <T> ApiResponse<T> error(String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.message = message;
        return response;
    }

    /**
     * Creates an error response with field errors.
     *
     * @param message the error message
     * @param errors  the list of field errors
     * @param <T>     the type of data
     * @return the API response
     */
    public static <T> ApiResponse<T> error(String message, List<FieldError> errors) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.message = message;
        response.errors = errors;
        return response;
    }

    // Getters and setters

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public List<FieldError> getErrors() {
        return errors;
    }

    public void setErrors(List<FieldError> errors) {
        this.errors = errors;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Represents a field-level validation error.
     */
    public static class FieldError {
        private String field;
        private String message;

        public FieldError(String field, String message) {
            this.field = field;
            this.message = message;
        }

        public String getField() {
            return field;
        }

        public String getMessage() {
            return message;
        }
    }
}
