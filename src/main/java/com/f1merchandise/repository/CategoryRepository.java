package com.f1merchandise.repository;

import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.model.Category;
import com.f1merchandise.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository class for Category entity database operations.
 * Uses JDBC with PreparedStatement for all queries.
 */
public class CategoryRepository {

    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new CategoryRepository with the given database connection.
     *
     * @param databaseConnection the database connection to use
     */
    public CategoryRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Finds a category by its ID.
     *
     * @param id the category ID to search for
     * @return an Optional containing the category if found, or empty if not found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<Category> findById(Long id) {
        String sql = "SELECT * FROM categories WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return Optional.of(mapResultSetToCategory(resultSet));
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding category by ID: " + id, exception);
        }
    }

    /**
     * Finds a category by its slug.
     *
     * @param slug the category slug to search for
     * @return an Optional containing the category if found, or empty if not found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<Category> findBySlug(String slug) {
        String sql = "SELECT * FROM categories WHERE slug = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, slug);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return Optional.of(mapResultSetToCategory(resultSet));
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding category by slug: " + slug, exception);
        }
    }

    /**
     * Finds all categories with pagination.
     *
     * @param page the page number (0-indexed)
     * @param size the page size
     * @return a list of categories for the specified page
     * @throws DatabaseException if a database error occurs
     */
    public List<Category> findAll(int page, int size) {
        String sql = "SELECT * FROM categories ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<Category> categories = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, size);
            statement.setInt(2, page * size);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                categories.add(mapResultSetToCategory(resultSet));
            }
            return categories;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding all categories", exception);
        }
    }

    /**
     * Finds all active categories (for dropdown/selection).
     *
     * @return a list of all active categories
     * @throws DatabaseException if a database error occurs
     */
    public List<Category> findAllActive() {
        String sql = "SELECT * FROM categories WHERE is_active = true ORDER BY name ASC";
        List<Category> categories = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                categories.add(mapResultSetToCategory(resultSet));
            }
            return categories;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding all active categories", exception);
        }
    }

    /**
     * Saves a new category to the database.
     *
     * @param category the category to save
     * @return the saved category with generated ID
     * @throws DatabaseException if a database error occurs
     */
    public Category save(Category category) {
        String sql = "INSERT INTO categories (name, slug, description, is_active, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDateTime now = LocalDateTime.now();
            statement.setString(1, category.getName());
            statement.setString(2, category.getSlug());
            statement.setString(3, category.getDescription());
            statement.setBoolean(4, category.getIsActive());
            statement.setTimestamp(5, Timestamp.valueOf(now));
            statement.setTimestamp(6, Timestamp.valueOf(now));

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creating category failed, no rows affected.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    category.setId(generatedKeys.getLong(1));
                    category.setCreatedAt(now);
                    category.setUpdatedAt(now);
                } else {
                    throw new DatabaseException("Creating category failed, no ID obtained.");
                }
            }
            return category;
        } catch (SQLException exception) {
            throw new DatabaseException("Error saving category: " + category.getName(), exception);
        }
    }

    /**
     * Updates an existing category in the database.
     *
     * @param category the category to update
     * @return the updated category
     * @throws DatabaseException if a database error occurs
     */
    public Category update(Category category) {
        String sql = "UPDATE categories SET name = ?, slug = ?, description = ?, is_active = ?, updated_at = ? " +
                     "WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            LocalDateTime now = LocalDateTime.now();
            statement.setString(1, category.getName());
            statement.setString(2, category.getSlug());
            statement.setString(3, category.getDescription());
            statement.setBoolean(4, category.getIsActive());
            statement.setTimestamp(5, Timestamp.valueOf(now));
            statement.setLong(6, category.getId());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Updating category failed, no rows affected.");
            }

            category.setUpdatedAt(now);
            return category;
        } catch (SQLException exception) {
            throw new DatabaseException("Error updating category with ID: " + category.getId(), exception);
        }
    }

    /**
     * Deletes a category by its ID.
     *
     * @param id the category ID to delete
     * @throws DatabaseException if a database error occurs
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Error deleting category with ID: " + id, exception);
        }
    }

    /**
     * Checks if a category exists by its slug.
     *
     * @param slug the slug to check
     * @return true if a category with the slug exists, false otherwise
     * @throws DatabaseException if a database error occurs
     */
    public boolean existsBySlug(String slug) {
        String sql = "SELECT COUNT(*) FROM categories WHERE slug = ?";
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
     * Checks if a category exists by its slug, excluding a specific ID.
     * Useful for update operations to check for duplicate slugs.
     *
     * @param slug the slug to check
     * @param excludeId the ID to exclude from the check
     * @return true if another category with the slug exists, false otherwise
     * @throws DatabaseException if a database error occurs
     */
    public boolean existsBySlugExcludingId(String slug, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM categories WHERE slug = ? AND id != ?";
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
            throw new DatabaseException("Error checking slug existence excluding ID: " + slug, exception);
        }
    }

    /**
     * Checks if a category exists by its ID.
     *
     * @param id the category ID to check
     * @return true if the category exists, false otherwise
     * @throws DatabaseException if a database error occurs
     */
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM categories WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            return false;
        } catch (SQLException exception) {
            throw new DatabaseException("Error checking category existence for ID: " + id, exception);
        }
    }

    /**
     * Counts the total number of categories.
     *
     * @return the total count of categories
     * @throws DatabaseException if a database error occurs
     */
    public long count() {
        String sql = "SELECT COUNT(*) FROM categories";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting categories", exception);
        }
    }

    /**
     * Counts the number of products associated with a category.
     *
     * @param categoryId the category ID to count products for
     * @return the count of products in the category
     * @throws DatabaseException if a database error occurs
     */
    public int countProductsByCategoryId(Long categoryId) {
        String sql = "SELECT COUNT(*) FROM products WHERE category_id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, categoryId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting products for category ID: " + categoryId, exception);
        }
    }

    /**
     * Maps a ResultSet row to a Category object.
     *
     * @param resultSet the ResultSet positioned at the current row
     * @return the mapped Category object
     * @throws SQLException if a database error occurs
     */
    private Category mapResultSetToCategory(ResultSet resultSet) throws SQLException {
        Category category = new Category();
        category.setId(resultSet.getLong("id"));
        category.setName(resultSet.getString("name"));
        category.setSlug(resultSet.getString("slug"));
        category.setDescription(resultSet.getString("description"));
        category.setIsActive(resultSet.getBoolean("is_active"));

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            category.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            category.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return category;
    }
}
