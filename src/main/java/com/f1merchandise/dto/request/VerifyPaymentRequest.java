package com.f1merchandise.dto.request;

/**
 * Request DTO for verifying a payment.
 * Contains optional notes about the verification.
 */
public class VerifyPaymentRequest {

    private String notes;

    /**
     * Default constructor.
     */
    public VerifyPaymentRequest() {
    }

    /**
     * Gets the verification notes.
     *
     * @return the notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets the verification notes.
     *
     * @param notes the notes
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
