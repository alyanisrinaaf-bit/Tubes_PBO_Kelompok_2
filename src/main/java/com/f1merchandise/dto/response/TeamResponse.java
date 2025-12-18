package com.f1merchandise.dto.response;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for team response.
 * Contains team data plus product count.
 */
public class TeamResponse {

    private Long id;
    private String name;
    private String slug;
    private String color;
    private String logo;
    private String description;
    private Boolean isActive;
    private int productCount;
    private LocalDateTime createdAt;

    /**
     * Default constructor.
     */
    public TeamResponse() {
    }

    /**
     * Constructor with all fields.
     *
     * @param id           the team ID
     * @param name         the team name
     * @param slug         the URL slug
     * @param color        the hex color code
     * @param logo         the logo path
     * @param description  the description
     * @param isActive     the active status
     * @param productCount the number of products associated with this team
     * @param createdAt    the creation timestamp
     */
    public TeamResponse(Long id, String name, String slug, String color, String logo,
                        String description, Boolean isActive, int productCount, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.color = color;
        this.logo = logo;
        this.description = description;
        this.isActive = isActive;
        this.productCount = productCount;
        this.createdAt = createdAt;
    }

    /**
     * Gets the team ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the team ID.
     *
     * @param id the ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the team name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the team name.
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
     * Gets the color.
     *
     * @return the hex color code
     */
    public String getColor() {
        return color;
    }

    /**
     * Sets the color.
     *
     * @param color the hex color code
     */
    public void setColor(String color) {
        this.color = color;
    }

    /**
     * Gets the logo path.
     *
     * @return the logo path
     */
    public String getLogo() {
        return logo;
    }

    /**
     * Sets the logo path.
     *
     * @param logo the logo path
     */
    public void setLogo(String logo) {
        this.logo = logo;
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
