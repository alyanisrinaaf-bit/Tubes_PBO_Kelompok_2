package com.f1merchandise.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

/**
 * HTTP handler for serving static frontend files.
 * Serves HTML, CSS, JavaScript, and image files from the frontend folder.
 */
public class StaticFileHandler implements HttpHandler {

    /**
     * Base path to the frontend folder relative to project root.
     */
    private static final String FRONTEND_BASE_PATH = "frontend";

    /**
     * {@inheritDoc}
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String requestMethod = exchange.getRequestMethod();

        // Only allow GET requests for static files
        if (!"GET".equalsIgnoreCase(requestMethod)) {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain");
            return;
        }

        String requestPath = exchange.getRequestURI().getPath();

        // Map root path to index.html
        if ("/".equals(requestPath)) {
            requestPath = "/index.html";
        }

        // Build the file path
        String filePath = FRONTEND_BASE_PATH + requestPath;
        File requestedFile = new File(filePath);

        // Security check: prevent directory traversal attacks
        if (!requestedFile.getCanonicalPath().startsWith(new File(FRONTEND_BASE_PATH).getCanonicalPath())) {
            sendResponse(exchange, 403, "Forbidden", "text/plain");
            return;
        }

        // Check if file exists and is a file (not directory)
        if (requestedFile.exists() && requestedFile.isFile()) {
            String mimeType = getMimeType(requestPath);
            byte[] fileBytes = Files.readAllBytes(requestedFile.toPath());

            exchange.getResponseHeaders().set("Content-Type", mimeType);
            exchange.sendResponseHeaders(200, fileBytes.length);

            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(fileBytes);
            }
        } else {
            // File not found
            String notFoundMessage = "404 Not Found: " + requestPath;
            sendResponse(exchange, 404, notFoundMessage, "text/plain");
        }
    }

    /**
     * Determines the MIME type based on file extension.
     *
     * @param filePath the file path or name
     * @return the MIME type string
     */
    private String getMimeType(String filePath) {
        String lowerPath = filePath.toLowerCase();

        // HTML
        if (lowerPath.endsWith(".html") || lowerPath.endsWith(".htm")) {
            return "text/html; charset=UTF-8";
        }

        // CSS
        if (lowerPath.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }

        // JavaScript
        if (lowerPath.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }

        // Images
        if (lowerPath.endsWith(".jpg") || lowerPath.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lowerPath.endsWith(".png")) {
            return "image/png";
        }
        if (lowerPath.endsWith(".gif")) {
            return "image/gif";
        }
        if (lowerPath.endsWith(".webp")) {
            return "image/webp";
        }
        if (lowerPath.endsWith(".avif")) {
            return "image/avif";
        }
        if (lowerPath.endsWith(".svg")) {
            return "image/svg+xml";
        }
        if (lowerPath.endsWith(".ico")) {
            return "image/x-icon";
        }

        // Fonts
        if (lowerPath.endsWith(".woff")) {
            return "font/woff";
        }
        if (lowerPath.endsWith(".woff2")) {
            return "font/woff2";
        }
        if (lowerPath.endsWith(".ttf")) {
            return "font/ttf";
        }

        // JSON
        if (lowerPath.endsWith(".json")) {
            return "application/json";
        }

        // Default to binary
        return "application/octet-stream";
    }

    /**
     * Sends a simple text response.
     *
     * @param exchange   the HTTP exchange
     * @param statusCode the HTTP status code
     * @param message    the response message
     * @param contentType the content type
     * @throws IOException if an I/O error occurs
     */
    private void sendResponse(HttpExchange exchange, int statusCode, String message, String contentType) 
            throws IOException {
        byte[] responseBytes = message.getBytes("UTF-8");
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(statusCode, responseBytes.length);

        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }
}
