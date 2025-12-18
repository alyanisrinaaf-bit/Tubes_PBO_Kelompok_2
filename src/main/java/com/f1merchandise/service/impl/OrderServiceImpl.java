package com.f1merchandise.service.impl;

import com.f1merchandise.dto.request.UpdateOrderStatusRequest;
import com.f1merchandise.dto.response.OrderItemResponse;
import com.f1merchandise.dto.response.OrderResponse;
import com.f1merchandise.dto.response.PaginatedResponse;
import com.f1merchandise.enums.OrderStatus;
import com.f1merchandise.exception.ResourceNotFoundException;
import com.f1merchandise.exception.ValidationException;
import com.f1merchandise.model.Order;
import com.f1merchandise.model.OrderItem;
import com.f1merchandise.repository.OrderItemRepository;
import com.f1merchandise.repository.OrderRepository;
import com.f1merchandise.service.OrderService;
import com.f1merchandise.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementation of the OrderService interface.
 * Handles business logic for order management operations.
 */
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    /**
     * Valid status transitions map.
     * Each status maps to the set of statuses it can transition to.
     */
    private static final java.util.Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = java.util.Map.of(
        OrderStatus.PENDING, Set.of(OrderStatus.APPROVED, OrderStatus.CANCELLED),
        OrderStatus.APPROVED, Set.of(OrderStatus.PROCESSING, OrderStatus.CANCELLED),
        OrderStatus.PROCESSING, Set.of(OrderStatus.SHIPPED),
        OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED),
        OrderStatus.DELIVERED, Set.of(),
        OrderStatus.CANCELLED, Set.of()
    );

    /**
     * Constructs a new OrderServiceImpl with the given repositories.
     *
     * @param orderRepository     the order repository for data access
     * @param orderItemRepository the order item repository for data access
     */
    public OrderServiceImpl(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderResponse findById(Long id) {
        ValidationUtil.validatePositive(id, "Order ID");

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        // Get order items
        List<OrderItem> items = orderItemRepository.findByOrderId(id);

        return mapToOrderResponse(order, items);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaginatedResponse<OrderResponse> findAll(int page, int size, String statusStr, Long userId, String search) {
        // Validate pagination parameters
        if (page < 0) {
            page = 0;
        }
        if (size <= 0 || size > 100) {
            size = 10;
        }

        // Parse status if provided
        OrderStatus status = null;
        if (statusStr != null && !statusStr.isBlank()) {
            try {
                status = OrderStatus.fromString(statusStr);
            } catch (IllegalArgumentException exception) {
                throw new ValidationException("Invalid order status: " + statusStr);
            }
        }

        // Get orders with filters
        List<Order> orders = orderRepository.findAll(page, size, status, userId, search);

        // Get total count
        long totalElements = orderRepository.count(status, userId, search);

        // Map to response DTOs without items (for list view)
        List<OrderResponse> orderResponses = orders.stream()
                .map(order -> mapToOrderResponseWithoutItems(order))
                .collect(Collectors.toList());

        return new PaginatedResponse<>(orderResponses, page, size, totalElements);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderResponse approve(Long id, Long approvedBy) {
        ValidationUtil.validatePositive(id, "Order ID");
        ValidationUtil.validatePositive(approvedBy, "Approved By User ID");

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        // Validate current status is PENDING
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ValidationException("Cannot approve order. Current status is '" + 
                    order.getStatus().getDatabaseValue() + "'. Only PENDING orders can be approved.");
        }

        // Update order
        order.setStatus(OrderStatus.APPROVED);
        order.setApprovedAt(LocalDateTime.now());
        order.setApprovedBy(approvedBy);

        Order updatedOrder = orderRepository.update(order);

        // Get order items
        List<OrderItem> items = orderItemRepository.findByOrderId(id);

        return mapToOrderResponse(updatedOrder, items);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderResponse reject(Long id) {
        ValidationUtil.validatePositive(id, "Order ID");

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        // Validate current status allows rejection
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.APPROVED) {
            throw new ValidationException("Cannot reject order. Current status is '" + 
                    order.getStatus().getDatabaseValue() + "'. Only PENDING or APPROVED orders can be rejected.");
        }

        // Update order
        order.setStatus(OrderStatus.CANCELLED);

        Order updatedOrder = orderRepository.update(order);

        // Get order items
        List<OrderItem> items = orderItemRepository.findByOrderId(id);

        return mapToOrderResponse(updatedOrder, items);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request) {
        ValidationUtil.validatePositive(id, "Order ID");
        ValidationUtil.validateNotBlank(request.getStatus(), "Status");

        // Parse new status
        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.fromString(request.getStatus());
        } catch (IllegalArgumentException exception) {
            throw new ValidationException("Invalid order status: " + request.getStatus());
        }

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        OrderStatus currentStatus = order.getStatus();

        // Validate status transition
        if (!isValidTransition(currentStatus, newStatus)) {
            throw new ValidationException("Invalid status transition from '" + 
                    currentStatus.getDatabaseValue() + "' to '" + newStatus.getDatabaseValue() + "'. " +
                    getValidTransitionsMessage(currentStatus));
        }

        // Update order
        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.update(order);

        // Get order items
        List<OrderItem> items = orderItemRepository.findByOrderId(id);

        return mapToOrderResponse(updatedOrder, items);
    }

    /**
     * Checks if a status transition is valid.
     *
     * @param from the current status
     * @param to   the target status
     * @return true if the transition is valid
     */
    private boolean isValidTransition(OrderStatus from, OrderStatus to) {
        Set<OrderStatus> allowedTransitions = VALID_TRANSITIONS.get(from);
        return allowedTransitions != null && allowedTransitions.contains(to);
    }

    /**
     * Gets a message describing valid transitions from a status.
     *
     * @param status the current status
     * @return a message describing valid transitions
     */
    private String getValidTransitionsMessage(OrderStatus status) {
        Set<OrderStatus> allowedTransitions = VALID_TRANSITIONS.get(status);
        if (allowedTransitions == null || allowedTransitions.isEmpty()) {
            return "No transitions are allowed from '" + status.getDatabaseValue() + "'.";
        }
        String transitions = allowedTransitions.stream()
                .map(OrderStatus::getDatabaseValue)
                .collect(Collectors.joining(", "));
        return "Allowed transitions from '" + status.getDatabaseValue() + "': " + transitions + ".";
    }

    /**
     * Maps an Order entity to an OrderResponse DTO with items.
     *
     * @param order the Order entity
     * @param items the list of OrderItem entities
     * @return the OrderResponse DTO
     */
    private OrderResponse mapToOrderResponse(Order order, List<OrderItem> items) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setStatus(order.getStatus().getDatabaseValue());
        response.setTotalAmount(order.getTotalAmount());
        response.setShippingAddress(order.getShippingAddress());
        response.setShippingPhone(order.getShippingPhone());
        response.setNotes(order.getNotes());
        response.setApprovedAt(order.getApprovedAt());
        response.setApprovedByName(orderRepository.findApproverName(order.getApprovedBy()));
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setCustomerId(order.getUserId());
        response.setCustomerName(order.getCustomerName());
        response.setCustomerEmail(order.getCustomerEmail());

        // Map items
        List<OrderItemResponse> itemResponses = items.stream()
                .map(this::mapToOrderItemResponse)
                .collect(Collectors.toList());
        response.setItems(itemResponses);
        response.setItemCount(itemResponses.size());

        return response;
    }

    /**
     * Maps an Order entity to an OrderResponse DTO without items (for list view).
     *
     * @param order the Order entity
     * @return the OrderResponse DTO
     */
    private OrderResponse mapToOrderResponseWithoutItems(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setStatus(order.getStatus().getDatabaseValue());
        response.setTotalAmount(order.getTotalAmount());
        response.setShippingAddress(order.getShippingAddress());
        response.setShippingPhone(order.getShippingPhone());
        response.setNotes(order.getNotes());
        response.setApprovedAt(order.getApprovedAt());
        response.setApprovedByName(orderRepository.findApproverName(order.getApprovedBy()));
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setCustomerId(order.getUserId());
        response.setCustomerName(order.getCustomerName());
        response.setCustomerEmail(order.getCustomerEmail());

        // Get item count instead of full items
        response.setItemCount(orderRepository.countItemsByOrderId(order.getId()));

        return response;
    }

    /**
     * Maps an OrderItem entity to an OrderItemResponse DTO.
     *
     * @param item the OrderItem entity
     * @return the OrderItemResponse DTO
     */
    private OrderItemResponse mapToOrderItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getProductPrice(),
                item.getProductImage(),
                item.getQuantity(),
                item.getSubtotal()
        );
    }
}
