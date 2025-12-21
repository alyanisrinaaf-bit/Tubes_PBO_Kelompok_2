package com.f1merchandise.dto.response;

import java.math.BigDecimal;

/**
 * Data Transfer Object for product sales report response.
 * Contains aggregated sales data and stock information for a product.
 */
public class ProductReportResponse {

    private Long productId;
    private String productName;
    private String teamName;
    private String categoryName;
    private Integer quantitySold;
    private BigDecimal revenue;
    private Integer currentStock;
    private String stockStatus;

    /**
     * Default constructor.
     */
    public ProductReportResponse() {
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
     * Gets the team name.
     *
     * @return the team name
     */
    public String getTeamName() {
        return teamName;
    }

    /**
     * Sets the team name.
     *
     * @param teamName the team name
     */
    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    /**
     * Gets the category name.
     *
     * @return the category name
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Sets the category name.
     *
     * @param categoryName the category name
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Gets the quantity sold.
     *
     * @return the quantity sold
     */
    public Integer getQuantitySold() {
        return quantitySold;
    }

    /**
     * Sets the quantity sold.
     *
     * @param quantitySold the quantity sold
     */
    public void setQuantitySold(Integer quantitySold) {
        this.quantitySold = quantitySold;
    }

    /**
     * Gets the revenue.
     *
     * @return the revenue
     */
    public BigDecimal getRevenue() {
        return revenue;
    }

    /**
     * Sets the revenue.
     *
     * @param revenue the revenue
     */
    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }

    /**
     * Gets the current stock.
     *
     * @return the current stock
     */
    public Integer getCurrentStock() {
        return currentStock;
    }

    /**
     * Sets the current stock.
     *
     * @param currentStock the current stock
     */
    public void setCurrentStock(Integer currentStock) {
        this.currentStock = currentStock;
    }

    /**
     * Gets the stock status.
     *
     * @return the stock status (e.g., "In Stock", "Low Stock", "Out of Stock")
     */
    public String getStockStatus() {
        return stockStatus;
    }

    /**
     * Sets the stock status.
     *
     * @param stockStatus the stock status
     */
    public void setStockStatus(String stockStatus) {
        this.stockStatus = stockStatus;
    }
}
