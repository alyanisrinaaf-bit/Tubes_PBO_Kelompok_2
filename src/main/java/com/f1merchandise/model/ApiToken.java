package com.f1merchandise.model;

import java.time.LocalDateTime;

/**
 * Model class representing an API token for authentication.
 * Maps to the 'api_tokens' table in the database.
 */
public class ApiToken {

    private Long id;
    private Long userId;
    private String token;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;

    /**
     * Default constructor.
     */
    public ApiToken() {
    }

    /**
     * Gets the token ID.
     *
     * @return the token ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the token ID.
     *
     * @param id the token ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the user ID associated with this token.
     *
     * @return the user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user ID associated with this token.
     *
     * @param userId the user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Gets the token string.
     *
     * @return the token string
     */
    public String getToken() {
        return token;
    }

    /**
     * Sets the token string.
     *
     * @param token the token string
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Gets the token expiration timestamp.
     *
     * @return the expiration timestamp, or null if no expiration
     */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    /**
     * Sets the token expiration timestamp.
     *
     * @param expiresAt the expiration timestamp
     */
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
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
     * Checks if the token has expired.
     *
     * @return true if expired, false otherwise
     */
    public boolean isExpired() {
        if (expiresAt == null) {
            return false; // No expiration set
        }
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
