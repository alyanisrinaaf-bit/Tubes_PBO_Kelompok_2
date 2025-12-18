package com.f1merchandise.repository;

import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.model.Product;
import com.f1merchandise.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository class for Product entity database operations.
 * Uses JDBC with PreparedStatement for all queries.
 */
public class ProductRepository {

    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new ProductRepository with the given database connection.
     *
     * @param databaseConnection the database connection to use
     */
    public ProductRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Finds a product by its ID.
     *
     * @param id the product ID to search for
     * @return an Optional containing the product if found, or empty if not found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<Product> findById(Long id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return Optional.of(mapResultSetToProduct(resultSet));
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding product by ID: " + id, exception);
        }
    }

    /**
     * Finds a product by its slug.
     *
     * @param slug the slug to search for
     * @return an Optional containing the product if found, or empty if not found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<Product> findBySlug(String slug) {
        String sql = "SELECT * FROM products WHERE slug = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, slug);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return Optional.of(mapResultSetToProduct(resultSet));
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding product by slug: " + slug, exception);
        }
    }

    /**
     * Finds all products with pagination and optional filters.
     *
     * @param page       the page number (0-indexed)
     * @param size       the number of items per page
     * @param teamId     optional team ID filter
     * @param categoryId optional category ID filter
     * @param isActive   optional active status filter
     * @param inStock    optional in-stock filter (stock > 0)
     * @param search     optional search keyword for name
     * @return a list of products for the requested page
     * @throws DatabaseException if a database error occurs
     */
    public List<Product> findAll(int page, int size, Long teamId, Long categoryId, 
                                  Boolean isActive, Boolean inStock, String search) {
        StringBuilder sql = new StringBuilder("SELECT * FROM products WHERE 1=1");
        List<Object> parameters = new ArrayList<>();

        appendFilters(sql, parameters, teamId, categoryId, isActive, inStock, search);
        
        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        parameters.add(size);
        parameters.add(page * size);

        List<Product> products = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            setParameters(statement, parameters);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                products.add(mapResultSetToProduct(resultSet));
            }
            return products;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding all products", exception);
        }
    }

    /**
     * Saves a new product to the database.
     *
     * @param product the product to save
     * @return the saved product with generated ID
     * @throws DatabaseException if a database error occurs
     */
    public Product save(Product product) {
        String sql = "INSERT INTO products (team_id, category_id, name, slug, description, " +
                     "price, stock, image, is_active, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDateTime now = LocalDateTime.now();
            
            setNullableLong(statement, 1, product.getTeamId());
            setNullableLong(statement, 2, product.getCategoryId());
            statement.setString(3, product.getName());
            statement.setString(4, product.getSlug());
            statement.setString(5, product.getDescription());
            statement.setBigDecimal(6, product.getPrice());
            statement.setInt(7, product.getStock() != null ? product.getStock() : 0);
            statement.setString(8, product.getImage());
            statement.setBoolean(9, product.getIsActive() != null ? product.getIsActive() : true);
            statement.setTimestamp(10, Timestamp.valueOf(now));
            statement.setTimestamp(11, Timestamp.valueOf(now));

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creating product failed, no rows affected");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getLong(1));
                    product.setCreatedAt(now);
                    product.setUpdatedAt(now);
                } else {
                    throw new DatabaseException("Creating product failed, no ID obtained");
                }
            }
            return product;
        } catch (SQLException exception) {
            throw new DatabaseException("Error saving product", exception);
        }
    }

    /**
     * Updates an existing product in the database.
     *
     * @param product the product to update
     * @return the updated product
     * @throws DatabaseException if a database error occurs
     */
    public Product update(Product product) {
        String sql = "UPDATE products SET team_id = ?, category_id = ?, name = ?, slug = ?, " +
                     "description = ?, price = ?, stock = ?, image = ?, is_active = ?, updated_at = ? " +
                     "WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            LocalDateTime now = LocalDateTime.now();
            
            setNullableLong(statement, 1, product.getTeamId());
            setNullableLong(statement, 2, product.getCategoryId());
            statement.setString(3, product.getName());
            statement.setString(4, product.getSlug());
            statement.setString(5, product.getDescription());
            statement.setBigDecimal(6, product.getPrice());
            statement.setInt(7, product.getStock());
            statement.setString(8, product.getImage());
            statement.setBoolean(9, product.getIsActive());
            statement.setTimestamp(10, Timestamp.valueOf(now));
            statement.setLong(11, product.getId());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Updating product failed, no rows affected");
            }

            product.setUpdatedAt(now);
            return product;
        } catch (SQLException exception) {
            throw new DatabaseException("Error updating product", exception);
        }
    }

    /**
     * Updates only the stock of a product.
     *
     * @param id       the product ID
     * @param newStock the new stock value
     * @throws DatabaseException if a database error occurs
     */
    public void updateStock(Long id, int newStock) {
        String sql = "UPDATE products SET stock = ?, updated_at = ? WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, newStock);
            statement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(3, id);

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Updating product stock failed, no rows affected");
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Error updating product stock for ID: " + id, exception);
        }
    }

    /**
     * Deletes a product by its ID.
     *
     * @param id the product ID to delete
     * @throws DatabaseException if a database error occurs
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Error deleting product with ID: " + id, exception);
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
        String sql = "SELECT COUNT(*) FROM products WHERE slug = ?";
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
     * Checks if a slug exists for a product other than the specified ID.
     *
     * @param slug      the slug to check
     * @param excludeId the product ID to exclude from the check
     * @return true if the slug exists for another product, false otherwise
     * @throws DatabaseException if a database error occurs
     */
    public boolean existsBySlugExcludingId(String slug, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM products WHERE slug = ? AND id != ?";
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
     * Counts products with optional filters.
     *
     * @param teamId     optional team ID filter
     * @param categoryId optional category ID filter
     * @param isActive   optional active status filter
     * @param inStock    optional in-stock filter (stock > 0)
     * @param search     optional search keyword for name
     * @return the count of matching products
     * @throws DatabaseException if a database error occurs
     */
    public long count(Long teamId, Long categoryId, Boolean isActive, Boolean inStock, String search) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM products WHERE 1=1");
        List<Object> parameters = new ArrayList<>();

        appendFilters(sql, parameters, teamId, categoryId, isActive, inStock, search);

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            setParameters(statement, parameters);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting products", exception);
        }
    }

    /**
     * Counts products by active status.
     *
     * @param isActive the active status to filter by
     * @return the count of products with the specified active status
     * @throws DatabaseException if a database error occurs
     */
    public long countByIsActive(boolean isActive) {
        String sql = "SELECT COUNT(*) FROM products WHERE is_active = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, isActive);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting products by active status", exception);
        }
    }

    /**
     * Counts products with stock below or equal to the threshold.
     *
     * @param threshold the stock threshold
     * @return the count of low stock products
     * @throws DatabaseException if a database error occurs
     */
    public long countLowStock(int threshold) {
        String sql = "SELECT COUNT(*) FROM products WHERE stock <= ? AND is_active = true";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, threshold);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting low stock products", exception);
        }
    }

    /**
     * Appends filter conditions to the SQL query.
     *
     * @param sql        the SQL StringBuilder
     * @param parameters the list to add parameters to
     * @param teamId     optional team ID filter
     * @param categoryId optional category ID filter
     * @param isActive   optional active status filter
     * @param inStock    optional in-stock filter
     * @param search     optional search keyword
     */
    private void appendFilters(StringBuilder sql, List<Object> parameters,
                               Long teamId, Long categoryId, Boolean isActive,
                               Boolean inStock, String search) {
        if (teamId != null) {
            sql.append(" AND team_id = ?");
            parameters.add(teamId);
        }
        if (categoryId != null) {
            sql.append(" AND category_id = ?");
            parameters.add(categoryId);
        }
        if (isActive != null) {
            sql.append(" AND is_active = ?");
            parameters.add(isActive);
        }
        if (inStock != null && inStock) {
            sql.append(" AND stock > 0");
        }
        if (search != null && !search.isBlank()) {
            sql.append(" AND name LIKE ?");
            parameters.add("%" + search + "%");
        }
    }

    /**
     * Sets parameters on a PreparedStatement.
     *
     * @param statement  the PreparedStatement
     * @param parameters the list of parameters
     * @throws SQLException if a database error occurs
     */
    private void setParameters(PreparedStatement statement, List<Object> parameters) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            Object param = parameters.get(i);
            if (param instanceof Long) {
                statement.setLong(i + 1, (Long) param);
            } else if (param instanceof Integer) {
                statement.setInt(i + 1, (Integer) param);
            } else if (param instanceof Boolean) {
                statement.setBoolean(i + 1, (Boolean) param);
            } else if (param instanceof String) {
                statement.setString(i + 1, (String) param);
            }
        }
    }

    /**
     * Sets a nullable Long parameter on a PreparedStatement.
     *
     * @param statement the PreparedStatement
     * @param index     the parameter index
     * @param value     the value to set
     * @throws SQLException if a database error occurs
     */
    private void setNullableLong(PreparedStatement statement, int index, Long value) throws SQLException {
        if (value != null) {
            statement.setLong(index, value);
        } else {
            statement.setNull(index, Types.BIGINT);
        }
    }

    /**
     * Maps a ResultSet row to a Product object.
     *
     * @param resultSet the ResultSet positioned at the current row
     * @return the mapped Product object
     * @throws SQLException if a database error occurs
     */
    private Product mapResultSetToProduct(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setId(resultSet.getLong("id"));
        
        long teamId = resultSet.getLong("team_id");
        product.setTeamId(resultSet.wasNull() ? null : teamId);
        
        long categoryId = resultSet.getLong("category_id");
        product.setCategoryId(resultSet.wasNull() ? null : categoryId);
        
        product.setName(resultSet.getString("name"));
        product.setSlug(resultSet.getString("slug"));
        product.setDescription(resultSet.getString("description"));
        product.setPrice(resultSet.getBigDecimal("price"));
        product.setStock(resultSet.getInt("stock"));
        product.setImage(resultSet.getString("image"));
        product.setIsActive(resultSet.getBoolean("is_active"));

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            product.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            product.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return product;
    }
}
