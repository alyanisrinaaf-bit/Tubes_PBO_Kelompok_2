package com.f1merchandise.repository;

import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.model.Team;
import com.f1merchandise.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository class for Team entity database operations.
 * Uses JDBC with PreparedStatement for all queries.
 */
public class TeamRepository {

    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new TeamRepository with the given database connection.
     *
     * @param databaseConnection the database connection to use
     */
    public TeamRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Finds a team by its ID.
     *
     * @param id the team ID to search for
     * @return an Optional containing the team if found, or empty if not found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<Team> findById(Long id) {
        String sql = "SELECT * FROM teams WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return Optional.of(mapResultSetToTeam(resultSet));
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding team by ID: " + id, exception);
        }
    }

    /**
     * Finds a team by its slug.
     *
     * @param slug the slug to search for
     * @return an Optional containing the team if found, or empty if not found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<Team> findBySlug(String slug) {
        String sql = "SELECT * FROM teams WHERE slug = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, slug);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return Optional.of(mapResultSetToTeam(resultSet));
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding team by slug: " + slug, exception);
        }
    }

    /**
     * Finds all teams with pagination.
     *
     * @param page the page number (0-indexed)
     * @param size the number of items per page
     * @return a list of teams for the requested page
     * @throws DatabaseException if a database error occurs
     */
    public List<Team> findAll(int page, int size) {
        String sql = "SELECT * FROM teams ORDER BY name ASC LIMIT ? OFFSET ?";
        List<Team> teams = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, size);
            statement.setInt(2, page * size);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                teams.add(mapResultSetToTeam(resultSet));
            }
            return teams;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding all teams", exception);
        }
    }

    /**
     * Finds all active teams (for dropdown lists).
     *
     * @return a list of all active teams
     * @throws DatabaseException if a database error occurs
     */
    public List<Team> findAllActive() {
        String sql = "SELECT * FROM teams WHERE is_active = true ORDER BY name ASC";
        List<Team> teams = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                teams.add(mapResultSetToTeam(resultSet));
            }
            return teams;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding active teams", exception);
        }
    }

    /**
     * Saves a new team to the database.
     *
     * @param team the team to save
     * @return the saved team with generated ID
     * @throws DatabaseException if a database error occurs
     */
    public Team save(Team team) {
        String sql = "INSERT INTO teams (name, slug, color, logo, description, is_active, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDateTime now = LocalDateTime.now();
            statement.setString(1, team.getName());
            statement.setString(2, team.getSlug());
            statement.setString(3, team.getColor());
            statement.setString(4, team.getLogo());
            statement.setString(5, team.getDescription());
            statement.setBoolean(6, team.getIsActive() != null ? team.getIsActive() : true);
            statement.setTimestamp(7, Timestamp.valueOf(now));
            statement.setTimestamp(8, Timestamp.valueOf(now));

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creating team failed, no rows affected");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    team.setId(generatedKeys.getLong(1));
                    team.setCreatedAt(now);
                    team.setUpdatedAt(now);
                } else {
                    throw new DatabaseException("Creating team failed, no ID obtained");
                }
            }
            return team;
        } catch (SQLException exception) {
            throw new DatabaseException("Error saving team", exception);
        }
    }

    /**
     * Updates an existing team in the database.
     *
     * @param team the team to update
     * @return the updated team
     * @throws DatabaseException if a database error occurs
     */
    public Team update(Team team) {
        String sql = "UPDATE teams SET name = ?, slug = ?, color = ?, logo = ?, description = ?, " +
                     "is_active = ?, updated_at = ? WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            LocalDateTime now = LocalDateTime.now();
            statement.setString(1, team.getName());
            statement.setString(2, team.getSlug());
            statement.setString(3, team.getColor());
            statement.setString(4, team.getLogo());
            statement.setString(5, team.getDescription());
            statement.setBoolean(6, team.getIsActive());
            statement.setTimestamp(7, Timestamp.valueOf(now));
            statement.setLong(8, team.getId());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Updating team failed, no rows affected");
            }

            team.setUpdatedAt(now);
            return team;
        } catch (SQLException exception) {
            throw new DatabaseException("Error updating team", exception);
        }
    }

    /**
     * Deletes a team by its ID.
     *
     * @param id the team ID to delete
     * @throws DatabaseException if a database error occurs
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM teams WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Error deleting team with ID: " + id, exception);
        }
    }

    /**
     * Checks if a slug already exists in the database.
     *
     * @param slug the slug to check
     * @return true if the slug exists, false otherwise
     * @throws DatabaseException if a database error occurs
     */
    public boolean existsBySlug(String slug) {
        String sql = "SELECT COUNT(*) FROM teams WHERE slug = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, slug);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            return false;
        } catch (SQLException exception) {
            throw new DatabaseException("Error checking slug existence: " + slug, exception);
        }
    }

    /**
     * Checks if a slug exists for a team other than the specified ID.
     *
     * @param slug      the slug to check
     * @param excludeId the team ID to exclude from the check
     * @return true if the slug exists for another team, false otherwise
     * @throws DatabaseException if a database error occurs
     */
    public boolean existsBySlugExcludingId(String slug, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM teams WHERE slug = ? AND id != ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, slug);
            statement.setLong(2, excludeId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            return false;
        } catch (SQLException exception) {
            throw new DatabaseException("Error checking slug existence excluding ID: " + excludeId, exception);
        }
    }

    /**
     * Counts the number of products associated with a team.
     * Used for delete validation.
     *
     * @param teamId the team ID to check
     * @return the count of products associated with the team
     * @throws DatabaseException if a database error occurs
     */
    public int countProductsByTeamId(Long teamId) {
        String sql = "SELECT COUNT(*) FROM products WHERE team_id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, teamId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting products for team ID: " + teamId, exception);
        }
    }

    /**
     * Counts the total number of teams.
     *
     * @return the total count of teams
     * @throws DatabaseException if a database error occurs
     */
    public long count() {
        String sql = "SELECT COUNT(*) FROM teams";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting teams", exception);
        }
    }

    /**
     * Maps a ResultSet row to a Team object.
     *
     * @param resultSet the ResultSet positioned at the current row
     * @return the mapped Team object
     * @throws SQLException if a database error occurs
     */
    private Team mapResultSetToTeam(ResultSet resultSet) throws SQLException {
        Team team = new Team();
        team.setId(resultSet.getLong("id"));
        team.setName(resultSet.getString("name"));
        team.setSlug(resultSet.getString("slug"));
        team.setColor(resultSet.getString("color"));
        team.setLogo(resultSet.getString("logo"));
        team.setDescription(resultSet.getString("description"));
        team.setIsActive(resultSet.getBoolean("is_active"));

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            team.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            team.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return team;
    }
}
