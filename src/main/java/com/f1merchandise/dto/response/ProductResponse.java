package com.f1merchandise.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for product response.
 * Contains product data plus embedded team and category info.
 */
public class ProductResponse {

    private Long id;
    private String name;
    private String slug;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String image;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private TeamInfo team;
    private CategoryInfo category;

    /**
     * Default constructor.
     */
    public ProductResponse() {
    }

    /**
     * Gets the product ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the product ID.
     *
     * @param id the ID
     */
    public void setId(Long id) {
        this.id = id;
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
     * Gets the update timestamp.
     *
     * @return the update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the update timestamp.
     *
     * @param updatedAt the update timestamp
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Gets the team info.
     *
     * @return the team info
     */
    public TeamInfo getTeam() {
        return team;
    }

    /**
     * Sets the team info.
     *
     * @param team the team info
     */
    public void setTeam(TeamInfo team) {
        this.team = team;
    }

    /**
     * Gets the category info.
     *
     * @return the category info
     */
    public CategoryInfo getCategory() {
        return category;
    }

    /**
     * Sets the category info.
     *
     * @param category the category info
     */
    public void setCategory(CategoryInfo category) {
        this.category = category;
    }

    /**
     * Embedded team information for product response.
     */
    public static class TeamInfo {
        private Long id;
        private String name;
        private String slug;
        private String color;

        /**
         * Default constructor.
         */
        public TeamInfo() {
        }

        /**
         * Constructor with all fields.
         *
         * @param id    the team ID
         * @param name  the team name
         * @param slug  the team slug
         * @param color the team color
         */
        public TeamInfo(Long id, String name, String slug, String color) {
            this.id = id;
            this.name = name;
            this.slug = slug;
            this.color = color;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getSlug() {
            return slug;
        }

        public void setSlug(String slug) {
            this.slug = slug;
        }

        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }
    }

    /**
     * Embedded category information for product response.
     */
    public static class CategoryInfo {
        private Long id;
        private String name;
        private String slug;

        /**
         * Default constructor.
         */
        public CategoryInfo() {
        }

        /**
         * Constructor with all fields.
         *
         * @param id   the category ID
         * @param name the category name
         * @param slug the category slug
         */
        public CategoryInfo(Long id, String name, String slug) {
            this.id = id;
            this.name = name;
            this.slug = slug;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getSlug() {
            return slug;
        }

        public void setSlug(String slug) {
            this.slug = slug;
        }
    }
}
