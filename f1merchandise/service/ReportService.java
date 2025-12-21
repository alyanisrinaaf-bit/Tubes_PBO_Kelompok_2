package com.f1merchandise.service;

import com.f1merchandise.dto.response.OrderReportResponse;
import com.f1merchandise.dto.response.ProductReportResponse;
import com.f1merchandise.dto.response.SalesReportResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for report operations.
 * Provides methods for generating sales, product, and order reports.
 */
public interface ReportService {

    /**
     * Gets the sales report for a date range grouped by period.
     *
     * @param startDate the start date of the report period
     * @param endDate   the end date of the report period
     * @param groupBy   the grouping type: "day", "week", or "month"
     * @return a list of sales report responses grouped by the specified period
     */
    List<SalesReportResponse> getSalesReport(LocalDate startDate, LocalDate endDate, String groupBy);

    /**
     * Gets the product performance report for a date range.
     *
     * @param startDate the start date of the report period
     * @param endDate   the end date of the report period
     * @return a list of product report responses with sales data
     */
    List<ProductReportResponse> getProductReport(LocalDate startDate, LocalDate endDate);

    /**
     * Gets the order summary report for a date range.
     *
     * @param startDate the start date of the report period
     * @param endDate   the end date of the report period
     * @return the order report response with status and payment breakdowns
     */
    OrderReportResponse getOrderReport(LocalDate startDate, LocalDate endDate);
}
