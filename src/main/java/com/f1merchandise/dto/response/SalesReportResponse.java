package com.f1merchandise.dto.response;

import java.math.BigDecimal;

/**
 * Data Transfer Object for sales report response.
 * Contains aggregated sales data for a specific period (day/week/month).
 */
public class SalesReportResponse {

    private String periodLabel;
    private BigDecimal totalRevenue;
    private Long transactionCount;
    private BigDecimal averageOrderValue;

    /**
     * Default constructor.
     */
    public SalesReportResponse() {
    }

    /**
     * Constructs a SalesReportResponse with all fields.
     *
     * @param periodLabel       the label for the period (date, week, or month)
     * @param totalRevenue      the total revenue for the period
     * @param transactionCount  the number of transactions in the period
     * @param averageOrderValue the average order value for the period
     */
    public SalesReportResponse(String periodLabel, BigDecimal totalRevenue, 
                                Long transactionCount, BigDecimal averageOrderValue) {
        this.periodLabel = periodLabel;
        this.totalRevenue = totalRevenue;
        this.transactionCount = transactionCount;
        this.averageOrderValue = averageOrderValue;
    }

    /**
     * Gets the period label.
     *
     * @return the period label
     */
    public String getPeriodLabel() {
        return periodLabel;
    }

    /**
     * Sets the period label.
     *
     * @param periodLabel the period label
     */
    public void setPeriodLabel(String periodLabel) {
        this.periodLabel = periodLabel;
    }

    /**
     * Gets the total revenue.
     *
     * @return the total revenue
     */
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    /**
     * Sets the total revenue.
     *
     * @param totalRevenue the total revenue
     */
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    /**
     * Gets the transaction count.
     *
     * @return the transaction count
     */
    public Long getTransactionCount() {
        return transactionCount;
    }

    /**
     * Sets the transaction count.
     *
     * @param transactionCount the transaction count
     */
    public void setTransactionCount(Long transactionCount) {
        this.transactionCount = transactionCount;
    }

    /**
     * Gets the average order value.
     *
     * @return the average order value
     */
    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }

    /**
     * Sets the average order value.
     *
     * @param averageOrderValue the average order value
     */
    public void setAverageOrderValue(BigDecimal averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
    }
}
