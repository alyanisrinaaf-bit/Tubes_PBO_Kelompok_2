package com.f1merchandise.service;

import com.f1merchandise.dto.request.LoginRequest;
import com.f1merchandise.dto.request.RegisterRequest;
import com.f1merchandise.dto.response.LoginResponse;
import com.f1merchandise.dto.response.UserResponse;

/**
 * Service interface for customer authentication operations.
 * Defines the contract for register, login, logout, and current user retrieval.
 */
public interface CustomerAuthService {

    /**
     * Registers a new customer account.
     *
     * @param request the registration request containing customer details
     * @return the registered user information
     * @throws com.f1merchandise.exception.ValidationException if request data is invalid
     * @throws com.f1merchandise.exception.ValidationException if email already exists
     */
    UserResponse register(RegisterRequest request);

    /**
     * Authenticates a customer with email and password.
     * Only CUSTOMER users are allowed to login.
     *
     * @param request the login request containing email and password
     * @return the login response with token and user information
     * @throws com.f1merchandise.exception.UnauthorizedException if credentials are invalid or user is not customer
     * @throws com.f1merchandise.exception.ValidationException if request data is invalid
     */
    LoginResponse login(LoginRequest request);

    /**
     * Logs out a customer by invalidating their token.
     *
     * @param token the Bearer token to invalidate
     */
    void logout(String token);

    /**
     * Gets the current authenticated customer information.
     *
     * @param token the Bearer token
     * @return the user information
     * @throws com.f1merchandise.exception.UnauthorizedException if token is invalid or expired
     */
    UserResponse getCurrentUser(String token);
}
