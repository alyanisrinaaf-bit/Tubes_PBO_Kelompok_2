package com.f1merchandise.controller;

import com.f1merchandise.dto.request.CreateProductRequest;
import com.f1merchandise.dto.request.UpdateProductRequest;
import com.f1merchandise.dto.request.UpdateStockRequest;
import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.dto.response.ProductResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.service.ProductService;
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
 * HTTP handler for product management endpoints.
 * Handles CRUD operations for F1 merchandise products.
 */
public class ProductHandler implements HttpHandler {

    private static final Pattern PRODUCT_ID_PATTERN = Pattern.compile("/api/admin/products/(\\d+)");
    private static final Pattern PRODUCT_STOCK_PATTERN = Pattern.compile("/api/admin/products/(\\d+)/stock");
    private static final String PRODUCTS_BASE_PATH = "/api/admin/products";

    private final ProductService productService;

    /**
     * Constructs a new ProductHandler with the given service.
     *
     * @param productService the product service for business logic
     */
    public ProductHandler(ProductService productService) {
        this.productService = productService;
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
            Matcher stockMatcher = PRODUCT_STOCK_PATTERN.matcher(path);
            Matcher idMatcher = PRODUCT_ID_PATTERN.matcher(path);

            if (stockMatcher.matches()) {
                Long productId = Long.parseLong(stockMatcher.group(1));
                handleStockRequest(exchange, method, productId);
            } else if (idMatcher.matches()) {
                Long productId = Long.parseLong(idMatcher.group(1));
                handleProductByIdRequest(exchange, method, productId);
            } else if (path.equals(PRODUCTS_BASE_PATH)) {
                handleProductsRequest(exchange, method);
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
     * Handles requests to /api/admin/products (collection).
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @throws IOException if an I/O error occurs
     */
    private void handleProductsRequest(HttpExchange exchange, String method) throws IOException {
        switch (method) {
            case "GET" -> handleGetAllProducts(exchange);
            case "POST" -> handleCreateProduct(exchange);
            default -> sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles requests to /api/admin/products/{id} (individual resource).
     *
     * @param exchange  the HTTP exchange
     * @param method    the HTTP method
     * @param productId the product ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleProductByIdRequest(HttpExchange exchange, String method, Long productId) throws IOException {
        switch (method) {
            case "GET" -> handleGetProductById(exchange, productId);
            case "PUT" -> handleUpdateProduct(exchange, productId);
            case "DELETE" -> handleDeleteProduct(exchange, productId);
            default -> sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles requests to /api/admin/products/{id}/stock.
     *
     * @param exchange  the HTTP exchange
     * @param method    the HTTP method
     * @param productId the product ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleStockRequest(HttpExchange exchange, String method, Long productId) throws IOException {
        if ("PATCH".equals(method)) {
            handleUpdateStock(exchange, productId);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles GET /api/admin/products - list all products with filters and pagination.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetAllProducts(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);

        // Parse pagination parameters
        int page = parseIntParam(queryParams.get("page"), 0);
        int size = parseIntParam(queryParams.get("size"), 10);

        // Parse filter parameters
        Long teamId = parseLongParam(queryParams.get("teamId"));
        Long categoryId = parseLongParam(queryParams.get("categoryId"));
        Boolean isActive = parseBooleanParam(queryParams.get("active"));
        Boolean inStock = parseBooleanParam(queryParams.get("inStock"));
        String search = queryParams.get("search");

        // Get paginated products
        PaginatedResponse<ProductResponse> response = productService.findAll(
                page, size, teamId, categoryId, isActive, inStock, search);

        sendResponse(exchange, 200, ApiResponse.success("Products retrieved successfully", response));
    }

    /**
     * Handles GET /api/admin/products/{id} - get product by ID.
     *
     * @param exchange  the HTTP exchange
     * @param productId the product ID
     * @throws IOException if an I/O error occurs
     */
    private void handleGetProductById(HttpExchange exchange, Long productId) throws IOException {
        ProductResponse productResponse = productService.findById(productId);
        sendResponse(exchange, 200, ApiResponse.success("Product retrieved successfully", productResponse));
    }

    /**
     * Handles POST /api/admin/products - create new product.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleCreateProduct(HttpExchange exchange) throws IOException {
        CreateProductRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, CreateProductRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        ProductResponse createdProduct = productService.create(request);
        sendResponse(exchange, 201, ApiResponse.success("Product created successfully", createdProduct));
    }

    /**
     * Handles PUT /api/admin/products/{id} - update existing product.
     *
     * @param exchange  the HTTP exchange
     * @param productId the product ID
     * @throws IOException if an I/O error occurs
     */
    private void handleUpdateProduct(HttpExchange exchange, Long productId) throws IOException {
        UpdateProductRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, UpdateProductRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        ProductResponse updatedProduct = productService.update(productId, request);
        sendResponse(exchange, 200, ApiResponse.success("Product updated successfully", updatedProduct));
    }

    /**
     * Handles PATCH /api/admin/products/{id}/stock - update product stock.
     *
     * @param exchange  the HTTP exchange
     * @param productId the product ID
     * @throws IOException if an I/O error occurs
     */
    private void handleUpdateStock(HttpExchange exchange, Long productId) throws IOException {
        UpdateStockRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, UpdateStockRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        ProductResponse updatedProduct = productService.updateStock(productId, request);
        sendResponse(exchange, 200, ApiResponse.success("Product stock updated successfully", updatedProduct));
    }

    /**
     * Handles DELETE /api/admin/products/{id} - delete product.
     *
     * @param exchange  the HTTP exchange
     * @param productId the product ID
     * @throws IOException if an I/O error occurs
     */
    private void handleDeleteProduct(HttpExchange exchange, Long productId) throws IOException {
        productService.delete(productId);
        sendResponse(exchange, 200, ApiResponse.success("Product deleted successfully"));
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
     * Parses a Long parameter.
     *
     * @param value the string value to parse
     * @return the parsed Long or null if parsing fails
     */
    private Long parseLongParam(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * Parses a Boolean parameter.
     *
     * @param value the string value to parse
     * @return the parsed Boolean or null if value is empty
     */
    private Boolean parseBooleanParam(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Boolean.parseBoolean(value);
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
