package com.f1merchandise.dto.request;

/**
 * Data Transfer Object for updating an F1 team.
 */
public class UpdateTeamRequest {

    private String name;
    private String slug;
    private String color;
    private String logo;
    private String description;
    private Boolean isActive;

    /**
     * Default constructor.
     */
    public UpdateTeamRequest() {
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
     * @return the active status, may be null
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
