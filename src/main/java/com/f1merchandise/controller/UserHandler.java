package com.f1merchandise.controller;

import com.f1merchandise.dto.request.CreateUserRequest;
import com.f1merchandise.dto.request.UpdateUserRequest;
import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.dto.response.UserResponse;
import com.f1merchandise.enums.UserRole;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.User;
import com.f1merchandise.security.AuthFilter;
import com.f1merchandise.service.UserService;
import com.f1merchandise.util.CorsUtil;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTTP handler for user management endpoints.
 * Handles CRUD operations for users.
 */
public class UserHandler implements HttpHandler {

    private static final Pattern USER_ID_PATTERN = Pattern.compile("/api/admin/users/(\\d+)");
    private static final String USERS_BASE_PATH = "/api/admin/users";

    private final UserService userService;

    /**
     * Constructs a new UserHandler with the given service.
     *
     * @param userService the user service for business logic
     */
    public UserHandler(UserService userService) {
        this.userService = userService;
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
            Matcher idMatcher = USER_ID_PATTERN.matcher(path);

            if (idMatcher.matches()) {
                Long userId = Long.parseLong(idMatcher.group(1));
                handleUserByIdRequest(exchange, method, userId);
            } else if (path.equals(USERS_BASE_PATH)) {
                handleUsersRequest(exchange, method);
            } else {
                sendResponse(exchange, 404, ApiResponse.error("Endpoint not found"));
            }
        } catch (ResourceNotFoundException exception) {
            sendResponse(exchange, 404, ApiResponse.error(exception.getMessage()));
        } catch (ValidationException exception) {
            sendResponse(exchange, 400, ApiResponse.error(exception.getMessage()));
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
     * Handles requests to /api/admin/users (collection).
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @throws IOException if an I/O error occurs
     */
    private void handleUsersRequest(HttpExchange exchange, String method) throws IOException {
        switch (method) {
            case "GET" -> handleGetAllUsers(exchange);
            case "POST" -> handleCreateUser(exchange);
            default -> sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles requests to /api/admin/users/{id} (individual resource).
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @param userId   the user ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleUserByIdRequest(HttpExchange exchange, String method, Long userId) throws IOException {
        switch (method) {
            case "GET" -> handleGetUserById(exchange, userId);
            case "PUT" -> handleUpdateUser(exchange, userId);
            case "DELETE" -> handleDeleteUser(exchange, userId);
            default -> sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles GET /api/admin/users - list all users with optional filters.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetAllUsers(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);

        // Parse pagination parameters
        int page = parseIntParam(queryParams.get("page"), 0);
        int size = parseIntParam(queryParams.get("size"), 10);

        // Parse filter parameters
        UserRole roleFilter = parseRoleParam(queryParams.get("role"));
        Boolean activeFilter = parseBooleanParam(queryParams.get("active"));
        String search = queryParams.get("search");

        // Get paginated users
        PaginatedResponse<UserResponse> response = userService.findAll(page, size, roleFilter, activeFilter, search);

        sendResponse(exchange, 200, ApiResponse.success("Users retrieved successfully", response));
    }

    /**
     * Handles GET /api/admin/users/{id} - get user by ID.
     *
     * @param exchange the HTTP exchange
     * @param userId   the user ID
     * @throws IOException if an I/O error occurs
     */
    private void handleGetUserById(HttpExchange exchange, Long userId) throws IOException {
        UserResponse userResponse = userService.findById(userId);
        sendResponse(exchange, 200, ApiResponse.success("User retrieved successfully", userResponse));
    }

    /**
     * Handles POST /api/admin/users - create new user.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleCreateUser(HttpExchange exchange) throws IOException {
        CreateUserRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, CreateUserRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        UserResponse createdUser = userService.create(request);
        sendResponse(exchange, 201, ApiResponse.success("User created successfully", createdUser));
    }

    /**
     * Handles PUT /api/admin/users/{id} - update existing user.
     *
     * @param exchange the HTTP exchange
     * @param userId   the user ID
     * @throws IOException if an I/O error occurs
     */
    private void handleUpdateUser(HttpExchange exchange, Long userId) throws IOException {
        UpdateUserRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, UpdateUserRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        UserResponse updatedUser = userService.update(userId, request);
        sendResponse(exchange, 200, ApiResponse.success("User updated successfully", updatedUser));
    }

    /**
     * Handles DELETE /api/admin/users/{id} - delete user.
     *
     * @param exchange the HTTP exchange
     * @param userId   the user ID
     * @throws IOException if an I/O error occurs
     */
    private void handleDeleteUser(HttpExchange exchange, Long userId) throws IOException {
        // Get current user from exchange attributes (set by AuthFilter)
        User currentUser = (User) exchange.getAttribute(AuthFilter.CURRENT_USER_ATTRIBUTE);

        Long currentUserId = null;
        if (currentUser != null) {
            currentUserId = currentUser.getId();
        }

        userService.delete(userId, currentUserId);
        sendResponse(exchange, 200, ApiResponse.success("User deleted successfully"));
    }

    /**
     * Parses query parameters from the request URI.
     *
     * @param exchange the HTTP exchange
     * @return a map of query parameter name-value pairs
     */
    private Map<String, String> parseQueryParams(HttpExchange exchange) {
        Map<String, String> queryParams = new HashMap<>();
        String query = exchange.getRequestURI().getQuery();

        if (query != null && !query.isEmpty()) {
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                int equalsIndex = pair.indexOf('=');
                if (equalsIndex > 0) {
                    String key = URLDecoder.decode(pair.substring(0, equalsIndex), StandardCharsets.UTF_8);
                    String value = equalsIndex < pair.length() - 1
                            ? URLDecoder.decode(pair.substring(equalsIndex + 1), StandardCharsets.UTF_8)
                            : "";
                    queryParams.put(key, value);
                }
            }
        }

        return queryParams;
    }

    /**
     * Parses an integer parameter with a default value.
     *
     * @param value        the string value to parse
     * @param defaultValue the default value if parsing fails
     * @return the parsed integer or default value
     */
    private int parseIntParam(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    /**
     * Parses a role parameter to UserRole enum.
     *
     * @param value the string value to parse
     * @return the UserRole enum or null if invalid/empty
     */
    private UserRole parseRoleParam(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return UserRole.fromString(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    /**
     * Parses a boolean parameter.
     *
     * @param value the string value to parse
     * @return Boolean value or null if invalid/empty
     */
    private Boolean parseBooleanParam(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return "true".equalsIgnoreCase(value) ? Boolean.TRUE :
               "false".equalsIgnoreCase(value) ? Boolean.FALSE : null;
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
