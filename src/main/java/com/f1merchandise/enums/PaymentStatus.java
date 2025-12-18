package com.f1merchandise.enums;

/**
 * Enumeration representing payment status in the system.
 * Maps to the 'status' ENUM column in the payments table.
 */
public enum PaymentStatus {

    /**
     * Payment is pending verification.
     */
    PENDING("pending"),

    /**
     * Payment has been verified and confirmed.
     */
    PAID("paid"),

    /**
     * Payment verification failed or was rejected.
     */
    FAILED("failed"),

    /**
     * Payment has been refunded to the customer.
     */
    REFUNDED("refunded");

    private final String databaseValue;

    /**
     * Constructor with database value.
     *
     * @param databaseValue the value stored in the database
     */
    PaymentStatus(String databaseValue) {
        this.databaseValue = databaseValue;
    }

    /**
     * Gets the database value for this payment status.
     *
     * @return the database value
     */
    public String getDatabaseValue() {
        return databaseValue;
    }

    /**
     * Converts a database string value to the corresponding PaymentStatus enum.
     *
     * @param value the database value
     * @return the corresponding PaymentStatus
     * @throws IllegalArgumentException if the value doesn't match any status
     */
    public static PaymentStatus fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Payment status value cannot be null");
        }
        for (PaymentStatus status : values()) {
            if (status.databaseValue.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown payment status: " + value);
    }
}
