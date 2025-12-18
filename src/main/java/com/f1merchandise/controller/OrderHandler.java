package com.f1merchandise.controller;

import com.f1merchandise.dto.request.UpdateOrderStatusRequest;
import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.OrderResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.User;
import com.f1merchandise.service.OrderService;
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
 * HTTP handler for order management endpoints.
 * Handles order listing, detail viewing, approval, rejection, and status updates.
 */
public class OrderHandler implements HttpHandler {

    private static final Pattern ORDER_ID_PATTERN = Pattern.compile("/api/admin/orders/(\\d+)");
    private static final Pattern ORDER_APPROVE_PATTERN = Pattern.compile("/api/admin/orders/(\\d+)/approve");
    private static final Pattern ORDER_REJECT_PATTERN = Pattern.compile("/api/admin/orders/(\\d+)/reject");
    private static final Pattern ORDER_STATUS_PATTERN = Pattern.compile("/api/admin/orders/(\\d+)/status");
    private static final String ORDERS_BASE_PATH = "/api/admin/orders";

    private final OrderService orderService;

    /**
     * Constructs a new OrderHandler with the given service.
     *
     * @param orderService the order service for business logic
     */
    public OrderHandler(OrderService orderService) {
        this.orderService = orderService;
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
            Matcher approveMatcher = ORDER_APPROVE_PATTERN.matcher(path);
            Matcher rejectMatcher = ORDER_REJECT_PATTERN.matcher(path);
            Matcher statusMatcher = ORDER_STATUS_PATTERN.matcher(path);
            Matcher idMatcher = ORDER_ID_PATTERN.matcher(path);

            if (approveMatcher.matches()) {
                Long orderId = Long.parseLong(approveMatcher.group(1));
                handleApproveRequest(exchange, method, orderId);
            } else if (rejectMatcher.matches()) {
                Long orderId = Long.parseLong(rejectMatcher.group(1));
                handleRejectRequest(exchange, method, orderId);
            } else if (statusMatcher.matches()) {
                Long orderId = Long.parseLong(statusMatcher.group(1));
                handleStatusUpdateRequest(exchange, method, orderId);
            } else if (idMatcher.matches()) {
                Long orderId = Long.parseLong(idMatcher.group(1));
                handleOrderByIdRequest(exchange, method, orderId);
            } else if (path.equals(ORDERS_BASE_PATH)) {
                handleOrdersRequest(exchange, method);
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
     * Handles requests to /api/admin/orders (collection).
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @throws IOException if an I/O error occurs
     */
    private void handleOrdersRequest(HttpExchange exchange, String method) throws IOException {
        if ("GET".equals(method)) {
            handleGetAllOrders(exchange);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles requests to /api/admin/orders/{id} (individual resource).
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @param orderId  the order ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleOrderByIdRequest(HttpExchange exchange, String method, Long orderId) throws IOException {
        if ("GET".equals(method)) {
            handleGetOrderById(exchange, orderId);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles PATCH /api/admin/orders/{id}/approve.
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @param orderId  the order ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleApproveRequest(HttpExchange exchange, String method, Long orderId) throws IOException {
        if ("PATCH".equals(method)) {
            handleApproveOrder(exchange, orderId);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles PATCH /api/admin/orders/{id}/reject.
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @param orderId  the order ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleRejectRequest(HttpExchange exchange, String method, Long orderId) throws IOException {
        if ("PATCH".equals(method)) {
            handleRejectOrder(exchange, orderId);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles PATCH /api/admin/orders/{id}/status.
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @param orderId  the order ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleStatusUpdateRequest(HttpExchange exchange, String method, Long orderId) throws IOException {
        if ("PATCH".equals(method)) {
            handleUpdateOrderStatus(exchange, orderId);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles GET /api/admin/orders - list all orders with filters and pagination.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetAllOrders(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);

        // Parse query parameters
        int page = parseIntParam(queryParams.get("page"), 0);
        int size = parseIntParam(queryParams.get("size"), 10);
        String status = queryParams.get("status");
        Long userId = parseLongParam(queryParams.get("userId"));
        String search = queryParams.get("search");

        // Get paginated orders
        PaginatedResponse<OrderResponse> response = orderService.findAll(page, size, status, userId, search);

        sendResponse(exchange, 200, ApiResponse.success("Orders retrieved successfully", response));
    }

    /**
     * Handles GET /api/admin/orders/{id} - get order details with items.
     *
     * @param exchange the HTTP exchange
     * @param orderId  the order ID
     * @throws IOException if an I/O error occurs
     */
    private void handleGetOrderById(HttpExchange exchange, Long orderId) throws IOException {
        OrderResponse orderResponse = orderService.findById(orderId);
        sendResponse(exchange, 200, ApiResponse.success("Order retrieved successfully", orderResponse));
    }

    /**
     * Handles PATCH /api/admin/orders/{id}/approve - approve a pending order.
     *
     * @param exchange the HTTP exchange
     * @param orderId  the order ID
     * @throws IOException if an I/O error occurs
     */
    private void handleApproveOrder(HttpExchange exchange, Long orderId) throws IOException {
        // Get current authenticated user from exchange attributes
        User currentUser = (User) exchange.getAttribute("user");
        if (currentUser == null) {
            sendResponse(exchange, 401, ApiResponse.error("Authentication required"));
            return;
        }

        OrderResponse orderResponse = orderService.approve(orderId, currentUser.getId());
        sendResponse(exchange, 200, ApiResponse.success("Order approved successfully", orderResponse));
    }

    /**
     * Handles PATCH /api/admin/orders/{id}/reject - reject/cancel an order.
     *
     * @param exchange the HTTP exchange
     * @param orderId  the order ID
     * @throws IOException if an I/O error occurs
     */
    private void handleRejectOrder(HttpExchange exchange, Long orderId) throws IOException {
        OrderResponse orderResponse = orderService.reject(orderId);
        sendResponse(exchange, 200, ApiResponse.success("Order rejected successfully", orderResponse));
    }

    /**
     * Handles PATCH /api/admin/orders/{id}/status - update order status.
     *
     * @param exchange the HTTP exchange
     * @param orderId  the order ID
     * @throws IOException if an I/O error occurs
     */
    private void handleUpdateOrderStatus(HttpExchange exchange, Long orderId) throws IOException {
        UpdateOrderStatusRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, UpdateOrderStatusRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        OrderResponse orderResponse = orderService.updateStatus(orderId, request);
        sendResponse(exchange, 200, ApiResponse.success("Order status updated successfully", orderResponse));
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
     * Parses a Long parameter, returning null if parsing fails.
     *
     * @param value the string value to parse
     * @return the parsed Long or null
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
