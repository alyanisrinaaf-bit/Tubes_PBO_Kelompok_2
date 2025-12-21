package com.f1merchandise.controller;

import com.f1merchandise.dto.request.CreateCategoryRequest;
import com.f1merchandise.dto.request.UpdateCategoryRequest;
import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.CategoryResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.service.CategoryService;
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
 * HTTP handler for category management endpoints.
 * Handles CRUD operations for product categories.
 */
public class CategoryHandler implements HttpHandler {

    private static final Pattern CATEGORY_ID_PATTERN = Pattern.compile("/api/admin/categories/(\\d+)");
    private static final String CATEGORIES_BASE_PATH = "/api/admin/categories";

    private final CategoryService categoryService;

    /**
     * Constructs a new CategoryHandler with the given service.
     *
     * @param categoryService the category service for business logic
     */
    public CategoryHandler(CategoryService categoryService) {
        this.categoryService = categoryService;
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
            Matcher idMatcher = CATEGORY_ID_PATTERN.matcher(path);

            if (idMatcher.matches()) {
                Long categoryId = Long.parseLong(idMatcher.group(1));
                handleCategoryByIdRequest(exchange, method, categoryId);
            } else if (path.equals(CATEGORIES_BASE_PATH)) {
                handleCategoriesRequest(exchange, method);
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
     * Handles requests to /api/admin/categories (collection).
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @throws IOException if an I/O error occurs
     */
    private void handleCategoriesRequest(HttpExchange exchange, String method) throws IOException {
        switch (method) {
            case "GET" -> handleGetAllCategories(exchange);
            case "POST" -> handleCreateCategory(exchange);
            default -> sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles requests to /api/admin/categories/{id} (individual resource).
     *
     * @param exchange   the HTTP exchange
     * @param method     the HTTP method
     * @param categoryId the category ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleCategoryByIdRequest(HttpExchange exchange, String method, Long categoryId) throws IOException {
        switch (method) {
            case "GET" -> handleGetCategoryById(exchange, categoryId);
            case "PUT" -> handleUpdateCategory(exchange, categoryId);
            case "DELETE" -> handleDeleteCategory(exchange, categoryId);
            default -> sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles GET /api/admin/categories - list all categories with pagination.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetAllCategories(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);

        // Parse pagination parameters
        int page = parseIntParam(queryParams.get("page"), 0);
        int size = parseIntParam(queryParams.get("size"), 10);

        // Get paginated categories
        PaginatedResponse<CategoryResponse> response = categoryService.findAll(page, size);

        sendResponse(exchange, 200, ApiResponse.success("Categories retrieved successfully", response));
    }

    /**
     * Handles GET /api/admin/categories/{id} - get category by ID.
     *
     * @param exchange   the HTTP exchange
     * @param categoryId the category ID
     * @throws IOException if an I/O error occurs
     */
    private void handleGetCategoryById(HttpExchange exchange, Long categoryId) throws IOException {
        CategoryResponse categoryResponse = categoryService.findById(categoryId);
        sendResponse(exchange, 200, ApiResponse.success("Category retrieved successfully", categoryResponse));
    }

    /**
     * Handles POST /api/admin/categories - create new category.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleCreateCategory(HttpExchange exchange) throws IOException {
        CreateCategoryRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, CreateCategoryRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        CategoryResponse createdCategory = categoryService.create(request);
        sendResponse(exchange, 201, ApiResponse.success("Category created successfully", createdCategory));
    }

    /**
     * Handles PUT /api/admin/categories/{id} - update existing category.
     *
     * @param exchange   the HTTP exchange
     * @param categoryId the category ID
     * @throws IOException if an I/O error occurs
     */
    private void handleUpdateCategory(HttpExchange exchange, Long categoryId) throws IOException {
        UpdateCategoryRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, UpdateCategoryRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        CategoryResponse updatedCategory = categoryService.update(categoryId, request);
        sendResponse(exchange, 200, ApiResponse.success("Category updated successfully", updatedCategory));
    }

    /**
     * Handles DELETE /api/admin/categories/{id} - delete category.
     *
     * @param exchange   the HTTP exchange
     * @param categoryId the category ID
     * @throws IOException if an I/O error occurs
     */
    private void handleDeleteCategory(HttpExchange exchange, Long categoryId) throws IOException {
        categoryService.delete(categoryId);
        sendResponse(exchange, 200, ApiResponse.success("Category deleted successfully"));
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
