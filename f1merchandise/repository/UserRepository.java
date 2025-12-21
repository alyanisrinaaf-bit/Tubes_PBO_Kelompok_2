package com.f1merchandise.repository;

import com.f1merchandise.enums.UserRole;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.model.User;
import com.f1merchandise.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository class for User entity database operations.
 * Uses JDBC with PreparedStatement for all queries.
 */
public class UserRepository {

    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new UserRepository with the given database connection.
     *
     * @param databaseConnection the database connection manager
     */
    public UserRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Finds a user by their ID.
     *
     * @param id the user ID to search for
     * @return an Optional containing the user if found, or empty if not found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<User> findById(Long id) {
        String sql = "SELECT id, name, email, password, role, phone, address, is_active, created_at, updated_at " +
                     "FROM users WHERE id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToUser(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding user by id: " + id, exception);
        }
    }

    /**
     * Finds a user by their email address.
     *
     * @param email the email to search for
     * @return an Optional containing the user if found, or empty if not found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT id, name, email, password, role, phone, address, is_active, created_at, updated_at " +
                     "FROM users WHERE email = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToUser(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding user by email: " + email, exception);
        }
    }

    /**
     * Finds all users with pagination.
     *
     * @param page the page number (0-indexed)
     * @param size the number of items per page
     * @return a list of users for the requested page
     * @throws DatabaseException if a database error occurs
     */
    public List<User> findAll(int page, int size) {
        String sql = "SELECT id, name, email, password, role, phone, address, is_active, created_at, updated_at " +
                     "FROM users ORDER BY id ASC LIMIT ? OFFSET ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, size);
            statement.setInt(2, page * size);

            try (ResultSet resultSet = statement.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (resultSet.next()) {
                    users.add(mapResultSetToUser(resultSet));
                }
                return users;
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding all users", exception);
        }
    }

    /**
     * Finds all users with filters and pagination.
     *
     * @param page     the page number (0-indexed)
     * @param size     the number of items per page
     * @param role     optional filter by role
     * @param isActive optional filter by active status
     * @param search   optional search term for name or email
     * @return a list of filtered users for the requested page
     * @throws DatabaseException if a database error occurs
     */
    public List<User> findAllWithFilters(int page, int size, UserRole role, Boolean isActive, String search) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append("SELECT id, name, email, password, role, phone, address, is_active, created_at, updated_at ");
        sqlBuilder.append("FROM users WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (role != null) {
            sqlBuilder.append("AND role = ? ");
            params.add(role.getDatabaseValue());
        }

        if (isActive != null) {
            sqlBuilder.append("AND is_active = ? ");
            params.add(isActive);
        }

        if (search != null && !search.isBlank()) {
            sqlBuilder.append("AND (name LIKE ? OR email LIKE ?) ");
            String searchPattern = "%" + search + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }

        sqlBuilder.append("ORDER BY id ASC LIMIT ? OFFSET ?");
        params.add(size);
        params.add(page * size);

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (resultSet.next()) {
                    users.add(mapResultSetToUser(resultSet));
                }
                return users;
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding users with filters", exception);
        }
    }

    /**
     * Saves a new user to the database.
     *
     * @param user the user to save
     * @return the saved user with generated ID
     * @throws DatabaseException if a database error occurs
     */
    public User save(User user) {
        String sql = "INSERT INTO users (name, email, password, role, phone, address, is_active, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            LocalDateTime now = LocalDateTime.now();

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRole().getDatabaseValue());
            statement.setString(5, user.getPhone());
            statement.setString(6, user.getAddress());
            statement.setBoolean(7, user.getIsActive() != null ? user.getIsActive() : true);
            statement.setTimestamp(8, Timestamp.valueOf(now));
            statement.setTimestamp(9, Timestamp.valueOf(now));

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("Creating user failed, no rows affected", null);
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getLong(1));
                    user.setCreatedAt(now);
                    user.setUpdatedAt(now);
                } else {
                    throw new DatabaseException("Creating user failed, no ID obtained", null);
                }
            }

            return user;
        } catch (SQLException exception) {
            throw new DatabaseException("Error saving user", exception);
        }
    }

    /**
     * Updates an existing user in the database.
     *
     * @param user the user to update
     * @return the updated user
     * @throws DatabaseException if a database error occurs
     */
    public User update(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, role = ?, phone = ?, address = ?, " +
                     "is_active = ?, updated_at = ? WHERE id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            LocalDateTime now = LocalDateTime.now();

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getRole().getDatabaseValue());
            statement.setString(4, user.getPhone());
            statement.setString(5, user.getAddress());
            statement.setBoolean(6, user.getIsActive() != null ? user.getIsActive() : true);
            statement.setTimestamp(7, Timestamp.valueOf(now));
            statement.setLong(8, user.getId());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("Updating user failed, no rows affected", null);
            }

            user.setUpdatedAt(now);
            return user;
        } catch (SQLException exception) {
            throw new DatabaseException("Error updating user", exception);
        }
    }

    /**
     * Deletes a user by their ID.
     *
     * @param id the user ID to delete
     * @throws DatabaseException if a database error occurs
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Error deleting user by id: " + id, exception);
        }
    }

    /**
     * Checks if an email already exists in the database.
     *
     * @param email the email to check
     * @return true if the email exists, false otherwise
     * @throws DatabaseException if a database error occurs
     */
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
                return false;
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error checking email existence: " + email, exception);
        }
    }

    /**
     * Checks if an email exists for a user other than the specified ID.
     *
     * @param email     the email to check
     * @param excludeId the user ID to exclude from the check
     * @return true if the email exists for another user, false otherwise
     * @throws DatabaseException if a database error occurs
     */
    public boolean existsByEmailExcludingId(String email, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ? AND id != ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);
            statement.setLong(2, excludeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
                return false;
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error checking email existence excluding id: " + excludeId, exception);
        }
    }

    /**
     * Counts the total number of users.
     *
     * @return the total count of users
     * @throws DatabaseException if a database error occurs
     */
    public long count() {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting users", exception);
        }
    }

    /**
     * Counts users with filters.
     *
     * @param role     optional filter by role
     * @param isActive optional filter by active status
     * @param search   optional search term for name or email
     * @return the count of users matching the filters
     * @throws DatabaseException if a database error occurs
     */
    public long countWithFilters(UserRole role, Boolean isActive, String search) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append("SELECT COUNT(*) FROM users WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (role != null) {
            sqlBuilder.append("AND role = ? ");
            params.add(role.getDatabaseValue());
        }

        if (isActive != null) {
            sqlBuilder.append("AND is_active = ? ");
            params.add(isActive);
        }

        if (search != null && !search.isBlank()) {
            sqlBuilder.append("AND (name LIKE ? OR email LIKE ?) ");
            String searchPattern = "%" + search + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
                return 0;
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting users with filters", exception);
        }
    }

    /**
     * Counts users by role.
     *
     * @param role the role to count
     * @return the count of users with the specified role
     * @throws DatabaseException if a database error occurs
     */
    public long countByRole(UserRole role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, role.getDatabaseValue());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
                return 0;
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting users by role: " + role, exception);
        }
    }

    /**
     * Maps a ResultSet row to a User object.
     *
     * @param resultSet the ResultSet positioned at the current row
     * @return the mapped User object
     * @throws SQLException if a database error occurs
     */
    private User mapResultSetToUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setId(resultSet.getLong("id"));
        user.setName(resultSet.getString("name"));
        user.setEmail(resultSet.getString("email"));
        user.setPassword(resultSet.getString("password"));
        user.setRole(UserRole.fromString(resultSet.getString("role")));
        user.setPhone(resultSet.getString("phone"));
        user.setAddress(resultSet.getString("address"));
        user.setIsActive(resultSet.getBoolean("is_active"));

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            user.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return user;
    }
}

