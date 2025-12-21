package com.f1merchandise.dto.request;

/**
 * Request DTO for updating order status.
 */
public class UpdateOrderStatusRequest {

    private String status;

    /**
     * Default constructor.
     */
    public UpdateOrderStatusRequest() {
    }

    /**
     * Constructor with status.
     *
     * @param status the new status value
     */
    public UpdateOrderStatusRequest(String status) {
        this.status = status;
    }

    /**
     * Gets the status.
     *
     * @return the status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status.
     *
     * @param status the status
     */
    public void setStatus(String status) {
        this.status = status;
    }
}
