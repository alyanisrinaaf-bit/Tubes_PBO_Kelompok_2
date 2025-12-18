package com.f1merchandise.repository;

import com.f1merchandise.util.DatabaseConnection;
import com.f1merchandise.enums.PaymentMethod;
import com.f1merchandise.enums.PaymentStatus;
import com.f1merchandise.exception.DatabaseException;
import com.f1merchandise.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository class for Payment entity database operations.
 * Provides CRUD operations and query methods for payments.
 */
public class PaymentRepository {

    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new PaymentRepository with the given database connection.
     *
     * @param databaseConnection the database connection instance
     */
    public PaymentRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Finds a payment by its ID with order and customer info.
     *
     * @param id the payment ID
     * @return an Optional containing the payment if found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<Payment> findById(Long id) {
        String sql = """
            SELECT p.*, o.order_number, o.total_amount as order_total_amount,
                   o.user_id as customer_id, u.name as customer_name, u.email as customer_email
            FROM payments p
            INNER JOIN orders o ON p.order_id = o.id
            INNER JOIN users u ON o.user_id = u.id
            WHERE p.id = ?
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(mapResultSetToPayment(resultSet));
            }
            return Optional.empty();

        } catch (SQLException exception) {
            throw new DatabaseException("Error finding payment by id: " + id, exception);
        }
    }

    /**
     * Finds a payment by order ID.
     *
     * @param orderId the order ID
     * @return an Optional containing the payment if found
     * @throws DatabaseException if a database error occurs
     */
    public Optional<Payment> findByOrderId(Long orderId) {
        String sql = """
            SELECT p.*, o.order_number, o.total_amount as order_total_amount,
                   o.user_id as customer_id, u.name as customer_name, u.email as customer_email
            FROM payments p
            INNER JOIN orders o ON p.order_id = o.id
            INNER JOIN users u ON o.user_id = u.id
            WHERE p.order_id = ?
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, orderId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(mapResultSetToPayment(resultSet));
            }
            return Optional.empty();

        } catch (SQLException exception) {
            throw new DatabaseException("Error finding payment by order id: " + orderId, exception);
        }
    }

    /**
     * Finds all payments with optional filters and pagination.
     *
     * @param page   the page number (0-indexed)
     * @param size   the page size
     * @param status optional status filter
     * @param method optional payment method filter
     * @param search optional search term for order number
     * @return a list of payments
     * @throws DatabaseException if a database error occurs
     */
    public List<Payment> findAll(int page, int size, PaymentStatus status, PaymentMethod method, String search) {
        StringBuilder sql = new StringBuilder("""
            SELECT p.*, o.order_number, o.total_amount as order_total_amount,
                   o.user_id as customer_id, u.name as customer_name, u.email as customer_email
            FROM payments p
            INNER JOIN orders o ON p.order_id = o.id
            INNER JOIN users u ON o.user_id = u.id
            WHERE 1=1
            """);

        List<Object> params = new ArrayList<>();

        if (status != null) {
            sql.append(" AND p.status = ?");
            params.add(status.getDatabaseValue());
        }

        if (method != null) {
            sql.append(" AND p.payment_method = ?");
            params.add(method.getDatabaseValue());
        }

        if (search != null && !search.isBlank()) {
            sql.append(" AND o.order_number LIKE ?");
            params.add("%" + search.trim() + "%");
        }

        sql.append(" ORDER BY p.created_at DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add(page * size);

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }

            ResultSet resultSet = statement.executeQuery();
            List<Payment> payments = new ArrayList<>();

            while (resultSet.next()) {
                payments.add(mapResultSetToPayment(resultSet));
            }

            return payments;

        } catch (SQLException exception) {
            throw new DatabaseException("Error finding all payments", exception);
        }
    }

    /**
     * Counts payments with optional filters.
     *
     * @param status optional status filter
     * @param method optional payment method filter
     * @param search optional search term for order number
     * @return the count of payments
     * @throws DatabaseException if a database error occurs
     */
    public long count(PaymentStatus status, PaymentMethod method, String search) {
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*) FROM payments p
            INNER JOIN orders o ON p.order_id = o.id
            WHERE 1=1
            """);

        List<Object> params = new ArrayList<>();

        if (status != null) {
            sql.append(" AND p.status = ?");
            params.add(status.getDatabaseValue());
        }

        if (method != null) {
            sql.append(" AND p.payment_method = ?");
            params.add(method.getDatabaseValue());
        }

        if (search != null && !search.isBlank()) {
            sql.append(" AND o.order_number LIKE ?");
            params.add("%" + search.trim() + "%");
        }

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }

            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0;

        } catch (SQLException exception) {
            throw new DatabaseException("Error counting payments", exception);
        }
    }

    /**
     * Updates a payment in the database.
     *
     * @param payment the payment to update
     * @return the updated payment
     * @throws DatabaseException if a database error occurs
     */
    public Payment update(Payment payment) {
        String sql = """
            UPDATE payments
            SET status = ?, paid_at = ?, verified_at = ?, verified_by = ?, updated_at = ?
            WHERE id = ?
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, payment.getStatus().getDatabaseValue());
            statement.setTimestamp(2, payment.getPaidAt() != null 
                    ? Timestamp.valueOf(payment.getPaidAt()) : null);
            statement.setTimestamp(3, payment.getVerifiedAt() != null 
                    ? Timestamp.valueOf(payment.getVerifiedAt()) : null);
            statement.setObject(4, payment.getVerifiedBy());
            statement.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(6, payment.getId());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new DatabaseException("Payment not found with id: " + payment.getId());
            }

            // Return updated payment
            return findById(payment.getId()).orElse(payment);

        } catch (SQLException exception) {
            throw new DatabaseException("Error updating payment: " + payment.getId(), exception);
        }
    }

    /**
     * Finds the name of the admin who verified a payment.
     *
     * @param verifiedBy the user ID of the verifier
     * @return the name of the verifier, or null if not found
     */
    public String findVerifierName(Long verifiedBy) {
        if (verifiedBy == null) {
            return null;
        }

        String sql = "SELECT name FROM users WHERE id = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, verifiedBy);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getString("name");
            }
            return null;

        } catch (SQLException exception) {
            throw new DatabaseException("Error finding verifier name by id: " + verifiedBy, exception);
        }
    }

    /**
     * Maps a ResultSet row to a Payment object.
     *
     * @param resultSet the ResultSet positioned at the current row
     * @return the mapped Payment object
     * @throws SQLException if a database error occurs
     */
    private Payment mapResultSetToPayment(ResultSet resultSet) throws SQLException {
        Payment payment = new Payment();
        payment.setId(resultSet.getLong("id"));
        payment.setOrderId(resultSet.getLong("order_id"));
        payment.setPaymentMethod(PaymentMethod.fromString(resultSet.getString("payment_method")));
        payment.setAmount(resultSet.getBigDecimal("amount"));
        payment.setStatus(PaymentStatus.fromString(resultSet.getString("status")));
        payment.setPaymentProof(resultSet.getString("payment_proof"));

        Timestamp paidAt = resultSet.getTimestamp("paid_at");
        payment.setPaidAt(paidAt != null ? paidAt.toLocalDateTime() : null);

        Timestamp verifiedAt = resultSet.getTimestamp("verified_at");
        payment.setVerifiedAt(verifiedAt != null ? verifiedAt.toLocalDateTime() : null);

        payment.setVerifiedBy(resultSet.getObject("verified_by", Long.class));

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        payment.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);

        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        payment.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);

        // Joined fields
        payment.setOrderNumber(resultSet.getString("order_number"));
        payment.setOrderTotalAmount(resultSet.getBigDecimal("order_total_amount"));
        payment.setCustomerId(resultSet.getLong("customer_id"));
        payment.setCustomerName(resultSet.getString("customer_name"));
        payment.setCustomerEmail(resultSet.getString("customer_email"));

        return payment;
    }
}
