package com.f1merchandise.dto.request;

/**
 * Data Transfer Object for updating product stock.
 */
public class UpdateStockRequest {

    private Integer stock;

    /**
     * Default constructor.
     */
    public UpdateStockRequest() {
    }

    /**
     * Gets the stock quantity.
     *
     * @return the stock
     */
    public Integer getStock() {
        return stock;
    }

    /**
     * Sets the stock quantity.
     *
     * @param stock the stock
     */
    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
