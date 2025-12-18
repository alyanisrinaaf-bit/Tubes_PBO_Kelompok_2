package com.f1merchandise.dto.request;

import java.math.BigDecimal;

/**
 * Data Transfer Object for updating an existing product.
 */
public class UpdateProductRequest {

    private Long teamId;
    private Long categoryId;
    private String name;
    private String slug;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String image;
    private Boolean isActive;

    /**
     * Default constructor.
     */
    public UpdateProductRequest() {
    }

    /**
     * Gets the team ID.
     *
     * @return the team ID
     */
    public Long getTeamId() {
        return teamId;
    }

    /**
     * Sets the team ID.
     *
     * @param teamId the team ID
     */
    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    /**
     * Gets the category ID.
     *
     * @return the category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the category ID.
     *
     * @param categoryId the category ID
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Gets the product name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the product name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the slug.
     *
     * @return the slug
     */
    public String getSlug() {
        return slug;
    }

    /**
     * Sets the slug.
     *
     * @param slug the slug
     */
    public void setSlug(String slug) {
        this.slug = slug;
    }

    /**
     * Gets the description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description.
     *
     * @param description the description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the price.
     *
     * @return the price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Sets the price.
     *
     * @param price the price
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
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

    /**
     * Gets the image path.
     *
     * @return the image path
     */
    public String getImage() {
        return image;
    }

    /**
     * Sets the image path.
     *
     * @param image the image path
     */
    public void setImage(String image) {
        this.image = image;
    }

    /**
     * Gets the active status.
     *
     * @return the active status
     */
    public Boolean getIsActive() {
        return isActive;
    }

    /**
     * Sets the active status.
     *
     * @param isActive the active status
     */
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
