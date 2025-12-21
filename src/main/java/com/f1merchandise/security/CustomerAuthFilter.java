package com.f1merchandise.security;

import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.enums.UserRole;
import com.f1merchandise.model.ApiToken;
import com.f1merchandise.model.User;
import com.f1merchandise.repository.ApiTokenRepository;
import com.f1merchandise.repository.UserRepository;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Authentication filter for customer-only endpoints.
 * Validates Bearer tokens and ensures user has CUSTOMER role.
 */
public class CustomerAuthFilter extends Filter {

    /**
     * Attribute key for storing the authenticated user in the exchange.
     */
    public static final String CURRENT_USER_ATTRIBUTE = "currentUser";

    /**
     * Attribute key for storing the token in the exchange.
     */
    public static final String CURRENT_TOKEN_ATTRIBUTE = "currentToken";

    private final ApiTokenRepository apiTokenRepository;
    private final UserRepository userRepository;

    /**
     * Constructs a new CustomerAuthFilter with the given repositories.
     *
     * @param apiTokenRepository the API token repository
     * @param userRepository     the user repository
     */
    public CustomerAuthFilter(ApiTokenRepository apiTokenRepository, UserRepository userRepository) {
        this.apiTokenRepository = apiTokenRepository;
        this.userRepository = userRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");

        // Check if Authorization header exists and has Bearer prefix
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendUnauthorizedResponse(exchange, "Missing or invalid Authorization header");
            return;
        }

        // Extract token from header
        String token = authHeader.substring(7).trim();

        if (token.isEmpty()) {
            sendUnauthorizedResponse(exchange, "Token is empty");
            return;
        }

        // Find token in database
        Optional<ApiToken> apiTokenOptional = apiTokenRepository.findByToken(token);
        if (apiTokenOptional.isEmpty()) {
            sendUnauthorizedResponse(exchange, "Invalid token");
            return;
        }

        ApiToken apiToken = apiTokenOptional.get();

        // Check if token is expired
        if (apiToken.isExpired()) {
            apiTokenRepository.deleteByToken(token);
            sendUnauthorizedResponse(exchange, "Token expired");
            return;
        }

        // Find user by ID from token
        Optional<User> userOptional = userRepository.findById(apiToken.getUserId());
        if (userOptional.isEmpty()) {
            sendUnauthorizedResponse(exchange, "User not found");
            return;
        }

        User user = userOptional.get();

        // Check if user is active
        if (user.getIsActive() == null || !user.getIsActive()) {
            sendUnauthorizedResponse(exchange, "Account is inactive");
            return;
        }

        // Check if user has CUSTOMER role
        if (user.getRole() != UserRole.CUSTOMER) {
            sendUnauthorizedResponse(exchange, "Access denied. Customer only.");
            return;
        }

        // Store user and token in exchange attributes for use in handlers
        exchange.setAttribute(CURRENT_USER_ATTRIBUTE, user);
        exchange.setAttribute(CURRENT_TOKEN_ATTRIBUTE, token);

        // Continue to the next filter or handler
        chain.doFilter(exchange);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String description() {
        return "Bearer Token Authentication Filter for Customer endpoints";
    }

    /**
     * Sends an unauthorized response with the given message.
     *
     * @param exchange the HTTP exchange
     * @param message  the error message
     * @throws IOException if an I/O error occurs
     */
    private void sendUnauthorizedResponse(HttpExchange exchange, String message) throws IOException {
        ApiResponse<Void> response = ApiResponse.error(message);
        String jsonResponse = JsonUtil.toJson(response);
        byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(401, responseBytes.length);

        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }
}
