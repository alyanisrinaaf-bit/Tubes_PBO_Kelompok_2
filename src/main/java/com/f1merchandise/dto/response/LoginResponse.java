package com.f1merchandise.dto.response;

/**
 * Data Transfer Object for login responses.
 * Contains the authentication token and user information.
 */
public class LoginResponse {

    private String token;
    private long expiresIn;
    private UserResponse user;

    /**
     * Default constructor.
     */
    public LoginResponse() {
    }

    /**
     * Constructor with all fields.
     *
     * @param token     the authentication token
     * @param expiresIn the token expiration time in seconds
     * @param user      the authenticated user information
     */
    public LoginResponse(String token, long expiresIn, UserResponse user) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    /**
     * Gets the authentication token.
     *
     * @return the token
     */
    public String getToken() {
        return token;
    }

    /**
     * Sets the authentication token.
     *
     * @param token the token
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Gets the token expiration time in seconds.
     *
     * @return the expiration time in seconds
     */
    public long getExpiresIn() {
        return expiresIn;
    }

    /**
     * Sets the token expiration time in seconds.
     *
     * @param expiresIn the expiration time in seconds
     */
    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    /**
     * Gets the user information.
     *
     * @return the user response
     */
    public UserResponse getUser() {
        return user;
    }

    /**
     * Sets the user information.
     *
     * @param user the user response
     */
    public void setUser(UserResponse user) {
        this.user = user;
    }
}
