package com.f1merchandise.service;

import com.f1merchandise.dto.request.UpdateOrderStatusRequest;
import com.f1merchandise.dto.response.OrderResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.enums.OrderStatus;

/**
 * Service interface for order management operations.
 */
public interface OrderService {

    /**
     * Finds an order by its ID, including all order items.
     *
     * @param id the order ID
     * @return the order response with items
     */
    OrderResponse findById(Long id);

    /**
     * Finds all orders with optional filters and pagination.
     *
     * @param page    the page number (0-indexed)
     * @param size    the page size
     * @param status  optional status filter (string value)
     * @param userId  optional user ID filter
     * @param search  optional search term for order number
     * @return a paginated response containing orders
     */
    PaginatedResponse<OrderResponse> findAll(int page, int size, String status, Long userId, String search);

    /**
     * Approves a pending order.
     * Sets status to APPROVED and records approval info.
     *
     * @param id         the order ID
     * @param approvedBy the ID of the admin who approved
     * @return the updated order response
     */
    OrderResponse approve(Long id, Long approvedBy);

    /**
     * Rejects/cancels a pending order.
     * Sets status to CANCELLED.
     *
     * @param id the order ID
     * @return the updated order response
     */
    OrderResponse reject(Long id);

    /**
     * Updates the status of an order.
     * Validates that the status transition is valid.
     *
     * @param id      the order ID
     * @param request the update status request
     * @return the updated order response
     */
    OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request);
}
