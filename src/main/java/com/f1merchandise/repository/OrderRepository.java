package com.f1merchandise.repository;

import com.f1merchandise.dto.response.OrderReportResponse;
import com.f1merchandise.dto.response.SalesReportResponse;
import com.f1merchandise.enums.OrderStatus;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.model.Order;
import com.f1merchandise.util.DatabaseConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository class for Order entity database operations.
 * Provides methods for dashboard statistics and order queries.
 */
public class OrderRepository {

    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new OrderRepository with the given database connection.
     *
     * @param databaseConnection the database connection to use
     */
    public OrderRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Counts total number of orders.
     *
     * @return the total count of orders
     * @throws DatabaseException if a database error occurs
     */
    public long countAll() {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting all orders", exception);
        }
    }

    /**
     * Counts orders by status.
     *
     * @param status the order status to count
     * @return the count of orders with the specified status
     * @throws DatabaseException if a database error occurs
     */
    public long countByStatus(OrderStatus status) {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.getDatabaseValue());
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting orders by status: " + status, exception);
        }
    }

    /**
     * Sums the total amount of orders by status.
     *
     * @param status the order status to sum
     * @return the sum of total amounts for orders with the specified status
     * @throws DatabaseException if a database error occurs
     */
    public BigDecimal sumTotalAmountByStatus(OrderStatus status) {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.getDatabaseValue());
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getBigDecimal(1);
            }
            return BigDecimal.ZERO;
        } catch (SQLException exception) {
            throw new DatabaseException("Error summing order amounts by status: " + status, exception);
        }
    }

    /**
     * Finds the most recent orders with customer information.
     *
     * @param limit the maximum number of orders to return
     * @return a list of recent orders with customer info
     * @throws DatabaseException if a database error occurs
     */
    public List<Order> findRecent(int limit) {
        String sql = "SELECT o.id, o.user_id, o.order_number, o.status, o.total_amount, " +
                     "o.shipping_address, o.shipping_phone, o.notes, o.approved_at, o.approved_by, " +
                     "o.created_at, o.updated_at, u.name AS customer_name, u.email AS customer_email " +
                     "FROM orders o " +
                     "LEFT JOIN users u ON o.user_id = u.id " +
                     "ORDER BY o.created_at DESC " +
                     "LIMIT ?";
        
        List<Order> orders = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                orders.add(mapResultSetToOrder(resultSet));
            }
            return orders;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding recent orders", exception);
        }
    }

    /**
     * Counts orders with pending payment status.
     *
     * @return the count of orders with pending payments
     * @throws DatabaseException if a database error occurs
     */
    public long countPendingPayments() {
        String sql = "SELECT COUNT(*) FROM payments WHERE status = 'pending'";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting pending payments", exception);
        }
    }

    /**
     * Maps a ResultSet row to an Order object.
     *
     * @param resultSet the ResultSet positioned at the current row
     * @return the mapped Order object
     * @throws SQLException if a database error occurs
     */
    private Order mapResultSetToOrder(ResultSet resultSet) throws SQLException {
        Order order = new Order();
        order.setId(resultSet.getLong("id"));
        order.setUserId(resultSet.getLong("user_id"));
        order.setOrderNumber(resultSet.getString("order_number"));
        order.setStatus(OrderStatus.fromString(resultSet.getString("status")));
        order.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        order.setShippingAddress(resultSet.getString("shipping_address"));
        order.setShippingPhone(resultSet.getString("shipping_phone"));
        order.setNotes(resultSet.getString("notes"));
        
        Timestamp approvedAt = resultSet.getTimestamp("approved_at");
        if (approvedAt != null) {
            order.setApprovedAt(approvedAt.toLocalDateTime());
        }
        
        long approvedBy = resultSet.getLong("approved_by");
        order.setApprovedBy(resultSet.wasNull() ? null : approvedBy);
        
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            order.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            order.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        // Transient fields from JOIN
        try {
            order.setCustomerName(resultSet.getString("customer_name"));
            order.setCustomerEmail(resultSet.getString("customer_email"));
        } catch (SQLException ignored) {
            // These columns may not be present in all queries
        }
        
        return order;
    }

    /**
     * Finds sales report data grouped by the specified period.
     * Only includes delivered orders for accurate revenue calculation.
     *
     * @param startDate the start date of the report period
     * @param endDate   the end date of the report period (exclusive)
     * @param groupBy   the grouping type: "day", "week", or "month"
     * @return a list of sales report responses
     * @throws DatabaseException if a database error occurs
     */
    public List<SalesReportResponse> findSalesReportByDateRange(LocalDate startDate, 
                                                                  LocalDate endDate, 
                                                                  String groupBy) {
        String dateGroupExpression = getDateGroupExpression(groupBy);
        String sql = "SELECT " + dateGroupExpression + " AS period_label, " +
                     "COALESCE(SUM(total_amount), 0) AS total_revenue, " +
                     "COUNT(*) AS transaction_count " +
                     "FROM orders " +
                     "WHERE status = 'delivered' " +
                     "AND created_at >= ? AND created_at < ? " +
                     "GROUP BY period_label " +
                     "ORDER BY period_label";

        List<SalesReportResponse> salesReports = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
            statement.setTimestamp(2, Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                BigDecimal totalRevenue = resultSet.getBigDecimal("total_revenue");
                long transactionCount = resultSet.getLong("transaction_count");
                BigDecimal averageOrderValue = transactionCount > 0 
                    ? totalRevenue.divide(BigDecimal.valueOf(transactionCount), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

                SalesReportResponse report = new SalesReportResponse(
                    resultSet.getString("period_label"),
                    totalRevenue,
                    transactionCount,
                    averageOrderValue
                );
                salesReports.add(report);
            }
            return salesReports;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding sales report by date range", exception);
        }
    }

    /**
     * Gets the SQL date grouping expression based on the groupBy parameter.
     *
     * @param groupBy the grouping type
     * @return the SQL expression for date grouping
     */
    private String getDateGroupExpression(String groupBy) {
        return switch (groupBy.toLowerCase()) {
            case "week" -> "DATE_FORMAT(created_at, '%Y-W%u')";
            case "month" -> "DATE_FORMAT(created_at, '%Y-%m')";
            default -> "DATE(created_at)";
        };
    }

    /**
     * Gets the order status summary for a date range.
     *
     * @param startDate the start date of the report period
     * @param endDate   the end date of the report period
     * @return a map of status to status summary
     * @throws DatabaseException if a database error occurs
     */
    public Map<String, OrderReportResponse.StatusSummary> getOrderStatusSummary(LocalDate startDate, 
                                                                                  LocalDate endDate) {
        String sql = "SELECT status, COUNT(*) AS count, " +
                     "COALESCE(SUM(total_amount), 0) AS total_amount " +
                     "FROM orders " +
                     "WHERE created_at >= ? AND created_at < ? " +
                     "GROUP BY status";

        Map<String, OrderReportResponse.StatusSummary> statusSummary = new LinkedHashMap<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
            statement.setTimestamp(2, Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                String status = resultSet.getString("status");
                OrderReportResponse.StatusSummary summary = new OrderReportResponse.StatusSummary(
                    resultSet.getLong("count"),
                    resultSet.getBigDecimal("total_amount")
                );
                statusSummary.put(status, summary);
            }
            return statusSummary;
        } catch (SQLException exception) {
            throw new DatabaseException("Error getting order status summary", exception);
        }
    }

    /**
     * Gets the payment method summary for a date range.
     *
     * @param startDate the start date of the report period
     * @param endDate   the end date of the report period
     * @return a map of payment method to payment summary
     * @throws DatabaseException if a database error occurs
     */
    public Map<String, OrderReportResponse.PaymentSummary> getPaymentMethodSummary(LocalDate startDate, 
                                                                                     LocalDate endDate) {
        String sql = "SELECT p.payment_method, COUNT(*) AS count, " +
                     "COALESCE(SUM(p.amount), 0) AS total_amount " +
                     "FROM payments p " +
                     "JOIN orders o ON p.order_id = o.id " +
                     "WHERE o.created_at >= ? AND o.created_at < ? " +
                     "GROUP BY p.payment_method";

        Map<String, OrderReportResponse.PaymentSummary> paymentSummary = new LinkedHashMap<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
            statement.setTimestamp(2, Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                String method = resultSet.getString("payment_method");
                OrderReportResponse.PaymentSummary summary = new OrderReportResponse.PaymentSummary(
                    resultSet.getLong("count"),
                    resultSet.getBigDecimal("total_amount")
                );
                paymentSummary.put(method, summary);
            }
            return paymentSummary;
        } catch (SQLException exception) {
            throw new DatabaseException("Error getting payment method summary", exception);
        }
    }

    /**
     * Gets the total orders and revenue for a date range.
     *
     * @param startDate the start date of the report period
     * @param endDate   the end date of the report period
     * @return an array with [totalOrders, totalRevenue]
     * @throws DatabaseException if a database error occurs
     */
    public Object[] getTotalOrdersAndRevenue(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT COUNT(*) AS total_orders, " +
                     "COALESCE(SUM(total_amount), 0) AS total_revenue " +
                     "FROM orders " +
                     "WHERE created_at >= ? AND created_at < ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
            statement.setTimestamp(2, Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return new Object[]{
                    resultSet.getLong("total_orders"),
                    resultSet.getBigDecimal("total_revenue")
                };
            }
            return new Object[]{0L, BigDecimal.ZERO};
        } catch (SQLException exception) {
            throw new DatabaseException("Error getting total orders and revenue", exception);
        }
    }

    // ==================== ORDER MANAGEMENT METHODS ====================

    /**
     * Finds an order by its ID with user details.
     *
     * @param id the order ID
     * @return an Optional containing the order if found
     * @throws DatabaseException if a database error occurs
     */
    public java.util.Optional<Order> findById(Long id) {
        String sql = "SELECT o.id, o.user_id, o.order_number, o.status, o.total_amount, " +
                     "o.shipping_address, o.shipping_phone, o.notes, o.approved_at, o.approved_by, " +
                     "o.created_at, o.updated_at, u.name AS customer_name, u.email AS customer_email " +
                     "FROM orders o " +
                     "LEFT JOIN users u ON o.user_id = u.id " +
                     "WHERE o.id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return java.util.Optional.of(mapResultSetToOrder(resultSet));
            }
            return java.util.Optional.empty();
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding order by id: " + id, exception);
        }
    }

    /**
     * Finds an order by its order number.
     *
     * @param orderNumber the order number
     * @return an Optional containing the order if found
     * @throws DatabaseException if a database error occurs
     */
    public java.util.Optional<Order> findByOrderNumber(String orderNumber) {
        String sql = "SELECT o.id, o.user_id, o.order_number, o.status, o.total_amount, " +
                     "o.shipping_address, o.shipping_phone, o.notes, o.approved_at, o.approved_by, " +
                     "o.created_at, o.updated_at, u.name AS customer_name, u.email AS customer_email " +
                     "FROM orders o " +
                     "LEFT JOIN users u ON o.user_id = u.id " +
                     "WHERE o.order_number = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, orderNumber);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return java.util.Optional.of(mapResultSetToOrder(resultSet));
            }
            return java.util.Optional.empty();
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding order by order number: " + orderNumber, exception);
        }
    }

    /**
     * Finds all orders with optional filters and pagination.
     *
     * @param page    the page number (0-indexed)
     * @param size    the page size
     * @param status  optional status filter
     * @param userId  optional user ID filter
     * @param search  optional search term for order number
     * @return a list of orders matching the criteria
     * @throws DatabaseException if a database error occurs
     */
    public List<Order> findAll(int page, int size, OrderStatus status, Long userId, String search) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append("SELECT o.id, o.user_id, o.order_number, o.status, o.total_amount, ");
        sqlBuilder.append("o.shipping_address, o.shipping_phone, o.notes, o.approved_at, o.approved_by, ");
        sqlBuilder.append("o.created_at, o.updated_at, u.name AS customer_name, u.email AS customer_email ");
        sqlBuilder.append("FROM orders o ");
        sqlBuilder.append("LEFT JOIN users u ON o.user_id = u.id ");
        sqlBuilder.append("WHERE 1=1 ");

        if (status != null) {
            sqlBuilder.append("AND o.status = ? ");
        }
        if (userId != null) {
            sqlBuilder.append("AND o.user_id = ? ");
        }
        if (search != null && !search.isBlank()) {
            sqlBuilder.append("AND o.order_number LIKE ? ");
        }
        sqlBuilder.append("ORDER BY o.created_at DESC ");
        sqlBuilder.append("LIMIT ? OFFSET ?");

        List<Order> orders = new ArrayList<>();
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlBuilder.toString())) {
            int paramIndex = 1;
            if (status != null) {
                statement.setString(paramIndex++, status.getDatabaseValue());
            }
            if (userId != null) {
                statement.setLong(paramIndex++, userId);
            }
            if (search != null && !search.isBlank()) {
                statement.setString(paramIndex++, "%" + search + "%");
            }
            statement.setInt(paramIndex++, size);
            statement.setInt(paramIndex, page * size);

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                orders.add(mapResultSetToOrder(resultSet));
            }
            return orders;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding all orders with filters", exception);
        }
    }

    /**
     * Counts all orders with optional filters.
     *
     * @param status optional status filter
     * @param userId optional user ID filter
     * @param search optional search term for order number
     * @return the count of orders matching the criteria
     * @throws DatabaseException if a database error occurs
     */
    public long count(OrderStatus status, Long userId, String search) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append("SELECT COUNT(*) FROM orders WHERE 1=1 ");

        if (status != null) {
            sqlBuilder.append("AND status = ? ");
        }
        if (userId != null) {
            sqlBuilder.append("AND user_id = ? ");
        }
        if (search != null && !search.isBlank()) {
            sqlBuilder.append("AND order_number LIKE ? ");
        }

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlBuilder.toString())) {
            int paramIndex = 1;
            if (status != null) {
                statement.setString(paramIndex++, status.getDatabaseValue());
            }
            if (userId != null) {
                statement.setLong(paramIndex++, userId);
            }
            if (search != null && !search.isBlank()) {
                statement.setString(paramIndex, "%" + search + "%");
            }

            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Error counting orders with filters", exception);
        }
    }

    /**
     * Updates an existing order.
     *
     * @param order the order to update
     * @return the updated order
     * @throws DatabaseException if a database error occurs
     */
    public Order update(Order order) {
        String sql = "UPDATE orders SET status = ?, approved_at = ?, approved_by = ?, " +
                     "updated_at = ? WHERE id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, order.getStatus().getDatabaseValue());
            if (order.getApprovedAt() != null) {
                statement.setTimestamp(2, Timestamp.valueOf(order.getApprovedAt()));
            } else {
                statement.setNull(2, Types.TIMESTAMP);
            }
            if (order.getApprovedBy() != null) {
                statement.setLong(3, order.getApprovedBy());
            } else {
                statement.setNull(3, Types.BIGINT);
            }
            statement.setTimestamp(4, Timestamp.valueOf(java.time.LocalDateTime.now()));
            statement.setLong(5, order.getId());

            statement.executeUpdate();
            order.setUpdatedAt(java.time.LocalDateTime.now());
            return order;
        } catch (SQLException exception) {
            throw new DatabaseException("Error updating order: " + order.getId(), exception);
        }
    }

    /**
     * Counts the number of items for a given order.
     *
     * @param orderId the order ID
     * @return the count of items in the order
     * @throws DatabaseException if a database error occurs
     */
    public int countItemsByOrderId(Long orderId) {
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
            throw new DatabaseException("Error counting items for order: " + orderId, exception);
        }
    }

    /**
     * Gets the name of the user who approved the order.
     *
     * @param userId the user ID who approved
     * @return the user's name or null if not found
     * @throws DatabaseException if a database error occurs
     */
    public String findApproverName(Long userId) {
        if (userId == null) {
            return null;
        }
        String sql = "SELECT name FROM users WHERE id = ?";
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getString("name");
            }
            return null;
        } catch (SQLException exception) {
            throw new DatabaseException("Error finding approver name for user: " + userId, exception);
        }
    }

    /**
     * Saves a new order to the database.
     *
     * @param order the order to save
     * @return the saved order with generated ID
     * @throws DatabaseException if a database error occurs
     */
    public Order save(Order order) {
        String sql = "INSERT INTO orders (user_id, order_number, status, total_amount, " +
                     "shipping_address, shipping_phone, notes, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, order.getUserId());
            statement.setString(2, order.getOrderNumber());
            statement.setString(3, order.getStatus().getDatabaseValue());
            statement.setBigDecimal(4, order.getTotalAmount());
            statement.setString(5, order.getShippingAddress());
            statement.setString(6, order.getShippingPhone());
            statement.setString(7, order.getNotes());
            statement.setTimestamp(8, Timestamp.valueOf(order.getCreatedAt()));
            statement.setTimestamp(9, Timestamp.valueOf(order.getUpdatedAt()));

            statement.executeUpdate();

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next()) {
                order.setId(generatedKeys.getLong(1));
            }

            return order;
        } catch (SQLException exception) {
            throw new DatabaseException("Error saving order", exception);
        }
    }

    /**
     * Finds all orders for a specific user.
     *
     * @param userId the user ID
     * @return a list of orders belonging to the user
     * @throws DatabaseException if a database error occurs
     */
    public List<Order> findByUserId(Long userId) {
        return findAll(0, 1000, null, userId, null);
    }
}

