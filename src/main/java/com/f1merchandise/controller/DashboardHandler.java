package com.f1merchandise.controller;

import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.DashboardStatsResponse;
import com.f1merchandise.dto.response.RecentOrderResponse;
import com.f1merchandise.dto.response.TopProductResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.service.DashboardService;
import com.f1merchandise.util.CorsUtil;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP handler for admin dashboard endpoints.
 * Provides aggregated statistics and data for the admin dashboard.
 */
public class DashboardHandler implements HttpHandler {

    private static final int DEFAULT_RECENT_ORDERS_LIMIT = 10;
    private static final int DEFAULT_TOP_PRODUCTS_LIMIT = 5;

    private final DashboardService dashboardService;

    /**
     * Constructs a new DashboardHandler with the given service.
     *
     * @param dashboardService the dashboard service
     */
    public DashboardHandler(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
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

        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if (!"GET".equals(method)) {
                sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
                return;
            }

            // Route based on path
            if (path.equals("/api/admin/dashboard")) {
                handleGetDashboard(exchange);
            } else if (path.equals("/api/admin/dashboard/stats")) {
                handleGetStats(exchange);
            } else if (path.equals("/api/admin/dashboard/recent-orders")) {
                handleGetRecentOrders(exchange);
            } else if (path.equals("/api/admin/dashboard/top-products")) {
                handleGetTopProducts(exchange);
            } else {
                sendResponse(exchange, 404, ApiResponse.error("Endpoint not found"));
            }
        } catch (DatabaseException exception) {
            exception.printStackTrace();
            sendResponse(exchange, 500, ApiResponse.error("Database error: " + exception.getMessage()));
        } catch (Exception exception) {
            exception.printStackTrace();
            sendResponse(exchange, 500, ApiResponse.error("Internal server error"));
        }
    }

    /**
     * Handles GET /api/admin/dashboard - returns all dashboard data.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetDashboard(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);
        int recentOrdersLimit = parseIntParam(queryParams.get("recentOrdersLimit"), DEFAULT_RECENT_ORDERS_LIMIT);
        int topProductsLimit = parseIntParam(queryParams.get("topProductsLimit"), DEFAULT_TOP_PRODUCTS_LIMIT);

        DashboardStatsResponse stats = dashboardService.getStats();
        List<RecentOrderResponse> recentOrders = dashboardService.getRecentOrders(recentOrdersLimit);
        List<TopProductResponse> topProducts = dashboardService.getTopProducts(topProductsLimit);

        // Create combined response
        Map<String, Object> dashboardData = new HashMap<>();
        dashboardData.put("stats", stats);
        dashboardData.put("recentOrders", recentOrders);
        dashboardData.put("topProducts", topProducts);

        sendResponse(exchange, 200, ApiResponse.success("Dashboard data retrieved successfully", dashboardData));
    }

    /**
     * Handles GET /api/admin/dashboard/stats - returns statistics only.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetStats(HttpExchange exchange) throws IOException {
        DashboardStatsResponse stats = dashboardService.getStats();
        sendResponse(exchange, 200, ApiResponse.success("Dashboard statistics retrieved successfully", stats));
    }

    /**
     * Handles GET /api/admin/dashboard/recent-orders - returns recent orders.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetRecentOrders(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);
        int limit = parseIntParam(queryParams.get("limit"), DEFAULT_RECENT_ORDERS_LIMIT);

        List<RecentOrderResponse> recentOrders = dashboardService.getRecentOrders(limit);
        sendResponse(exchange, 200, ApiResponse.success("Recent orders retrieved successfully", recentOrders));
    }

    /**
     * Handles GET /api/admin/dashboard/top-products - returns top selling products.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetTopProducts(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);
        int limit = parseIntParam(queryParams.get("limit"), DEFAULT_TOP_PRODUCTS_LIMIT);

        List<TopProductResponse> topProducts = dashboardService.getTopProducts(limit);
        sendResponse(exchange, 200, ApiResponse.success("Top products retrieved successfully", topProducts));
    }

    /**
     * Parses query parameters from the request URI.
     *
     * @param exchange the HTTP exchange
     * @return a map of query parameter name-value pairs
     */
    private Map<String, String> parseQueryParams(HttpExchange exchange) {
        Map<String, String> params = new HashMap<>();
        String query = exchange.getRequestURI().getQuery();
        if (query != null && !query.isEmpty()) {
            for (String param : query.split("&")) {
                String[] keyValue = param.split("=", 2);
                if (keyValue.length == 2) {
                    params.put(keyValue[0], keyValue[1]);
                }
            }
        }
        return params;
    }

    /**
     * Parses an integer parameter with a default value.
     *
     * @param value        the string value to parse
     * @param defaultValue the default value if parsing fails
     * @return the parsed integer or default value
     */
    private int parseIntParam(String value, int defaultValue) {
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(value);
            return parsed > 0 ? parsed : defaultValue;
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
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }
}
