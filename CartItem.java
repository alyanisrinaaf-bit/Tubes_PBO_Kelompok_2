package com.f1merchandise.model;

import java.time.LocalDateTime;

/**
 * Model class representing a cart item in the system.
 * Maps to the 'cart_items' table in the database.
 */
public class CartItem {

    private Long id;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient fields for joining with product data
    private Product product;

    /**
     * Default constructor.
     */
    public CartItem() {
    }

    /**
     * Gets the cart item ID.
     *
     * @return the cart item ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the cart item ID.
     *
     * @param id the cart item ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the user ID.
     *
     * @return the user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user ID.
     *
     * @param userId the user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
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

    /**
     * Gets the creation timestamp.
     *
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp.
     *
     * @param createdAt the creation timestamp
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets the last update timestamp.
     *
     * @return the update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the last update timestamp.
     *
     * @param updatedAt the update timestamp
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Gets the associated product (transient field, populated when joining).
     *
     * @return the product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Sets the associated product (transient field).
     *
     * @param product the product
     */
    public void setProduct(Product product) {
        this.product = product;
    }
}
