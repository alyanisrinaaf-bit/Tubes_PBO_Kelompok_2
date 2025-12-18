package com.f1merchandise.service;

import com.f1merchandise.dto.response.DashboardStatsResponse;
import com.f1merchandise.dto.response.RecentOrderResponse;
import com.f1merchandise.dto.response.TopProductResponse;

import java.util.List;

/**
 * Service interface for dashboard operations.
 * Provides methods for retrieving aggregated statistics and data for the admin dashboard.
 */
public interface DashboardService {

    /**
     * Gets the aggregated dashboard statistics.
     *
     * @return the dashboard statistics response
     */
    DashboardStatsResponse getStats();

    /**
     * Gets the most recent orders.
     *
     * @param limit the maximum number of orders to return
     * @return a list of recent order responses
     */
    List<RecentOrderResponse> getRecentOrders(int limit);

    /**
     * Gets the top selling products.
     *
     * @param limit the maximum number of products to return
     * @return a list of top product responses
     */
    List<TopProductResponse> getTopProducts(int limit);
}
