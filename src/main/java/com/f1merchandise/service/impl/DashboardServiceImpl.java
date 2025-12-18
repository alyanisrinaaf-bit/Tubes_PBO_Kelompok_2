package com.f1merchandise.service.impl;

import com.f1merchandise.dto.response.DashboardStatsResponse;
import com.f1merchandise.dto.response.RecentOrderResponse;
import com.f1merchandise.dto.response.TopProductResponse;
import com.f1merchandise.enums.OrderStatus;
import com.f1merchandise.enums.UserRole;
import com.f1merchandise.model.Order;
import com.f1merchandise.model.OrderItem;
import com.f1merchandise.repository.CategoryRepository;
import com.f1merchandise.repository.OrderItemRepository;
import com.f1merchandise.repository.OrderRepository;
import com.f1merchandise.repository.ProductRepository;
import com.f1merchandise.repository.TeamRepository;
import com.f1merchandise.repository.UserRepository;
import com.f1merchandise.service.DashboardService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of DashboardService.
 * Aggregates data from multiple repositories to provide dashboard statistics.
 */
public class DashboardServiceImpl implements DashboardService {

    private static final int LOW_STOCK_THRESHOLD = 10;

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final TeamRepository teamRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    /**
     * Constructs a new DashboardServiceImpl with all required repositories.
     *
     * @param userRepository      the user repository
     * @param productRepository   the product repository
     * @param teamRepository      the team repository
     * @param categoryRepository  the category repository
     * @param orderRepository     the order repository
     * @param orderItemRepository the order item repository
     */
    public DashboardServiceImpl(UserRepository userRepository,
                                 ProductRepository productRepository,
                                 TeamRepository teamRepository,
                                 CategoryRepository categoryRepository,
                                 OrderRepository orderRepository,
                                 OrderItemRepository orderItemRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.teamRepository = teamRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DashboardStatsResponse getStats() {
        DashboardStatsResponse stats = new DashboardStatsResponse();

        // User statistics
        long totalAdmins = userRepository.countByRole(UserRole.ADMIN);
        long totalCustomers = userRepository.countByRole(UserRole.CUSTOMER);
        stats.setTotalAdmins(totalAdmins);
        stats.setTotalCustomers(totalCustomers);
        stats.setTotalUsers(totalAdmins + totalCustomers);

        // Product statistics
        long activeProducts = productRepository.countByIsActive(true);
        long inactiveProducts = productRepository.countByIsActive(false);
        stats.setActiveProducts(activeProducts);
        stats.setInactiveProducts(inactiveProducts);
        stats.setTotalProducts(activeProducts + inactiveProducts);
        stats.setLowStockProducts(productRepository.countLowStock(LOW_STOCK_THRESHOLD));

        // Team and Category statistics
        stats.setTotalTeams(teamRepository.count());
        stats.setTotalCategories(categoryRepository.count());

        // Order statistics by status
        stats.setTotalOrders(orderRepository.countAll());
        stats.setPendingOrders(orderRepository.countByStatus(OrderStatus.PENDING));
        stats.setApprovedOrders(orderRepository.countByStatus(OrderStatus.APPROVED));
        stats.setProcessingOrders(orderRepository.countByStatus(OrderStatus.PROCESSING));
        stats.setShippedOrders(orderRepository.countByStatus(OrderStatus.SHIPPED));
        stats.setDeliveredOrders(orderRepository.countByStatus(OrderStatus.DELIVERED));
        stats.setCancelledOrders(orderRepository.countByStatus(OrderStatus.CANCELLED));

        // Financial statistics - revenue from delivered orders only
        stats.setTotalRevenue(orderRepository.sumTotalAmountByStatus(OrderStatus.DELIVERED));
        stats.setPendingPaymentsCount(orderRepository.countPendingPayments());

        return stats;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RecentOrderResponse> getRecentOrders(int limit) {
        List<Order> orders = orderRepository.findRecent(limit);
        return orders.stream()
                .map(this::mapToRecentOrderResponse)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TopProductResponse> getTopProducts(int limit) {
        List<OrderItem> topItems = orderItemRepository.findTopProducts(limit);
        return topItems.stream()
                .map(this::mapToTopProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Maps an Order entity to a RecentOrderResponse DTO.
     *
     * @param order the Order entity
     * @return the RecentOrderResponse DTO
     */
    private RecentOrderResponse mapToRecentOrderResponse(Order order) {
        RecentOrderResponse response = new RecentOrderResponse();
        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setCustomerName(order.getCustomerName());
        response.setCustomerEmail(order.getCustomerEmail());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus().getDatabaseValue());
        response.setCreatedAt(order.getCreatedAt());
        return response;
    }

    /**
     * Maps an OrderItem entity to a TopProductResponse DTO.
     *
     * @param item the OrderItem entity with aggregated data
     * @return the TopProductResponse DTO
     */
    private TopProductResponse mapToTopProductResponse(OrderItem item) {
        TopProductResponse response = new TopProductResponse();
        response.setProductId(item.getProductId());
        response.setProductName(item.getProductName());
        response.setProductImage(item.getProductImage());
        response.setTotalQuantitySold(item.getTotalQuantitySold());
        response.setTotalRevenue(item.getTotalRevenue());
        return response;
    }
}
