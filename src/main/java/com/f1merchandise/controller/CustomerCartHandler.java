package com.f1merchandise.controller;

import com.f1merchandise.dto.request.AddToCartRequest;
import com.f1merchandise.dto.request.UpdateCartItemRequest;
import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.CartItemResponse;
import com.f1merchandise.dto.response.CartResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.User;
import com.f1merchandise.security.CustomerAuthFilter;
import com.f1merchandise.service.CartService;
import com.f1merchandise.util.CorsUtil;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTTP handler for customer cart endpoints.
 * Handles cart viewing, adding items, updating items, and removing items.
 */
public class CustomerCartHandler implements HttpHandler {

    private static final Pattern CART_ITEMS_ID_PATTERN = Pattern.compile("/api/customer/cart/items/(\\d+)");

    private final CartService cartService;

    /**
     * Constructs a new CustomerCartHandler with the given service.
     *
     * @param cartService the cart service
     */
    public CustomerCartHandler(CartService cartService) {
        this.cartService = cartService;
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
            if (path.equals("/api/customer/cart") && method.equals("GET")) {
                handleGetCart(exchange, currentUser);
            } else if (path.equals("/api/customer/cart") && method.equals("DELETE")) {
                handleClearCart(exchange, currentUser);
            } else if (path.equals("/api/customer/cart/items") && method.equals("POST")) {
                handleAddItem(exchange, currentUser);
            } else if (path.matches("/api/customer/cart/items/\\d+") && method.equals("PUT")) {
                handleUpdateItem(exchange, currentUser, path);
            } else if (path.matches("/api/customer/cart/items/\\d+") && method.equals("DELETE")) {
                handleRemoveItem(exchange, currentUser, path);
            } else {
                sendResponse(exchange, 404, ApiResponse.error("Endpoint not found"));
            }
        } catch (ValidationException exception) {
            sendResponse(exchange, 400, ApiResponse.error(exception.getMessage()));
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
     * Handles GET /api/customer/cart - Get current cart.
     *
     * @param exchange    the HTTP exchange
     * @param currentUser the authenticated user
     * @throws IOException if an I/O error occurs
     */
    private void handleGetCart(HttpExchange exchange, User currentUser) throws IOException {
        CartResponse cartResponse = cartService.getCart(currentUser.getId());
        sendResponse(exchange, 200, ApiResponse.success("Cart retrieved successfully", cartResponse));
    }

    /**
     * Handles POST /api/customer/cart/items - Add item to cart.
     *
     * @param exchange    the HTTP exchange
     * @param currentUser the authenticated user
     * @throws IOException if an I/O error occurs
     */
    private void handleAddItem(HttpExchange exchange, User currentUser) throws IOException {
        // Parse request body
        AddToCartRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, AddToCartRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        CartItemResponse cartItemResponse = cartService.addItem(currentUser.getId(), request);
        sendResponse(exchange, 201, ApiResponse.success("Item added to cart", cartItemResponse));
    }

    /**
     * Handles PUT /api/customer/cart/items/{id} - Update cart item quantity.
     *
     * @param exchange    the HTTP exchange
     * @param currentUser the authenticated user
     * @param path        the request path
     * @throws IOException if an I/O error occurs
     */
    private void handleUpdateItem(HttpExchange exchange, User currentUser, String path) throws IOException {
        Long cartItemId = extractIdFromPath(path);

        // Parse request body
        UpdateCartItemRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, UpdateCartItemRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        CartItemResponse cartItemResponse = cartService.updateItem(currentUser.getId(), cartItemId, request);
        sendResponse(exchange, 200, ApiResponse.success("Cart item updated", cartItemResponse));
    }

    /**
     * Handles DELETE /api/customer/cart/items/{id} - Remove item from cart.
     *
     * @param exchange    the HTTP exchange
     * @param currentUser the authenticated user
     * @param path        the request path
     * @throws IOException if an I/O error occurs
     */
    private void handleRemoveItem(HttpExchange exchange, User currentUser, String path) throws IOException {
        Long cartItemId = extractIdFromPath(path);
        cartService.removeItem(currentUser.getId(), cartItemId);
        sendResponse(exchange, 200, ApiResponse.success("Item removed from cart"));
    }

    /**
     * Handles DELETE /api/customer/cart - Clear entire cart.
     *
     * @param exchange    the HTTP exchange
     * @param currentUser the authenticated user
     * @throws IOException if an I/O error occurs
     */
    private void handleClearCart(HttpExchange exchange, User currentUser) throws IOException {
        cartService.clearCart(currentUser.getId());
        sendResponse(exchange, 200, ApiResponse.success("Cart cleared successfully"));
    }

    /**
     * Extracts the ID from the request path.
     *
     * @param path the request path
     * @return the extracted ID
     */
    private Long extractIdFromPath(String path) {
        Matcher matcher = CART_ITEMS_ID_PATTERN.matcher(path);
        if (matcher.matches()) {
            return Long.parseLong(matcher.group(1));
        }
        throw new ValidationException("Invalid path");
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
