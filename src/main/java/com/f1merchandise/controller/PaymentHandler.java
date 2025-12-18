package com.f1merchandise.controller;

import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.PaymentResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.User;
import com.f1merchandise.service.PaymentService;
import com.f1merchandise.util.CorsUtil;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTTP handler for payment management endpoints.
 * Handles payment listing, detail viewing, verification, and rejection.
 */
public class PaymentHandler implements HttpHandler {

    private static final Pattern PAYMENT_ID_PATTERN = Pattern.compile("/api/admin/payments/(\\d+)");
    private static final Pattern PAYMENT_VERIFY_PATTERN = Pattern.compile("/api/admin/payments/(\\d+)/verify");
    private static final Pattern PAYMENT_REJECT_PATTERN = Pattern.compile("/api/admin/payments/(\\d+)/reject");
    private static final String PAYMENTS_BASE_PATH = "/api/admin/payments";

    private final PaymentService paymentService;

    /**
     * Constructs a new PaymentHandler with the given service.
     *
     * @param paymentService the payment service for business logic
     */
    public PaymentHandler(PaymentService paymentService) {
        this.paymentService = paymentService;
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
            Matcher verifyMatcher = PAYMENT_VERIFY_PATTERN.matcher(path);
            Matcher rejectMatcher = PAYMENT_REJECT_PATTERN.matcher(path);
            Matcher idMatcher = PAYMENT_ID_PATTERN.matcher(path);

            if (verifyMatcher.matches()) {
                Long paymentId = Long.parseLong(verifyMatcher.group(1));
                handleVerifyRequest(exchange, method, paymentId);
            } else if (rejectMatcher.matches()) {
                Long paymentId = Long.parseLong(rejectMatcher.group(1));
                handleRejectRequest(exchange, method, paymentId);
            } else if (idMatcher.matches()) {
                Long paymentId = Long.parseLong(idMatcher.group(1));
                handlePaymentByIdRequest(exchange, method, paymentId);
            } else if (path.equals(PAYMENTS_BASE_PATH)) {
                handlePaymentsRequest(exchange, method);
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
     * Handles requests to /api/admin/payments (collection).
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @throws IOException if an I/O error occurs
     */
    private void handlePaymentsRequest(HttpExchange exchange, String method) throws IOException {
        if ("GET".equals(method)) {
            handleGetAllPayments(exchange);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles requests to /api/admin/payments/{id} (individual resource).
     *
     * @param exchange  the HTTP exchange
     * @param method    the HTTP method
     * @param paymentId the payment ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handlePaymentByIdRequest(HttpExchange exchange, String method, Long paymentId) throws IOException {
        if ("GET".equals(method)) {
            handleGetPaymentById(exchange, paymentId);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles PATCH /api/admin/payments/{id}/verify.
     *
     * @param exchange  the HTTP exchange
     * @param method    the HTTP method
     * @param paymentId the payment ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleVerifyRequest(HttpExchange exchange, String method, Long paymentId) throws IOException {
        if ("PATCH".equals(method)) {
            handleVerifyPayment(exchange, paymentId);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles PATCH /api/admin/payments/{id}/reject.
     *
     * @param exchange  the HTTP exchange
     * @param method    the HTTP method
     * @param paymentId the payment ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleRejectRequest(HttpExchange exchange, String method, Long paymentId) throws IOException {
        if ("PATCH".equals(method)) {
            handleRejectPayment(exchange, paymentId);
        } else {
            sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles GET /api/admin/payments - list all payments with filters and pagination.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetAllPayments(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);

        // Parse query parameters
        int page = parseIntParam(queryParams.get("page"), 0);
        int size = parseIntParam(queryParams.get("size"), 10);
        String status = queryParams.get("status");
        String method = queryParams.get("method");
        String search = queryParams.get("search");

        // Get paginated payments
        PaginatedResponse<PaymentResponse> response = paymentService.findAll(page, size, status, method, search);

        sendResponse(exchange, 200, ApiResponse.success("Payments retrieved successfully", response));
    }

    /**
     * Handles GET /api/admin/payments/{id} - get payment details.
     *
     * @param exchange  the HTTP exchange
     * @param paymentId the payment ID
     * @throws IOException if an I/O error occurs
     */
    private void handleGetPaymentById(HttpExchange exchange, Long paymentId) throws IOException {
        PaymentResponse paymentResponse = paymentService.findById(paymentId);
        sendResponse(exchange, 200, ApiResponse.success("Payment retrieved successfully", paymentResponse));
    }

    /**
     * Handles PATCH /api/admin/payments/{id}/verify - verify a pending payment.
     *
     * @param exchange  the HTTP exchange
     * @param paymentId the payment ID
     * @throws IOException if an I/O error occurs
     */
    private void handleVerifyPayment(HttpExchange exchange, Long paymentId) throws IOException {
        // Get current authenticated user from exchange attributes
        User currentUser = (User) exchange.getAttribute("user");
        if (currentUser == null) {
            sendResponse(exchange, 401, ApiResponse.error("Authentication required"));
            return;
        }

        PaymentResponse paymentResponse = paymentService.verify(paymentId, currentUser.getId());
        sendResponse(exchange, 200, ApiResponse.success("Payment verified successfully", paymentResponse));
    }

    /**
     * Handles PATCH /api/admin/payments/{id}/reject - reject a pending payment.
     *
     * @param exchange  the HTTP exchange
     * @param paymentId the payment ID
     * @throws IOException if an I/O error occurs
     */
    private void handleRejectPayment(HttpExchange exchange, Long paymentId) throws IOException {
        // Get current authenticated user from exchange attributes
        User currentUser = (User) exchange.getAttribute("user");
        if (currentUser == null) {
            sendResponse(exchange, 401, ApiResponse.error("Authentication required"));
            return;
        }

        PaymentResponse paymentResponse = paymentService.reject(paymentId, currentUser.getId());
        sendResponse(exchange, 200, ApiResponse.success("Payment rejected successfully", paymentResponse));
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
