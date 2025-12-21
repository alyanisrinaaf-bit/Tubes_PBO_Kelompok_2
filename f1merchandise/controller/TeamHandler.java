package com.f1merchandise.controller;

import com.f1merchandise.dto.request.CreateTeamRequest;
import com.f1merchandise.dto.request.UpdateTeamRequest;
import com.f1merchandise.dto.response.ApiResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.dto.response.TeamResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.service.TeamService;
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
 * HTTP handler for team management endpoints.
 * Handles CRUD operations for F1 teams.
 */
public class TeamHandler implements HttpHandler {

    private static final Pattern TEAM_ID_PATTERN = Pattern.compile("/api/admin/teams/(\\d+)");
    private static final String TEAMS_BASE_PATH = "/api/admin/teams";

    private final TeamService teamService;

    /**
     * Constructs a new TeamHandler with the given service.
     *
     * @param teamService the team service for business logic
     */
    public TeamHandler(TeamService teamService) {
        this.teamService = teamService;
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
            Matcher idMatcher = TEAM_ID_PATTERN.matcher(path);

            if (idMatcher.matches()) {
                Long teamId = Long.parseLong(idMatcher.group(1));
                handleTeamByIdRequest(exchange, method, teamId);
            } else if (path.equals(TEAMS_BASE_PATH)) {
                handleTeamsRequest(exchange, method);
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
     * Handles requests to /api/admin/teams (collection).
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @throws IOException if an I/O error occurs
     */
    private void handleTeamsRequest(HttpExchange exchange, String method) throws IOException {
        switch (method) {
            case "GET" -> handleGetAllTeams(exchange);
            case "POST" -> handleCreateTeam(exchange);
            default -> sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles requests to /api/admin/teams/{id} (individual resource).
     *
     * @param exchange the HTTP exchange
     * @param method   the HTTP method
     * @param teamId   the team ID from the path
     * @throws IOException if an I/O error occurs
     */
    private void handleTeamByIdRequest(HttpExchange exchange, String method, Long teamId) throws IOException {
        switch (method) {
            case "GET" -> handleGetTeamById(exchange, teamId);
            case "PUT" -> handleUpdateTeam(exchange, teamId);
            case "DELETE" -> handleDeleteTeam(exchange, teamId);
            default -> sendResponse(exchange, 405, ApiResponse.error("Method not allowed"));
        }
    }

    /**
     * Handles GET /api/admin/teams - list all teams with pagination.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleGetAllTeams(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = parseQueryParams(exchange);

        // Parse pagination parameters
        int page = parseIntParam(queryParams.get("page"), 0);
        int size = parseIntParam(queryParams.get("size"), 10);

        // Get paginated teams
        PaginatedResponse<TeamResponse> response = teamService.findAll(page, size);

        sendResponse(exchange, 200, ApiResponse.success("Teams retrieved successfully", response));
    }

    /**
     * Handles GET /api/admin/teams/{id} - get team by ID.
     *
     * @param exchange the HTTP exchange
     * @param teamId   the team ID
     * @throws IOException if an I/O error occurs
     */
    private void handleGetTeamById(HttpExchange exchange, Long teamId) throws IOException {
        TeamResponse teamResponse = teamService.findById(teamId);
        sendResponse(exchange, 200, ApiResponse.success("Team retrieved successfully", teamResponse));
    }

    /**
     * Handles POST /api/admin/teams - create new team.
     *
     * @param exchange the HTTP exchange
     * @throws IOException if an I/O error occurs
     */
    private void handleCreateTeam(HttpExchange exchange) throws IOException {
        CreateTeamRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, CreateTeamRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        TeamResponse createdTeam = teamService.create(request);
        sendResponse(exchange, 201, ApiResponse.success("Team created successfully", createdTeam));
    }

    /**
     * Handles PUT /api/admin/teams/{id} - update existing team.
     *
     * @param exchange the HTTP exchange
     * @param teamId   the team ID
     * @throws IOException if an I/O error occurs
     */
    private void handleUpdateTeam(HttpExchange exchange, Long teamId) throws IOException {
        UpdateTeamRequest request;
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            request = JsonUtil.fromJson(reader, UpdateTeamRequest.class);
        }

        if (request == null) {
            sendResponse(exchange, 400, ApiResponse.error("Invalid request body"));
            return;
        }

        TeamResponse updatedTeam = teamService.update(teamId, request);
        sendResponse(exchange, 200, ApiResponse.success("Team updated successfully", updatedTeam));
    }

    /**
     * Handles DELETE /api/admin/teams/{id} - delete team.
     *
     * @param exchange the HTTP exchange
     * @param teamId   the team ID
     * @throws IOException if an I/O error occurs
     */
    private void handleDeleteTeam(HttpExchange exchange, Long teamId) throws IOException {
        teamService.delete(teamId);
        sendResponse(exchange, 200, ApiResponse.success("Team deleted successfully"));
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
