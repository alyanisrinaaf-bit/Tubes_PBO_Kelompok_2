package com.f1merchandise.model;

import java.time.LocalDateTime;

/**
 * Model class representing an F1 team in the system.
 * Maps to the 'teams' table in the database.
 */
public class Team {

    private Long id;
    private String name;
    private String slug;
    private String color;
    private String logo;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Default constructor.
     */
    public Team() {
    }

    /**
     * Gets the team ID.
     *
     * @return the team ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the team ID.
     *
     * @param id the team ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the team name.
     *
     * @return the team name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the team name.
     *
     * @param name the team name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the URL-friendly slug.
     *
     * @return the slug
     */
    public String getSlug() {
        return slug;
    }

    /**
     * Sets the URL-friendly slug.
     *
     * @param slug the slug
     */
    public void setSlug(String slug) {
        this.slug = slug;
    }

    /**
     * Gets the team's hex color code.
     *
     * @return the hex color code (e.g., #DC0000)
     */
    public String getColor() {
        return color;
    }

    /**
     * Sets the team's hex color code.
     *
     * @param color the hex color code
     */
    public void setColor(String color) {
        this.color = color;
    }

    /**
     * Gets the team logo path.
     *
     * @return the logo path
     */
    public String getLogo() {
        return logo;
    }

    /**
     * Sets the team logo path.
     *
     * @param logo the logo path
     */
    public void setLogo(String logo) {
        this.logo = logo;
    }

    /**
     * Gets the team description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the team description.
     *
     * @param description the description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the active status.
     *
     * @return true if team is active, false otherwise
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
}
