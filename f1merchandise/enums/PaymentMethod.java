package com.f1merchandise.enums;

/**
 * Enumeration representing payment methods in the system.
 * Maps to the 'payment_method' ENUM column in the payments table.
 */
public enum PaymentMethod {

    /**
     * Bank transfer payment method.
     */
    BANK_TRANSFER("bank_transfer"),

    /**
     * E-wallet payment method (e.g., GoPay, OVO, Dana).
     */
    E_WALLET("e_wallet"),

    /**
     * Cash on delivery payment method.
     */
    COD("cod");

    private final String databaseValue;

    /**
     * Constructor with database value.
     *
     * @param databaseValue the value stored in the database
     */
    PaymentMethod(String databaseValue) {
        this.databaseValue = databaseValue;
    }

    /**
     * Gets the database value for this payment method.
     *
     * @return the database value
     */
    public String getDatabaseValue() {
        return databaseValue;
    }

    /**
     * Converts a database string value to the corresponding PaymentMethod enum.
     *
     * @param value the database value
     * @return the corresponding PaymentMethod
     * @throws IllegalArgumentException if the value doesn't match any method
     */
    public static PaymentMethod fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Payment method value cannot be null");
        }
        for (PaymentMethod method : values()) {
            if (method.databaseValue.equalsIgnoreCase(value)) {
                return method;
            }
        }
        throw new IllegalArgumentException("Unknown payment method: " + value);
    }
}
