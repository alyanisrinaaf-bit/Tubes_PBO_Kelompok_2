package com.f1merchandise.controller;

import com.f1merchandise.dto.request.CheckoutRequest;
import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.OrderResponse;
import com.f1merchandise.dto.response.PaymentResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.UnauthorizedException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.User;
import com.f1merchandise.security.CustomerAuthFilter;
import com.f1merchandise.service.CustomerOrderService;
import com.f1merchandise.util.CorsUtil;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTTP handler for customer order endpoints.
 * Handles checkout, order listing, and order details.
 */
public class CustomerOrderHandler implements HttpHandler {

    private static final Pattern ORDER_ID_PATTERN = Pattern.compile("/api/customer/orders/(\\d+)");
    private static final Pattern PAYMENT_PATTERN = Pattern.compile("/api/customer/orders/(\\d+)/payment");

    private final CustomerOrderService customerOrderService;

    /**
     * Constructs a new CustomerOrderHandler with the given service.
     *
     * @param customerOrderService the customer order service
     */
    public CustomerOrderHandler(CustomerOrderService customerOrderService) {
        this.customerOrderService = customerOrderService;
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

        // Get authenticated user from filter
        User currentUser = (User) exchange.getAttribute(CustomerAuthFilter.CURRENT_USER_ATTRIBUTE);
        if (currentUser == null) {
            sendResponse(exchange, 401, ApiResponse.error("Authentication required"));
            return;
        }

        try {
            // Route requests based on path and method
            if (path.equals("/api/customer/orders") && method.equals("GET")) {
                handleGetOrders(exchange, currentUser);
            } else if (path.equals("/api/customer/checkout") && method.equals("POST")) {
                handleCheckout(exchange, currentUser);
            } else if (path.matches("/api/customer/orders/\\d+/payment") && method.equals("GET")) {
                handleGetPaymentDetails(exchange, currentUser, path);
            } else if (path.matches("/api/customer/orders/\\d+") && method.equals("GET")) {
                handleGetOrderById(exchange, currentUser, path);
            } else {
                sendResponse(exchange, 404, ApiResponse.error("Endpoint not found"));
            }
        } catch (ValidationException exception) {
            sendResponse(exchange, 400, ApiResponse.error(exception.getMessage()));
        } catch (ResourceNotFoundException exception) {
            sendResponse(exchange, 404, ApiResponse.error(exception.getMessage()));
        } catch (UnauthorizedException exception) {
            sendResponse(exchange, 403, ApiResponse.error(exception.getMessage()));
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
     * Handles GET /api/customer/orders - List customer orders.
     *
     * @param exchange    the HTTP exchange
     * @param currentUser the authenticated user
     * @throws IOException if an I/O error occurs
     */
    private void handleGetOrders(HttpExchange exchange, User currentUser) throws IOException {
        List<OrderResponse> orders = customerOrderService.getOrders(currentUser.getId());
        sendResponse(exchange, 200, ApiResponse.success("Orders retrieved successfully", orders));
    }

    /**
     * Handles POST /api/customer/checkout - Create order from cart.
     *
     * @param exchange    the HTTP exchange
     * @param currentUser the authenticated user
     * @throws IOException if an I/O error occurs
     */
    private void handleCheckout(HttpExchange exchange, User currentUser) throws IOException {
        // Parse request body
        CheckoutRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, CheckoutRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        OrderResponse orderResponse = customerOrderService.checkout(currentUser.getId(), request);
        sendResponse(exchange, 201, ApiResponse.success("Order created successfully", orderResponse));
    }

    /**
     * Handles GET /api/customer/orders/{id} - Get order details.
     *
     * @param exchange    the HTTP exchange
     * @param currentUser the authenticated user
     * @param path        the request path
     * @throws IOException if an I/O error occurs
     */
    private void handleGetOrderById(HttpExchange exchange, User currentUser, String path) throws IOException {
        Long orderId = extractOrderId(path);
        OrderResponse orderResponse = customerOrderService.getOrderById(currentUser.getId(), orderId);
        sendResponse(exchange, 200, ApiResponse.success("Order retrieved successfully", orderResponse));
    }

    /**
     * Handles GET /api/customer/orders/{id}/payment - Get payment details.
     *
     * @param exchange    the HTTP exchange
     * @param currentUser the authenticated user
     * @param path        the request path
     * @throws IOException if an I/O error occurs
     */
    private void handleGetPaymentDetails(HttpExchange exchange, User currentUser, String path) throws IOException {
        // Extract order ID from payment pattern
        Matcher matcher = PAYMENT_PATTERN.matcher(path);
        if (!matcher.matches()) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid path"));
            return;
        }

        Long orderId = Long.parseLong(matcher.group(1));
        PaymentResponse paymentResponse = customerOrderService.getPaymentDetails(currentUser.getId(), orderId);
        sendResponse(exchange, 200, ApiResponse.success("Payment details retrieved successfully", paymentResponse));
    }

    /**
     * Extracts the order ID from the request path.
     *
     * @param path the request path
     * @return the extracted order ID
     */
    private Long extractOrderId(String path) {
        Matcher matcher = ORDER_ID_PATTERN.matcher(path);
        if (matcher.matches()) {
            return Long.parseLong(matcher.group(1));
        }
        throw new ValidationException("Invalid order ID");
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
