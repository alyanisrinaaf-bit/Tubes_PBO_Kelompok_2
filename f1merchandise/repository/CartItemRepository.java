package com.f1merchandise.repository;

import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.model.CartItem;
import com.f1merchandise.model.Product;
import com.f1merchandise.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository for cart item database operations.
 * Provides CRUD operations for the cart_items table.
 */
public class CartItemRepository {

    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new CartItemRepository.
     *
     * @param databaseConnection the database connection
     */
    public CartItemRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Finds all cart items for a specific user with product details.
     *
     * @param userId the user ID
     * @return list of cart items with product data
     */
    public List<CartItem> findByUserIdWithProduct(Long userId) {
        String sql = """
            SELECT ci.id, ci.user_id, ci.product_id, ci.quantity, ci.created_at, ci.updated_at,
                   p.id as p_id, p.name as p_name, p.slug as p_slug, p.price as p_price, 
                   p.stock as p_stock, p.image as p_image, p.is_active as p_is_active
            FROM cart_items ci
            JOIN products p ON ci.product_id = p.id
            WHERE ci.user_id = ?
            ORDER BY ci.created_at DESC
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, userId);
            ResultSet resultSet = statement.executeQuery();

            List<CartItem> cartItems = new ArrayList<>();
            while (resultSet.next()) {
                cartItems.add(mapResultSetToCartItemWithProduct(resultSet));
            }
            return cartItems;

        } catch (SQLException exception) {
            throw new DatabaseException("Error finding cart items for user", exception);
        }
    }

    /**
     * Finds a cart item by ID.
     *
     * @param id the cart item ID
     * @return optional containing the cart item if found
     */
    public Optional<CartItem> findById(Long id) {
        String sql = "SELECT * FROM cart_items WHERE id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(mapResultSetToCartItem(resultSet));
            }
            return Optional.empty();

        } catch (SQLException exception) {
            throw new DatabaseException("Error finding cart item by id", exception);
        }
    }

    /**
     * Finds a cart item by user ID and product ID.
     *
     * @param userId    the user ID
     * @param productId the product ID
     * @return optional containing the cart item if found
     */
    public Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId) {
        String sql = "SELECT * FROM cart_items WHERE user_id = ? AND product_id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, userId);
            statement.setLong(2, productId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(mapResultSetToCartItem(resultSet));
            }
            return Optional.empty();

        } catch (SQLException exception) {
            throw new DatabaseException("Error finding cart item by user and product", exception);
        }
    }

    /**
     * Saves a new cart item to the database.
     *
     * @param cartItem the cart item to save
     * @return the saved cart item with generated ID
     */
    public CartItem save(CartItem cartItem) {
        String sql = """
            INSERT INTO cart_items (user_id, product_id, quantity, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, cartItem.getUserId());
            statement.setLong(2, cartItem.getProductId());
            statement.setInt(3, cartItem.getQuantity());
            statement.setTimestamp(4, Timestamp.valueOf(cartItem.getCreatedAt()));
            statement.setTimestamp(5, Timestamp.valueOf(cartItem.getUpdatedAt()));

            statement.executeUpdate();

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next()) {
                cartItem.setId(generatedKeys.getLong(1));
            }

            return cartItem;

        } catch (SQLException exception) {
            throw new DatabaseException("Error saving cart item", exception);
        }
    }

    /**
     * Updates an existing cart item.
     *
     * @param cartItem the cart item to update
     * @return the updated cart item
     */
    public CartItem update(CartItem cartItem) {
        String sql = "UPDATE cart_items SET quantity = ?, updated_at = ? WHERE id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, cartItem.getQuantity());
            statement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(3, cartItem.getId());

            statement.executeUpdate();
            cartItem.setUpdatedAt(LocalDateTime.now());

            return cartItem;

        } catch (SQLException exception) {
            throw new DatabaseException("Error updating cart item", exception);
        }
    }

    /**
     * Deletes a cart item by ID.
     *
     * @param id the cart item ID
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM cart_items WHERE id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new DatabaseException("Error deleting cart item", exception);
        }
    }

    /**
     * Deletes all cart items for a user.
     *
     * @param userId the user ID
     */
    public void deleteByUserId(Long userId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, userId);
            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new DatabaseException("Error deleting cart items for user", exception);
        }
    }

    /**
     * Maps a ResultSet to a CartItem entity.
     *
     * @param resultSet the result set
     * @return the mapped CartItem
     * @throws SQLException if an error occurs reading the result set
     */
    private CartItem mapResultSetToCartItem(ResultSet resultSet) throws SQLException {
        CartItem cartItem = new CartItem();
        cartItem.setId(resultSet.getLong("id"));
        cartItem.setUserId(resultSet.getLong("user_id"));
        cartItem.setProductId(resultSet.getLong("product_id"));
        cartItem.setQuantity(resultSet.getInt("quantity"));

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            cartItem.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            cartItem.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return cartItem;
    }

    /**
     * Maps a ResultSet to a CartItem entity with Product data.
     *
     * @param resultSet the result set
     * @return the mapped CartItem with Product
     * @throws SQLException if an error occurs reading the result set
     */
    private CartItem mapResultSetToCartItemWithProduct(ResultSet resultSet) throws SQLException {
        CartItem cartItem = mapResultSetToCartItem(resultSet);

        Product product = new Product();
        product.setId(resultSet.getLong("p_id"));
        product.setName(resultSet.getString("p_name"));
        product.setSlug(resultSet.getString("p_slug"));
        product.setPrice(resultSet.getBigDecimal("p_price"));
        product.setStock(resultSet.getInt("p_stock"));
        product.setImage(resultSet.getString("p_image"));
        product.setIsActive(resultSet.getBoolean("p_is_active"));

        cartItem.setProduct(product);

        return cartItem;
    }
}
