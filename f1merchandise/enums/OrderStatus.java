package com.f1merchandise.enums;

/**
 * Enumeration representing order status in the system.
 * Maps to the 'status' ENUM column in the orders table.
 */
public enum OrderStatus {

    /**
     * Order has been placed but not yet approved.
     */
    PENDING("pending"),

    /**
     * Order has been approved by admin.
     */
    APPROVED("approved"),

    /**
     * Order is being processed for shipping.
     */
    PROCESSING("processing"),

    /**
     * Order has been shipped.
     */
    SHIPPED("shipped"),

    /**
     * Order has been delivered to customer.
     */
    DELIVERED("delivered"),

    /**
     * Order has been cancelled.
     */
    CANCELLED("cancelled");

    private final String databaseValue;

    /**
     * Constructor with database value.
     *
     * @param databaseValue the value stored in the database
     */
    OrderStatus(String databaseValue) {
        this.databaseValue = databaseValue;
    }

    /**
     * Gets the database value for this status.
     *
     * @return the database value
     */
    public String getDatabaseValue() {
        return databaseValue;
    }

    /**
     * Converts a database string value to the corresponding OrderStatus enum.
     *
     * @param value the database value
     * @return the corresponding OrderStatus
     * @throws IllegalArgumentException if the value doesn't match any status
     */
    public static OrderStatus fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Order status value cannot be null");
        }
        for (OrderStatus status : values()) {
            if (status.databaseValue.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown order status: " + value);
    }
}
