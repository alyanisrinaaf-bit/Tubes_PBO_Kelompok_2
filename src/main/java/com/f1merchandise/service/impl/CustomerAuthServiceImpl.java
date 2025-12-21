package com.f1merchandise.service.impl;

import com.f1merchandise.config.ConfigLoader;
import com.f1merchandise.dto.request.LoginRequest;
import com.f1merchandise.dto.request.RegisterRequest;
import com.f1merchandise.dto.response.LoginResponse;
import com.f1merchandise.dto.response.UserResponse;
import com.f1merchandise.enums.UserRole;
import com.f1merchandise.exception.UnauthorizedException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.ApiToken;
import com.f1merchandise.model.User;
import com.f1merchandise.repository.ApiTokenRepository;
import com.f1merchandise.repository.UserRepository;
import com.f1merchandise.service.CustomerAuthService;
import com.f1merchandise.util.PasswordUtil;
import com.f1merchandise.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of the CustomerAuthService interface.
 * Handles customer registration, authentication, token management, and user retrieval.
 */
public class CustomerAuthServiceImpl implements CustomerAuthService {

    private final UserRepository userRepository;
    private final ApiTokenRepository apiTokenRepository;
    private final int tokenExpirationHours;

    /**
     * Constructs a new CustomerAuthServiceImpl with the given repositories.
     *
     * @param userRepository     the user repository for user operations
     * @param apiTokenRepository the API token repository for token operations
     */
    public CustomerAuthServiceImpl(UserRepository userRepository, ApiTokenRepository apiTokenRepository) {
        this.userRepository = userRepository;
        this.apiTokenRepository = apiTokenRepository;
        this.tokenExpirationHours = ConfigLoader.getInstance().getIntOrDefault("token.expiration.hours", 24);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse register(RegisterRequest request) {
        // Validate required fields
        ValidationUtil.validateNotBlank(request.getName(), "Name");
        ValidationUtil.validateMinLength(request.getName(), 2, "Name");
        ValidationUtil.validateNotBlank(request.getEmail(), "Email");
        ValidationUtil.validateEmail(request.getEmail());
        ValidationUtil.validateNotBlank(request.getPassword(), "Password");
        ValidationUtil.validateMinLength(request.getPassword(), 8, "Password");

        // Check if email already exists
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new ValidationException("Email already registered");
        }

        // Create new user with CUSTOMER role
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(PasswordUtil.hashPassword(request.getPassword()));
        user.setRole(UserRole.CUSTOMER);
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        // Save user
        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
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

        // Check if user is customer
        if (user.getRole() != UserRole.CUSTOMER) {
            throw new UnauthorizedException("Access denied. Customer only.");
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

        // Check if user is still active and customer
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new UnauthorizedException("Account is inactive");
        }

        if (user.getRole() != UserRole.CUSTOMER) {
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
