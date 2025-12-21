package com.f1merchandise.controller;

import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.OrderReportResponse;
import com.f1merchandise.dto.response.ProductReportResponse;
import com.f1merchandise.dto.response.SalesReportResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.service.ReportService;
import com.f1merchandise.util.CorsUtil;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP handler for admin report endpoints.
 * Provides sales, product, and order reports with date filtering.
 */
public class ReportHandler implements HttpHandler {

    private static final String DEFAULT_GROUP_BY = "day";

    private final ReportService reportService;

    /**
     * Constructs a new ReportHandler with the given service.
     *
     * @param reportService the report service
     */
    public ReportHandler(ReportService reportService) {
        this.reportService = reportService;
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
            if (path.equals("/api/admin/reports/sales")) {
                handleGetSalesReport(exchange);
            } else if (path.equals("/api/admin/reports/products")) {
                handleGetProductReport(exchange);
            } else if (path.equals("/api/admin/reports/orders")) {
                handleGetOrderReport(exchange);
            } else {
                sendResponse(exchange, 404, ApiResponse.error("Endpoint not found"));
            }
        } catch (ValidationException exception) {
            sendResponse(exchange, 400, ApiResponse.error(exception.getMessage()));
        } catch (DatabaseException exception) {
            exception.printStackTrace();
            sendResponse(exchange, 500, ApiResponse.error("Database error: " + exception.getMessage()));
        } catch (Exception exception) {
            exception.printStackTrace();
            sendResponse(exchange, 500, ApiResponse.error("Internal server error"));
        }
    }

    /**
     * Handles GET /api/admin/reports/sales - returns sales report data.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetSalesReport(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);
        
        LocalDate startDate = parseDateParam(queryParams.get("startDate"), "startDate");
        LocalDate endDate = parseDateParam(queryParams.get("endDate"), "endDate");
        String groupBy = queryParams.getOrDefault("groupBy", DEFAULT_GROUP_BY);

        validateDateRange(startDate, endDate);

        List<SalesReportResponse> salesReport = reportService.getSalesReport(startDate, endDate, groupBy);
        
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("startDate", startDate.toString());
        responseData.put("endDate", endDate.toString());
        responseData.put("groupBy", groupBy);
        responseData.put("data", salesReport);

        sendResponse(exchange, 200, ApiResponse.success("Sales report retrieved successfully", responseData));
    }

    /**
     * Handles GET /api/admin/reports/products - returns product performance report.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetProductReport(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);
        
        LocalDate startDate = parseDateParam(queryParams.get("startDate"), "startDate");
        LocalDate endDate = parseDateParam(queryParams.get("endDate"), "endDate");

        validateDateRange(startDate, endDate);

        List<ProductReportResponse> productReport = reportService.getProductReport(startDate, endDate);
        
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("startDate", startDate.toString());
        responseData.put("endDate", endDate.toString());
        responseData.put("data", productReport);

        sendResponse(exchange, 200, ApiResponse.success("Product report retrieved successfully", responseData));
    }

    /**
     * Handles GET /api/admin/reports/orders - returns order summary report.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetOrderReport(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);
        
        LocalDate startDate = parseDateParam(queryParams.get("startDate"), "startDate");
        LocalDate endDate = parseDateParam(queryParams.get("endDate"), "endDate");

        validateDateRange(startDate, endDate);

        OrderReportResponse orderReport = reportService.getOrderReport(startDate, endDate);
        
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("startDate", startDate.toString());
        responseData.put("endDate", endDate.toString());
        responseData.put("data", orderReport);

        sendResponse(exchange, 200, ApiResponse.success("Order report retrieved successfully", responseData));
    }

    /**
     * Parses a date parameter from the query string.
     *
     * @param value     the date string value
     * @param paramName the parameter name for error messages
     * @return the parsed LocalDate
     * @throws ValidationException if the date is missing or invalid
     */
    private LocalDate parseDateParam(String value, String paramName) {
        if (value == null || value.isEmpty()) {
            throw new ValidationException(paramName + " is required (format: YYYY-MM-DD)");
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new ValidationException(paramName + " must be in format YYYY-MM-DD");
        }
    }

    /**
     * Validates that the date range is valid.
     *
     * @param startDate the start date
     * @param endDate   the end date
     * @throws ValidationException if the date range is invalid
     */
    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("startDate cannot be after endDate");
        }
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
