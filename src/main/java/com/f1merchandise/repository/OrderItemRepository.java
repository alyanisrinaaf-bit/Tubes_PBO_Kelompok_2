package com.f1merchandise.repository;

import com.f1merchandise.dto.response.ProductReportResponse;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.model.OrderItem;
import com.f1merchandise.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for OrderItem entity database operations.
 * Provides methods for aggregating product sales statistics.
 */
public class OrderItemRepository {

    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new OrderItemRepository with the given database connection.
     *
     * @param databaseConnection the database connection to use
     */
    public OrderItemRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Finds top selling products by total quantity sold.
     * Only counts items from delivered orders to ensure accurate sales data.
     *
     * @param limit the maximum number of products to return
     * @return a list of order items with aggregated sales data
     * @throws DatabaseException if a database error occurs
     */
    public List<OrderItem> findTopProducts(int limit) {
        String sql = "SELECT oi.product_id, oi.product_name, p.image AS product_image, " +
                     "SUM(oi.quantity) AS total_quantity_sold, " +
                     "SUM(oi.subtotal) AS total_revenue " +
                     "FROM order_items oi " +
                     "JOIN orders o ON oi.order_id = o.id " +
                     "LEFT JOIN products p ON oi.product_id = p.id " +
                     "WHERE o.status = 'delivered' " +
                     "GROUP BY oi.product_id, oi.product_name, p.image " +
                     "ORDER BY total_quantity_sold DESC " +
                     "LIMIT ?";
        
        List<OrderItem> topProducts = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                OrderItem item = new OrderItem();
                item.setProductId(resultSet.getLong("product_id"));
                item.setProductName(resultSet.getString("product_name"));
                item.setProductImage(resultSet.getString("product_image"));
                item.setTotalQuantitySold(resultSet.getInt("total_quantity_sold"));
                item.setTotalRevenue(resultSet.getBigDecimal("total_revenue"));
                topProducts.add(item);
            }
            return topProducts;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding top selling products", exception);
        }
    }

    /**
     * Finds product performance report data for a date range.
     * Only includes delivered orders for accurate sales calculation.
     *
     * @param startDate the start date of the report period
     * @param endDate   the end date of the report period
     * @return a list of product report responses
     * @throws DatabaseException if a database error occurs
     */
    public List<ProductReportResponse> findProductReportByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT oi.product_id, oi.product_name, " +
                     "t.name AS team_name, c.name AS category_name, " +
                     "SUM(oi.quantity) AS quantity_sold, " +
                     "SUM(oi.subtotal) AS revenue, " +
                     "p.stock AS current_stock, p.is_active " +
                     "FROM order_items oi " +
                     "JOIN orders o ON oi.order_id = o.id " +
                     "LEFT JOIN products p ON oi.product_id = p.id " +
                     "LEFT JOIN teams t ON p.team_id = t.id " +
                     "LEFT JOIN categories c ON p.category_id = c.id " +
                     "WHERE o.status = 'delivered' " +
                     "AND o.created_at >= ? AND o.created_at < ? " +
                     "GROUP BY oi.product_id, oi.product_name, t.name, c.name, p.stock, p.is_active " +
                     "ORDER BY quantity_sold DESC";

        List<ProductReportResponse> productReports = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
            statement.setTimestamp(2, Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                ProductReportResponse report = new ProductReportResponse();
                report.setProductId(resultSet.getLong("product_id"));
                report.setProductName(resultSet.getString("product_name"));
                report.setTeamName(resultSet.getString("team_name"));
                report.setCategoryName(resultSet.getString("category_name"));
                report.setQuantitySold(resultSet.getInt("quantity_sold"));
                report.setRevenue(resultSet.getBigDecimal("revenue"));
                
                int currentStock = resultSet.getInt("current_stock");
                report.setCurrentStock(currentStock);
                
                boolean isActive = resultSet.getBoolean("is_active");
                report.setStockStatus(determineStockStatus(currentStock, isActive));
                
                productReports.add(report);
            }
            return productReports;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding product report by date range", exception);
        }
    }

    /**
     * Determines the stock status based on current stock level and active status.
     *
     * @param currentStock the current stock level
     * @param isActive     whether the product is active
     * @return the stock status string
     */
    private String determineStockStatus(int currentStock, boolean isActive) {
        if (!isActive) {
            return "Inactive";
        }
        if (currentStock == 0) {
            return "Out of Stock";
        }
        if (currentStock <= 10) {
            return "Low Stock";
        }
        return "In Stock";
    }

    /**
     * Finds all order items for a given order ID.
     *
     * @param orderId the order ID
     * @return a list of order items for the order
     * @throws DatabaseException if a database error occurs
     */
    public List<OrderItem> findByOrderId(Long orderId) {
        String sql = "SELECT oi.id, oi.order_id, oi.product_id, oi.product_name, " +
                     "oi.product_price, oi.quantity, oi.subtotal, oi.created_at, oi.updated_at, " +
                     "p.image AS product_image " +
                     "FROM order_items oi " +
                     "LEFT JOIN products p ON oi.product_id = p.id " +
                     "WHERE oi.order_id = ? " +
                     "ORDER BY oi.id ASC";

        List<OrderItem> items = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                OrderItem item = mapResultSetToOrderItem(resultSet);
                items.add(item);
            }
            return items;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding order items by order id: " + orderId, exception);
        }
    }

    /**
     * Maps a ResultSet row to an OrderItem object.
     *
     * @param resultSet the ResultSet positioned at the current row
     * @return the mapped OrderItem object
     * @throws SQLException if a database error occurs
     */
    private OrderItem mapResultSetToOrderItem(ResultSet resultSet) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(resultSet.getLong("id"));
        item.setOrderId(resultSet.getLong("order_id"));
        item.setProductId(resultSet.getLong("product_id"));
        item.setProductName(resultSet.getString("product_name"));
        item.setProductPrice(resultSet.getBigDecimal("product_price"));
        item.setQuantity(resultSet.getInt("quantity"));
        item.setSubtotal(resultSet.getBigDecimal("subtotal"));

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            item.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            item.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        // Optional product image from JOIN
        try {
            item.setProductImage(resultSet.getString("product_image"));
        } catch (SQLException ignored) {
            // Column may not be present in all queries
        }

        return item;
    }

    /**
     * Saves a new order item to the database.
     *
     * @param orderItem the order item to save
     * @return the saved order item with generated ID
     * @throws DatabaseException if a database error occurs
     */
    public OrderItem save(OrderItem orderItem) {
        String sql = "INSERT INTO order_items (order_id, product_id, product_name, " +
                     "product_price, quantity, subtotal, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, orderItem.getOrderId());
            statement.setLong(2, orderItem.getProductId());
            statement.setString(3, orderItem.getProductName() != null ? 
                    orderItem.getProductName() : getProductName(orderItem.getProductId()));
            statement.setBigDecimal(4, orderItem.getPrice());
            statement.setInt(5, orderItem.getQuantity());
            statement.setBigDecimal(6, orderItem.getSubtotal());
            statement.setTimestamp(7, Timestamp.valueOf(orderItem.getCreatedAt()));

            statement.executeUpdate();

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next()) {
                orderItem.setId(generatedKeys.getLong(1));
            }

            return orderItem;
        } catch (SQLException exception) {
            throw new DatabaseException("Error saving order item", exception);
        }
    }

    /**
     * Gets the product name by product ID.
     *
     * @param productId the product ID
     * @return the product name
     */
    private String getProductName(Long productId) {
        String sql = "SELECT name FROM products WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, productId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getString("name");
            }
            return "Unknown Product";
        } catch (SQLException exception) {
            return "Unknown Product";
        }
    }

    /**
     * Counts the number of order items for a given order ID.
     *
     * @param orderId the order ID
     * @return the count of items in the order
     * @throws DatabaseException if a database error occurs
     */
    public int countByOrderId(Long orderId) {
        String sql = "SELECT COUNT(*) FROM order_items WHERE order_id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting order items: " + orderId, exception);
        }
    }
}

