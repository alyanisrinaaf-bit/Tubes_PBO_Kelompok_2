package com.f1merchandise.service;

import com.f1merchandise.dto.request.LoginRequest;
import com.f1merchandise.dto.response.LoginResponse;
import com.f1merchandise.dto.response.UserResponse;

/**
 * Service interface for authentication operations.
 * Defines the contract for login, logout, and current user retrieval.
 */
public interface AuthService {

    /**
     * Authenticates a user with email and password.
     * Only ADMIN users are allowed to login.
     *
     * @param request the login request containing email and password
     * @return the login response with token and user information
     * @throws com.f1merchandise.exception.UnauthorizedException if credentials are invalid or user is not admin
     * @throws com.f1merchandise.exception.ValidationException if request data is invalid
     */
    LoginResponse login(LoginRequest request);

    /**
     * Logs out a user by invalidating their token.
     *
     * @param token the Bearer token to invalidate
     */
    void logout(String token);

    /**
     * Gets the current authenticated user information.
     *
     * @param token the Bearer token
     * @return the user information
     * @throws com.f1merchandise.exception.UnauthorizedException if token is invalid or expired
     */
    UserResponse getCurrentUser(String token);
}
