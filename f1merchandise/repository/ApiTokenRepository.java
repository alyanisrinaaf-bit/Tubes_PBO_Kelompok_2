package com.f1merchandise.repository;

import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.model.ApiToken;
import com.f1merchandise.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository class for ApiToken entity database operations.
 * Uses JDBC with PreparedStatement for all queries.
 */
public class ApiTokenRepository {

    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new ApiTokenRepository with the given database connection.
     *
     * @param databaseConnection the database connection manager
     */
    public ApiTokenRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Finds an API token by its token string.
     *
     * @param token the token string to search for
     * @return an Optional containing the ApiToken if found, or empty if not found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<ApiToken> findByToken(String token) {
        String sql = "SELECT id, user_id, token, expires_at, created_at FROM api_tokens WHERE token = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, token);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToApiToken(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding token", exception);
        }
    }

    /**
     * Saves a new API token to the database.
     *
     * @param apiToken the token to save
     * @return the saved token with generated ID
     * @throws DatabaseException if a database error occurs
     */
    public ApiToken save(ApiToken apiToken) {
        String sql = "INSERT INTO api_tokens (user_id, token, expires_at, created_at) VALUES (?, ?, ?, ?)";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, apiToken.getUserId());
            statement.setString(2, apiToken.getToken());

            if (apiToken.getExpiresAt() != null) {
                statement.setTimestamp(3, Timestamp.valueOf(apiToken.getExpiresAt()));
            } else {
                statement.setNull(3, Types.TIMESTAMP);
            }

            LocalDateTime createdAt = apiToken.getCreatedAt() != null ? apiToken.getCreatedAt() : LocalDateTime.now();
            statement.setTimestamp(4, Timestamp.valueOf(createdAt));

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creating token failed, no rows affected");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    apiToken.setId(generatedKeys.getLong(1));
                } else {
                    throw new DatabaseException("Creating token failed, no ID obtained");
                }
            }

            return apiToken;
        } catch (SQLException exception) {
            throw new DatabaseException("Error saving token", exception);
        }
    }

    /**
     * Deletes an API token by its token string.
     *
     * @param token the token string to delete
     * @throws DatabaseException if a database error occurs
     */
    public void deleteByToken(String token) {
        String sql = "DELETE FROM api_tokens WHERE token = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, token);
            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new DatabaseException("Error deleting token", exception);
        }
    }

    /**
     * Deletes all expired tokens from the database.
     * This can be called periodically to clean up expired tokens.
     *
     * @return the number of deleted tokens
     * @throws DatabaseException if a database error occurs
     */
    public int deleteExpiredTokens() {
        String sql = "DELETE FROM api_tokens WHERE expires_at IS NOT NULL AND expires_at < ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            return statement.executeUpdate();

        } catch (SQLException exception) {
            throw new DatabaseException("Error deleting expired tokens", exception);
        }
    }

    /**
     * Maps a ResultSet row to an ApiToken object.
     *
     * @param resultSet the ResultSet positioned at the current row
     * @return the mapped ApiToken object
     * @throws SQLException if a database error occurs
     */
    private ApiToken mapResultSetToApiToken(ResultSet resultSet) throws SQLException {
        ApiToken apiToken = new ApiToken();
        apiToken.setId(resultSet.getLong("id"));
        apiToken.setUserId(resultSet.getLong("user_id"));
        apiToken.setToken(resultSet.getString("token"));

        Timestamp expiresAt = resultSet.getTimestamp("expires_at");
        if (expiresAt != null) {
            apiToken.setExpiresAt(expiresAt.toLocalDateTime());
        }

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            apiToken.setCreatedAt(createdAt.toLocalDateTime());
        }

        return apiToken;
    }
}
