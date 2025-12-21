package com.f1merchandise.dto.request;

/**
 * Request DTO for updating cart item quantity.
 */
public class UpdateCartItemRequest {

    private Integer quantity;

    /**
     * Default constructor.
     */
    public UpdateCartItemRequest() {
    }

    /**
     * Gets the quantity.
     *
     * @return the quantity
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity.
     *
     * @param quantity the quantity
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
