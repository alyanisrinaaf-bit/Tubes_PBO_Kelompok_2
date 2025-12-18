package com.f1merchandise.enums;

/**
 * Enumeration representing user roles in the system.
 * Maps to the 'role' ENUM column in the users table.
 */
public enum UserRole {

    /**
     * Administrator role with full system access.
     */
    ADMIN("admin"),

    /**
     * Customer role with limited access to shopping features.
     */
    CUSTOMER("customer");

    private final String databaseValue;

    /**
     * Constructor with database value.
     *
     * @param databaseValue the value stored in the database
     */
    UserRole(String databaseValue) {
        this.databaseValue = databaseValue;
    }

    /**
     * Gets the database value for this role.
     *
     * @return the database value
     */
    public String getDatabaseValue() {
        return databaseValue;
    }

    /**
     * Converts a database string value to the corresponding UserRole enum.
     *
     * @param value the database value
     * @return the corresponding UserRole
     * @throws IllegalArgumentException if the value doesn't match any role
     */
    public static UserRole fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("User role value cannot be null");
        }
        for (UserRole role : values()) {
            if (role.databaseValue.equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown user role: " + value);
    }
}
