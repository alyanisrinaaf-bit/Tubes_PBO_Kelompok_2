package com.f1merchandise.controller;

import com.f1merchandise.util.CorsUtil;
import com.f1merchandise.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handler for file upload operations
 */
public class UploadHandler implements HttpHandler {
    
    private static final String UPLOAD_DIR = "frontend/images/products/uploads";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Handle CORS
        CorsUtil.addCorsHeaders(exchange);
        if (CorsUtil.handlePreflight(exchange)) {
            return;
        }
        
        String method = exchange.getRequestMethod();
        
        if ("POST".equalsIgnoreCase(method)) {
            handleUpload(exchange);
        } else {
            sendResponse(exchange, 405, errorResponse("Method not allowed"));
        }
    }
    
    /**
     * Handle file upload
     */
    private void handleUpload(HttpExchange exchange) throws IOException {
        try {
            String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
            
            if (contentType == null || !contentType.contains("multipart/form-data")) {
                sendResponse(exchange, 400, errorResponse("Content-Type must be multipart/form-data"));
                return;
            }
            
            // Get boundary
            String boundary = null;
            for (String part : contentType.split(";")) {
                part = part.trim();
                if (part.startsWith("boundary=")) {
                    boundary = part.substring("boundary=".length());
                    break;
                }
            }
            
            if (boundary == null) {
                sendResponse(exchange, 400, errorResponse("No boundary found in Content-Type"));
                return;
            }
            
            // Read the entire request body
            InputStream is = exchange.getRequestBody();
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[4096];
            int bytesRead;
            long totalBytes = 0;
            
            while ((bytesRead = is.read(data)) != -1) {
                totalBytes += bytesRead;
                if (totalBytes > MAX_FILE_SIZE) {
                    sendResponse(exchange, 400, errorResponse("File too large. Maximum size is 5MB"));
                    return;
                }
                buffer.write(data, 0, bytesRead);
            }
            
            byte[] requestBody = buffer.toByteArray();
            
            // Parse multipart data
            String filename = null;
            byte[] fileContent = null;
            
            String bodyStr = new String(requestBody);
            String boundaryPrefix = "--" + boundary;
            
            int fileStart = bodyStr.indexOf("filename=\"");
            if (fileStart != -1) {
                int fileEnd = bodyStr.indexOf("\"", fileStart + 10);
                filename = bodyStr.substring(fileStart + 10, fileEnd);
            }
            
            if (filename == null || filename.isEmpty()) {
                sendResponse(exchange, 400, errorResponse("No file uploaded"));
                return;
            }
            
            // Validate file extension
            String lowerFilename = filename.toLowerCase();
            boolean validExtension = false;
            for (String ext : ALLOWED_EXTENSIONS) {
                if (lowerFilename.endsWith(ext)) {
                    validExtension = true;
                    break;
                }
            }
            
            if (!validExtension) {
                sendResponse(exchange, 400, errorResponse("Invalid file type. Allowed: JPG, PNG, GIF, WebP"));
                return;
            }
            
            // Find file content (after double CRLF in the part)
            int contentStart = bodyStr.indexOf("\r\n\r\n", fileStart);
            if (contentStart == -1) {
                sendResponse(exchange, 400, errorResponse("Invalid multipart format"));
                return;
            }
            contentStart += 4; // Skip the \r\n\r\n
            
            int contentEnd = bodyStr.indexOf(boundaryPrefix, contentStart) - 2; // -2 for \r\n before boundary
            if (contentEnd < contentStart) {
                sendResponse(exchange, 400, errorResponse("Invalid multipart format"));
                return;
            }
            
            fileContent = new byte[contentEnd - contentStart];
            System.arraycopy(requestBody, contentStart, fileContent, 0, contentEnd - contentStart);
            
            // Generate unique filename
            String extension = filename.substring(filename.lastIndexOf('.'));
            String uniqueFilename = UUID.randomUUID().toString().substring(0, 8) + "-" + 
                                   filename.replaceAll("[^a-zA-Z0-9.-]", "_");
            
            // Ensure upload directory exists
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // Save file
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.write(filePath, fileContent);
            
            // Return success response with file path
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File uploaded successfully");
            Map<String, String> fileData = new HashMap<>();
            fileData.put("filename", uniqueFilename);
            fileData.put("path", "products/uploads/" + uniqueFilename);
            fileData.put("url", "/images/products/uploads/" + uniqueFilename);
            response.put("data", fileData);
            
            sendResponse(exchange, 200, JsonUtil.toJson(response));
            
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, errorResponse("Upload failed: " + e.getMessage()));
        }
    }
    
    private String errorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return JsonUtil.toJson(response);
    }
    
    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = response.getBytes("UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
