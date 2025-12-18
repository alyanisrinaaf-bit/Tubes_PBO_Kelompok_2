package com.f1merchandise.service.impl;

import com.f1merchandise.dto.response.OrderReportResponse;
import com.f1merchandise.dto.response.ProductReportResponse;
import com.f1merchandise.dto.response.SalesReportResponse;
import com.f1merchandise.repository.OrderItemRepository;
import com.f1merchandise.repository.OrderRepository;
import com.f1merchandise.service.ReportService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Implementation of ReportService.
 * Provides report generation logic using order and order item repositories.
 */
public class ReportServiceImpl implements ReportService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    /**
     * Constructs a new ReportServiceImpl with the required repositories.
     *
     * @param orderRepository     the order repository
     * @param orderItemRepository the order item repository
     */
    public ReportServiceImpl(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<SalesReportResponse> getSalesReport(LocalDate startDate, LocalDate endDate, String groupBy) {
        String normalizedGroupBy = normalizeGroupBy(groupBy);
        return orderRepository.findSalesReportByDateRange(startDate, endDate, normalizedGroupBy);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ProductReportResponse> getProductReport(LocalDate startDate, LocalDate endDate) {
        return orderItemRepository.findProductReportByDateRange(startDate, endDate);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderReportResponse getOrderReport(LocalDate startDate, LocalDate endDate) {
        OrderReportResponse response = new OrderReportResponse();

        // Get total orders and revenue
        Object[] totals = orderRepository.getTotalOrdersAndRevenue(startDate, endDate);
        response.setTotalOrders((Long) totals[0]);
        response.setTotalRevenue((BigDecimal) totals[1]);

        // Get status breakdown
        Map<String, OrderReportResponse.StatusSummary> statusBreakdown = 
            orderRepository.getOrderStatusSummary(startDate, endDate);
        response.setStatusBreakdown(statusBreakdown);

        // Get payment method breakdown
        Map<String, OrderReportResponse.PaymentSummary> paymentBreakdown = 
            orderRepository.getPaymentMethodSummary(startDate, endDate);
        response.setPaymentMethodBreakdown(paymentBreakdown);

        return response;
    }

    /**
     * Normalizes the groupBy parameter to a valid value.
     *
     * @param groupBy the input groupBy parameter
     * @return the normalized groupBy value (day, week, or month)
     */
    private String normalizeGroupBy(String groupBy) {
        if (groupBy == null || groupBy.isEmpty()) {
            return "day";
        }
        String normalized = groupBy.toLowerCase().trim();
        return switch (normalized) {
            case "week", "month" -> normalized;
            default -> "day";
        };
    }
}
