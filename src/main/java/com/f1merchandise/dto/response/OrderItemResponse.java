package com.f1merchandise.dto.response;

import java.math.BigDecimal;

/**
 * Response DTO for order item data.
 * Maps OrderItem entity to API response format.
 */
public class OrderItemResponse {

    private Long id;
    private Long productId;
    private String productName;
    private BigDecimal productPrice;
    private String productImage;
    private Integer quantity;
    private BigDecimal subtotal;

    /**
     * Default constructor.
     */
    public OrderItemResponse() {
    }

    /**
     * All-args constructor.
     *
     * @param id           the order item ID
     * @param productId    the product ID
     * @param productName  the product name snapshot
     * @param productPrice the product price snapshot
     * @param productImage the product image path
     * @param quantity     the quantity ordered
     * @param subtotal     the subtotal for this item
     */
    public OrderItemResponse(Long id, Long productId, String productName, 
                             BigDecimal productPrice, String productImage,
                             Integer quantity, BigDecimal subtotal) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.productPrice = productPrice;
        this.productImage = productImage;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    /**
     * Gets the order item ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the order item ID.
     *
     * @param id the ID
     */
    public void setId(Long id) {
        this.id = id;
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
     * Gets the product name snapshot.
     *
     * @return the product name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Sets the product name snapshot.
     *
     * @param productName the product name
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * Gets the product price snapshot.
     *
     * @return the product price
     */
    public BigDecimal getProductPrice() {
        return productPrice;
    }

    /**
     * Sets the product price snapshot.
     *
     * @param productPrice the product price
     */
    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }

    /**
     * Gets the product image path.
     *
     * @return the product image path
     */
    public String getProductImage() {
        return productImage;
    }

    /**
     * Sets the product image path.
     *
     * @param productImage the product image path
     */
    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    /**
     * Gets the quantity ordered.
     *
     * @return the quantity
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity ordered.
     *
     * @param quantity the quantity
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * Gets the subtotal for this item.
     *
     * @return the subtotal
     */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /**
     * Sets the subtotal for this item.
     *
     * @param subtotal the subtotal
     */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
