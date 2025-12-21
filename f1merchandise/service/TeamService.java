package com.f1merchandise.service;

import com.f1merchandise.dto.request.CreateTeamRequest;
import com.f1merchandise.dto.request.UpdateTeamRequest;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.dto.response.TeamResponse;

/**
 * Service interface for team management operations.
 */
public interface TeamService {

    /**
     * Finds a team by its ID.
     *
     * @param id the team ID
     * @return the team response
     */
    TeamResponse findById(Long id);

    /**
     * Finds all teams with pagination.
     *
     * @param page the page number (0-indexed)
     * @param size the page size
     * @return a paginated response containing teams
     */
    PaginatedResponse<TeamResponse> findAll(int page, int size);

    /**
     * Creates a new team.
     *
     * @param request the create request containing team data
     * @return the created team response
     */
    TeamResponse create(CreateTeamRequest request);

    /**
     * Updates an existing team.
     *
     * @param id      the team ID to update
     * @param request the update request containing new team data
     * @return the updated team response
     */
    TeamResponse update(Long id, UpdateTeamRequest request);

    /**
     * Deletes a team by its ID.
     *
     * @param id the team ID to delete
     */
    void delete(Long id);
}
