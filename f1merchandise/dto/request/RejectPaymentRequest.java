package com.f1merchandise.dto.request;

/**
 * Request DTO for rejecting a payment.
 * Contains optional reason for the rejection.
 */
public class RejectPaymentRequest {

    private String reason;

    /**
     * Default constructor.
     */
    public RejectPaymentRequest() {
    }

    /**
     * Gets the rejection reason.
     *
     * @return the reason
     */
    public String getReason() {
        return reason;
    }

    /**
     * Sets the rejection reason.
     *
     * @param reason the reason
     */
    public void setReason(String reason) {
        this.reason = reason;
    }
}
