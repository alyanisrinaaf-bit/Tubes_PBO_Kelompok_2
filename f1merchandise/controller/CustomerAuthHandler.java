package com.f1merchandise.controller;

import com.f1merchandise.dto.request.LoginRequest;
import com.f1merchandise.dto.request.RegisterRequest;
import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.LoginResponse;
import com.f1merchandise.dto.response.UserResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.UnauthorizedException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.User;
import com.f1merchandise.security.CustomerAuthFilter;
import com.f1merchandise.service.CustomerAuthService;
import com.f1merchandise.util.CorsUtil;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * HTTP handler for customer authentication endpoints.
 * Handles registration, login, logout, and current user retrieval for customers.
 */
public class CustomerAuthHandler implements HttpHandler {

    private final CustomerAuthService customerAuthService;

    /**
     * Constructs a new CustomerAuthHandler with the given service.
     *
     * @param customerAuthService the customer authentication service
     */
    public CustomerAuthHandler(CustomerAuthService customerAuthService) {
        this.customerAuthService = customerAuthService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Add CORS headers for cross-origin requests
        CorsUtil.addCorsHeaders(exchange);
        if (CorsUtil.handlePreflight(exchange)) {
            return;
        }

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            // Route requests based on path and method
            if (path.equals("/api/customer/auth/register") && method.equals("POST")) {
                handleRegister(exchange);
            } else if (path.equals("/api/customer/auth/login") && method.equals("POST")) {
                handleLogin(exchange);
            } else if (path.equals("/api/customer/auth/logout") && method.equals("POST")) {
                handleLogout(exchange);
            } else if (path.equals("/api/customer/auth/me") && method.equals("GET")) {
                handleGetCurrentUser(exchange);
            } else {
                sendResponse(exchange, 404, ApiResponse.error("Endpoint not found"));
            }
        } catch (ValidationException exception) {
            sendResponse(exchange, 400, ApiResponse.error(exception.getMessage()));
        } catch (UnauthorizedException exception) {
            sendResponse(exchange, 401, ApiResponse.error(exception.getMessage()));
        } catch (DatabaseException exception) {
            System.err.println("Database error: " + exception.getMessage());
            exception.printStackTrace();
            sendResponse(exchange, 500, ApiResponse.error("Database error occurred"));
        } catch (Exception exception) {
            System.err.println("Unexpected error: " + exception.getMessage());
            exception.printStackTrace();
            sendResponse(exchange, 500, ApiResponse.error("An unexpected error occurred"));
        }
    }

    /**
     * Handles the register request.
     * POST /api/customer/auth/register
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleRegister(HttpExchange exchange) throws IOException {
        // Parse request body
        RegisterRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, RegisterRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        // Perform registration
        UserResponse userResponse = customerAuthService.register(request);

        // Send success response
        sendResponse(exchange, 201, ApiResponse.success("Registration successful", userResponse));
    }

    /**
     * Handles the login request.
     * POST /api/customer/auth/login
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleLogin(HttpExchange exchange) throws IOException {
        // Parse request body
        LoginRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, LoginRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        // Perform login
        LoginResponse loginResponse = customerAuthService.login(request);

        // Send success response
        sendResponse(exchange, 200, ApiResponse.success("Login successful", loginResponse));
    }

    /**
     * Handles the logout request.
     * POST /api/customer/auth/logout
     * Requires authentication.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleLogout(HttpExchange exchange) throws IOException {
        // Get token from exchange attributes (set by CustomerAuthFilter)
        String token = (String) exchange.getAttribute(CustomerAuthFilter.CURRENT_TOKEN_ATTRIBUTE);

        if (token == null) {
            // Fallback: extract from header directly
            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7).trim();
            }
        }

        // Perform logout
        customerAuthService.logout(token);

        // Send success response
        sendResponse(exchange, 200, ApiResponse.success("Logout successful"));
    }

    /**
     * Handles the get current user request.
     * GET /api/customer/auth/me
     * Requires authentication.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetCurrentUser(HttpExchange exchange) throws IOException {
        // Get user from exchange attributes (set by CustomerAuthFilter)
        User currentUser = (User) exchange.getAttribute(CustomerAuthFilter.CURRENT_USER_ATTRIBUTE);

        if (currentUser != null) {
            // User already validated by filter, create response
            UserResponse userResponse = new UserResponse(
                    currentUser.getId(),
                    currentUser.getName(),
                    currentUser.getEmail(),
                    currentUser.getRole().name()
            );
            sendResponse(exchange, 200, ApiResponse.success("User retrieved successfully", userResponse));
        } else {
            // Fallback: use service to get user (shouldn't happen if filter is working)
            String token = (String) exchange.getAttribute(CustomerAuthFilter.CURRENT_TOKEN_ATTRIBUTE);
            if (token == null) {
                String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    token = authHeader.substring(7).trim();
                }
            }

            if (token == null) {
                sendResponse(exchange, 401, ApiResponse.error("Authentication required"));
                return;
            }

            UserResponse userResponse = customerAuthService.getCurrentUser(token);
            sendResponse(exchange, 200, ApiResponse.success("User retrieved successfully", userResponse));
        }
    }

    /**
     * Sends an HTTP response with the given status code and body.
     *
     * @param exchange   the HTTP exchange
     * @param statusCode the HTTP status code
     * @param response   the response object to serialize as JSON
     * @throws IOException if an I/O error occurs
     */
    private void sendResponse(HttpExchange exchange, int statusCode, Object response) throws IOException {
        String jsonResponse = JsonUtil.toJson(response);
        byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);

        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }
}
