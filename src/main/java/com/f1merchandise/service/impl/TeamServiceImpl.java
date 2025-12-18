package com.f1merchandise.service.impl;

import com.f1merchandise.dto.request.CreateTeamRequest;
import com.f1merchandise.dto.request.UpdateTeamRequest;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.dto.response.TeamResponse;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.Team;
import com.f1merchandise.repository.TeamRepository;
import com.f1merchandise.service.TeamService;
import com.f1merchandise.util.ValidationUtil;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the TeamService interface.
 * Handles business logic for team management operations.
 */
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;

    /**
     * Constructs a new TeamServiceImpl with the given repository.
     *
     * @param teamRepository the team repository for data access
     */
    public TeamServiceImpl(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TeamResponse findById(Long id) {
        ValidationUtil.validatePositive(id, "Team ID");

        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", id));

        int productCount = teamRepository.countProductsByTeamId(id);
        return mapToTeamResponse(team, productCount);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaginatedResponse<TeamResponse> findAll(int page, int size) {
        // Validate pagination parameters
        if (page < 0) {
            page = 0;
        }
        if (size <= 0 || size > 100) {
            size = 10;
        }

        // Get teams
        List<Team> teams = teamRepository.findAll(page, size);

        // Get total count for pagination
        long totalElements = teamRepository.count();

        // Map to response DTOs with product counts
        List<TeamResponse> teamResponses = teams.stream()
                .map(team -> {
                    int productCount = teamRepository.countProductsByTeamId(team.getId());
                    return mapToTeamResponse(team, productCount);
                })
                .collect(Collectors.toList());

        return new PaginatedResponse<>(teamResponses, page, size, totalElements);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TeamResponse create(CreateTeamRequest request) {
        // Validate required fields
        ValidationUtil.validateNotBlank(request.getName(), "Name");
        ValidationUtil.validateNotBlank(request.getColor(), "Color");

        // Validate hex color format
        ValidationUtil.validateHexColor(request.getColor(), "Color");

        // Generate or use provided slug
        String slug = request.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = ValidationUtil.generateSlug(request.getName());
        }

        // Check if slug already exists
        if (teamRepository.existsBySlug(slug)) {
            throw new ValidationException("Slug already exists. Please use a different name or provide a unique slug.");
        }

        // Create team entity
        Team team = new Team();
        team.setName(request.getName());
        team.setSlug(slug);
        team.setColor(request.getColor().toUpperCase());
        team.setLogo(request.getLogo());
        team.setDescription(request.getDescription());
        team.setIsActive(true);

        // Save to database
        Team savedTeam = teamRepository.save(team);

        return mapToTeamResponse(savedTeam, 0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TeamResponse update(Long id, UpdateTeamRequest request) {
        ValidationUtil.validatePositive(id, "Team ID");

        // Find existing team
        Team existingTeam = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", id));

        // Validate required fields
        ValidationUtil.validateNotBlank(request.getName(), "Name");
        ValidationUtil.validateNotBlank(request.getColor(), "Color");

        // Validate hex color format
        ValidationUtil.validateHexColor(request.getColor(), "Color");

        // Generate or use provided slug
        String slug = request.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = ValidationUtil.generateSlug(request.getName());
        }

        // Check if slug is being changed and if new slug already exists
        if (!existingTeam.getSlug().equals(slug) && teamRepository.existsBySlugExcludingId(slug, id)) {
            throw new ValidationException("Slug already exists. Please use a different name or provide a unique slug.");
        }

        // Update fields
        existingTeam.setName(request.getName());
        existingTeam.setSlug(slug);
        existingTeam.setColor(request.getColor().toUpperCase());
        existingTeam.setLogo(request.getLogo());
        existingTeam.setDescription(request.getDescription());

        if (request.getIsActive() != null) {
            existingTeam.setIsActive(request.getIsActive());
        }

        // Save updates
        Team updatedTeam = teamRepository.update(existingTeam);

        int productCount = teamRepository.countProductsByTeamId(id);
        return mapToTeamResponse(updatedTeam, productCount);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Long id) {
        ValidationUtil.validatePositive(id, "Team ID");

        // Check if team exists
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", id));

        // Check if team has associated products
        int productCount = teamRepository.countProductsByTeamId(id);
        if (productCount > 0) {
            throw new ValidationException(
                    "Cannot delete team '" + team.getName() + "' because it has " + productCount + " associated product(s). " +
                    "Please remove or reassign the products first."
            );
        }

        // Delete team
        teamRepository.deleteById(id);
    }

    /**
     * Maps a Team entity to a TeamResponse DTO.
     *
     * @param team         the Team entity
     * @param productCount the count of products associated with the team
     * @return the TeamResponse DTO
     */
    private TeamResponse mapToTeamResponse(Team team, int productCount) {
        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getSlug(),
                team.getColor(),
                team.getLogo(),
                team.getDescription(),
                team.getIsActive(),
                productCount,
                team.getCreatedAt()
        );
    }
}
