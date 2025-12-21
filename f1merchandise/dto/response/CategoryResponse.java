package com.f1merchandise.dto.response;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for category response.
 * Contains category data plus product count.
 */
public class CategoryResponse {

    private Long id;
    private String name;
    private String slug;
    private String description;
    private Boolean isActive;
    private int productCount;
    private LocalDateTime createdAt;

    /**
     * Default constructor.
     */
    public CategoryResponse() {
    }

    /**
     * Constructor with all fields.
     *
     * @param id           the category ID
     * @param name         the category name
     * @param slug         the URL slug
     * @param description  the description
     * @param isActive     the active status
     * @param productCount the number of products in this category
     * @param createdAt    the creation timestamp
     */
    public CategoryResponse(Long id, String name, String slug, String description,
                            Boolean isActive, int productCount, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.description = description;
        this.isActive = isActive;
        this.productCount = productCount;
        this.createdAt = createdAt;
    }

    /**
     * Gets the category ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the category ID.
     *
     * @param id the ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the category name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the category name.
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

    /**
     * Gets the product count.
     *
     * @return the number of products
     */
    public int getProductCount() {
        return productCount;
    }

    /**
     * Sets the product count.
     *
     * @param productCount the number of products
     */
    public void setProductCount(int productCount) {
        this.productCount = productCount;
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
}
