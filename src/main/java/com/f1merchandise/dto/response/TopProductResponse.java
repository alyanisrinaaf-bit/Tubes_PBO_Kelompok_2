package com.f1merchandise.dto.response;

import java.math.BigDecimal;

/**
 * Data Transfer Object for top selling product response in dashboard.
 * Contains aggregated sales data for a product.
 */
public class TopProductResponse {

    private Long productId;
    private String productName;
    private String productImage;
    private Integer totalQuantitySold;
    private BigDecimal totalRevenue;

    /**
     * Default constructor.
     */
    public TopProductResponse() {
    }

    /**
     * Gets the product ID.
     *
     * @return the product ID
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Sets the product ID.
     *
     * @param productId the product ID
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Gets the product name.
     *
     * @return the product name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Sets the product name.
     *
     * @param productName the product name
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * Gets the product image path.
     *
     * @return the product image
     */
    public String getProductImage() {
        return productImage;
    }

    /**
     * Sets the product image path.
     *
     * @param productImage the product image
     */
    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    /**
     * Gets the total quantity sold.
     *
     * @return the total quantity sold
     */
    public Integer getTotalQuantitySold() {
        return totalQuantitySold;
    }

    /**
     * Sets the total quantity sold.
     *
     * @param totalQuantitySold the total quantity sold
     */
    public void setTotalQuantitySold(Integer totalQuantitySold) {
        this.totalQuantitySold = totalQuantitySold;
    }

    /**
     * Gets the total revenue.
     *
     * @return the total revenue
     */
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    /**
     * Sets the total revenue.
     *
     * @param totalRevenue the total revenue
     */
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
