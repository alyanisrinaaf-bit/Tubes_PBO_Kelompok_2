package com.f1merchandise.util;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

/**
 * Utility class for handling CORS (Cross-Origin Resource Sharing) headers.
 * Required for allowing frontend JavaScript to make API calls during development.
 */
public final class CorsUtil {

    /**
     * Private constructor to prevent instantiation.
     */
    private CorsUtil() {
        // Utility class
    }

    /**
     * Adds CORS headers to the HTTP response.
     * This allows cross-origin requests from any origin.
     *
     * @param exchange the HTTP exchange to add headers to
     */
    public static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", 
                "GET, POST, PUT, PATCH, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", 
                "Content-Type, Authorization");
        exchange.getResponseHeaders().add("Access-Control-Max-Age", "86400");
    }

    /**
     * Handles CORS preflight OPTIONS requests.
     * Returns true if the request was a preflight request and was handled.
     *
     * @param exchange the HTTP exchange
     * @return true if this was an OPTIONS preflight request and was handled, false otherwise
     * @throws IOException if an I/O error occurs
     */
    public static boolean handlePreflight(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            // Preflight request - send 204 No Content with CORS headers
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }
}
