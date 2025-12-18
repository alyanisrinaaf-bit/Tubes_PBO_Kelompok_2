package com.f1merchandise.service.impl;

import com.f1merchandise.config.ConfigLoader;
import com.f1merchandise.dto.request.LoginRequest;
import com.f1merchandise.dto.response.LoginResponse;
import com.f1merchandise.dto.response.UserResponse;
import com.f1merchandise.enums.UserRole;
import com.f1merchandise.exception.UnauthorizedException;
import com.f1merchandise.model.ApiToken;
import com.f1merchandise.model.User;
import com.f1merchandise.repository.ApiTokenRepository;
import com.f1merchandise.repository.UserRepository;
import com.f1merchandise.service.AuthService;
import com.f1merchandise.util.PasswordUtil;
import com.f1merchandise.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementation of the AuthService interface.
 * Handles user authentication, token management, and user retrieval.
 */
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final ApiTokenRepository apiTokenRepository;
    private final int tokenExpirationHours;

    /**
     * Constructs a new AuthServiceImpl with the given repositories.
     *
     * @param userRepository     the user repository for user operations
     * @param apiTokenRepository the API token repository for token operations
     */
    public AuthServiceImpl(UserRepository userRepository, ApiTokenRepository apiTokenRepository) {
        this.userRepository = userRepository;
        this.apiTokenRepository = apiTokenRepository;
        this.tokenExpirationHours = ConfigLoader.getInstance().getIntOrDefault("token.expiration.hours", 24);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LoginResponse login(LoginRequest request) {
        // Validate request
        ValidationUtil.validateNotBlank(request.getEmail(), "Email");
        ValidationUtil.validateNotBlank(request.getPassword(), "Password");
        ValidationUtil.validateEmail(request.getEmail());

        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        // Verify password
        if (!PasswordUtil.verifyPassword(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        // Check if user is active
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new UnauthorizedException("Account is inactive");
        }

        // Check if user is admin
        if (user.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedException("Access denied. Admin only.");
        }

        // Generate token
        String tokenString = generateToken();

        // Calculate expiration
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(tokenExpirationHours);

        // Create and save token
        ApiToken apiToken = new ApiToken();
        apiToken.setUserId(user.getId());
        apiToken.setToken(tokenString);
        apiToken.setExpiresAt(expiresAt);
        apiToken.setCreatedAt(LocalDateTime.now());
        apiTokenRepository.save(apiToken);

        // Calculate expiration in seconds
        long expiresInSeconds = tokenExpirationHours * 3600L;

        // Build response
        UserResponse userResponse = mapToUserResponse(user);
        return new LoginResponse(tokenString, expiresInSeconds, userResponse);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void logout(String token) {
        if (token != null && !token.isBlank()) {
            apiTokenRepository.deleteByToken(token);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse getCurrentUser(String token) {
        ValidationUtil.validateNotBlank(token, "Token");

        // Find token in database
        ApiToken apiToken = apiTokenRepository.findByToken(token)
                .orElseThrow(() -> new UnauthorizedException("Invalid token"));

        // Check if token is expired
        if (apiToken.isExpired()) {
            apiTokenRepository.deleteByToken(token);
            throw new UnauthorizedException("Token expired");
        }

        // Find user by ID from token
        User user = userRepository.findById(apiToken.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        // Check if user is still active and admin
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new UnauthorizedException("Account is inactive");
        }

        if (user.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedException("Access denied");
        }

        return mapToUserResponse(user);
    }

    /**
     * Generates a unique token string using UUID.
     *
     * @return the generated token string
     */
    private String generateToken() {
        return UUID.randomUUID().toString();
    }

    /**
     * Maps a User entity to a UserResponse DTO.
     *
     * @param user the User entity
     * @return the UserResponse DTO
     */
    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
