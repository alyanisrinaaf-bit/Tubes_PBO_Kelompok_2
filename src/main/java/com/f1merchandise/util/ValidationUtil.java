package com.f1merchandise.util;

import com.f1merchandise.exception.ValidationException;

/**
 * Utility class for input validation.
 * Provides common validation methods for request data.
 */
public final class ValidationUtil {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";

    /**
     * Private constructor to prevent instantiation.
     */
    private ValidationUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Validates that a string value is not null or blank.
     *
     * @param value     the value to validate
     * @param fieldName the name of the field for error message
     * @throws ValidationException if the value is null or blank
     */
    public static void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required");
        }
    }

    /**
     * Validates that a string value is a valid email format.
     *
     * @param email the email to validate
     * @throws ValidationException if the email format is invalid
     */
    public static void validateEmail(String email) {
        if (email == null || !email.matches(EMAIL_REGEX)) {
            throw new ValidationException("Invalid email format");
        }
    }

    /**
     * Validates that a string value meets the minimum length requirement.
     *
     * @param value     the value to validate
     * @param minLength the minimum required length
     * @param fieldName the name of the field for error message
     * @throws ValidationException if the value is shorter than the minimum length
     */
    public static void validateMinLength(String value, int minLength, String fieldName) {
        if (value != null && value.length() < minLength) {
            throw new ValidationException(fieldName + " must be at least " + minLength + " characters");
        }
    }

    /**
     * Validates that a string value does not exceed the maximum length.
     *
     * @param value     the value to validate
     * @param maxLength the maximum allowed length
     * @param fieldName the name of the field for error message
     * @throws ValidationException if the value exceeds the maximum length
     */
    public static void validateMaxLength(String value, int maxLength, String fieldName) {
        if (value != null && value.length() > maxLength) {
            throw new ValidationException(fieldName + " must not exceed " + maxLength + " characters");
        }
    }

    /**
     * Validates that a numeric value is positive.
     *
     * @param value     the value to validate
     * @param fieldName the name of the field for error message
     * @throws ValidationException if the value is not positive
     */
    public static void validatePositive(Long value, String fieldName) {
        if (value == null || value <= 0) {
            throw new ValidationException(fieldName + " must be a positive number");
        }
    }

    /**
     * Validates that an object is not null.
     *
     * @param value     the value to validate
     * @param fieldName the name of the field for error message
     * @throws ValidationException if the value is null
     */
    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " is required");
        }
    }

    /**
     * Generates a URL-friendly slug from a name.
     * Converts to lowercase, replaces spaces and special characters with hyphens,
     * and removes consecutive hyphens.
     *
     * @param name the name to convert to a slug
     * @return the generated slug
     */
    public static String generateSlug(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }
        return name.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }

    /**
     * Validates that a color string is a valid hex color code.
     * Must be in format #XXXXXX where X is a hexadecimal digit.
     *
     * @param color     the color string to validate
     * @param fieldName the name of the field for error message
     * @throws ValidationException if the color format is invalid
     */
    public static void validateHexColor(String color, String fieldName) {
        if (color == null || !color.matches("^#[0-9A-Fa-f]{6}$")) {
            throw new ValidationException(fieldName + " must be a valid hex color code (e.g., #DC0000)");
        }
    }
}
