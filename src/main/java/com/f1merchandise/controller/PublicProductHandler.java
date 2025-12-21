package com.f1merchandise.controller;

import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.service.PublicProductService;
import com.f1merchandise.util.CorsUtil;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTTP handler for public product browsing endpoints.
 * No authentication required for these endpoints.
 */
public class PublicProductHandler implements HttpHandler {

    private static final Pattern PRODUCT_ID_PATTERN = Pattern.compile("/api/products/(\\d+)");

    private final PublicProductService publicProductService;

    /**
     * Constructs a new PublicProductHandler with the given service.
     *
     * @param publicProductService the public product service
     */
    public PublicProductHandler(PublicProductService publicProductService) {
        this.publicProductService = publicProductService;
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

        // Only allow GET requests for public endpoints
        if (!method.equals("GET")) {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
            return;
        }

        try {
            // Route requests based on path
            if (path.equals("/api/products")) {
                handleGetProducts(exchange);
            } else if (path.matches("/api/products/\\d+")) {
                handleGetProductById(exchange, path);
            } else if (path.equals("/api/teams")) {
                handleGetTeams(exchange);
            } else if (path.equals("/api/categories")) {
                handleGetCategories(exchange);
            } else {
                sendResponse(exchange, 404, ApiResponse.error("Endpoint not found"));
            }
        } catch (ResourceNotFoundException exception) {
            sendResponse(exchange, 404, ApiResponse.error(exception.getMessage()));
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
     * Handles GET /api/products - List products with filters.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetProducts(HttpExchange exchange) throws IOException {
        // Parse query parameters
        Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getQuery());

        int page = parseIntOrDefault(queryParams.get("page"), 0);
        int size = parseIntOrDefault(queryParams.get("size"), 10);
        Long teamId = parseLongOrNull(queryParams.get("teamId"));
        Long categoryId = parseLongOrNull(queryParams.get("categoryId"));
        String search = queryParams.get("search");

        // Limit page size
        if (size > 100) {
            size = 100;
        }
        if (size < 1) {
            size = 10;
        }

        PaginatedResponse<Map<String, Object>> response = publicProductService.getProducts(
                page, size, teamId, categoryId, search);

        sendResponse(exchange, 200, ApiResponse.success("Products retrieved successfully", response));
    }

    /**
     * Handles GET /api/products/{id} - Get product by ID.
     *
     * @param exchange the HTTP exchange
     * @param path     the request path
     * @throws IOException if an I/O error occurs
     */
    private void handleGetProductById(HttpExchange exchange, String path) throws IOException {
        Matcher matcher = PRODUCT_ID_PATTERN.matcher(path);
        if (!matcher.matches()) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid product ID"));
            return;
        }

        Long productId = Long.parseLong(matcher.group(1));
        Map<String, Object> product = publicProductService.getProductById(productId);

        sendResponse(exchange, 200, ApiResponse.success("Product retrieved successfully", product));
    }

    /**
     * Handles GET /api/teams - List active teams.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetTeams(HttpExchange exchange) throws IOException {
        List<Map<String, Object>> teams = publicProductService.getActiveTeams();
        sendResponse(exchange, 200, ApiResponse.success("Teams retrieved successfully", teams));
    }

    /**
     * Handles GET /api/categories - List active categories.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetCategories(HttpExchange exchange) throws IOException {
        List<Map<String, Object>> categories = publicProductService.getActiveCategories();
        sendResponse(exchange, 200, ApiResponse.success("Categories retrieved successfully", categories));
    }

    /**
     * Parses query parameters from a query string.
     *
     * @param query the query string
     * @return map of parameter names to values
     */
    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new java.util.HashMap<>();
        if (query != null && !query.isEmpty()) {
            for (String param : query.split("&")) {
                String[] parts = param.split("=", 2);
                if (parts.length == 2) {
                    params.put(parts[0], parts[1]);
                }
            }
        }
        return params;
    }

    /**
     * Parses an integer from a string, returning default if null or invalid.
     */
    private int parseIntOrDefault(String value, int defaultValue) {
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    /**
     * Parses a Long from a string, returning null if null or invalid.
     */
    private Long parseLongOrNull(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            return null;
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
