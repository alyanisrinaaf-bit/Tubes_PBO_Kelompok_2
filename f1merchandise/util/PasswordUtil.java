package com.f1merchandise.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for password hashing and verification using BCrypt.
 * Provides secure password operations for authentication.
 */
public final class PasswordUtil {

    /**
     * BCrypt cost factor (log rounds).
     * Higher values are more secure but slower.
     * 12 is a good balance between security and performance.
     */
    private static final int BCRYPT_COST_FACTOR = 12;

    /**
     * Private constructor to prevent instantiation.
     */
    private PasswordUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Hashes a plain text password using BCrypt.
     *
     * @param plainPassword the plain text password to hash
     * @return the BCrypt hashed password
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_COST_FACTOR));
    }

    /**
     * Verifies a plain text password against a BCrypt hash.
     * Supports both $2a$ and $2y$ prefixes (PHP/Laravel compatibility).
     *
     * @param plainPassword  the plain text password to verify
     * @param hashedPassword the BCrypt hashed password from database
     * @return true if the password matches, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }

        // Handle PHP/Laravel BCrypt hashes that use $2y$ prefix
        // Java BCrypt uses $2a$ prefix, but they are compatible
        String normalizedHash = hashedPassword;
        if (hashedPassword.startsWith("$2y$")) {
            normalizedHash = "$2a$" + hashedPassword.substring(4);
        }

        try {
            return BCrypt.checkpw(plainPassword, normalizedHash);
        } catch (Exception exception) {
            // Log the error but don't expose details
            System.err.println("Password verification error: " + exception.getMessage());
            return false;
        }
    }
}
