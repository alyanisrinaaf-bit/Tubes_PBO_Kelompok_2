package com.f1merchandise.dto.response;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Data Transfer Object for order summary report response.
 * Contains breakdown of orders by status and payment method.
 */
public class OrderReportResponse {

    private Long totalOrders;
    private BigDecimal totalRevenue;
    private Map<String, StatusSummary> statusBreakdown;
    private Map<String, PaymentSummary> paymentMethodBreakdown;

    /**
     * Default constructor.
     */
    public OrderReportResponse() {
    }

    /**
     * Gets the total number of orders.
     *
     * @return the total orders
     */
    public Long getTotalOrders() {
        return totalOrders;
    }

    /**
     * Sets the total number of orders.
     *
     * @param totalOrders the total orders
     */
    public void setTotalOrders(Long totalOrders) {
        this.totalOrders = totalOrders;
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
     * Gets the status breakdown.
     *
     * @return the status breakdown map
     */
    public Map<String, StatusSummary> getStatusBreakdown() {
        return statusBreakdown;
    }

    /**
     * Sets the status breakdown.
     *
     * @param statusBreakdown the status breakdown map
     */
    public void setStatusBreakdown(Map<String, StatusSummary> statusBreakdown) {
        this.statusBreakdown = statusBreakdown;
    }

    /**
     * Gets the payment method breakdown.
     *
     * @return the payment method breakdown map
     */
    public Map<String, PaymentSummary> getPaymentMethodBreakdown() {
        return paymentMethodBreakdown;
    }

    /**
     * Sets the payment method breakdown.
     *
     * @param paymentMethodBreakdown the payment method breakdown map
     */
    public void setPaymentMethodBreakdown(Map<String, PaymentSummary> paymentMethodBreakdown) {
        this.paymentMethodBreakdown = paymentMethodBreakdown;
    }

    /**
     * Inner class for status summary data.
     */
    public static class StatusSummary {
        private Long count;
        private BigDecimal amount;

        /**
         * Default constructor.
         */
        public StatusSummary() {
        }

        /**
         * Constructs a StatusSummary with count and amount.
         *
         * @param count  the number of orders with this status
         * @param amount the total amount of orders with this status
         */
        public StatusSummary(Long count, BigDecimal amount) {
            this.count = count;
            this.amount = amount;
        }

        /**
         * Gets the count.
         *
         * @return the count
         */
        public Long getCount() {
            return count;
        }

        /**
         * Sets the count.
         *
         * @param count the count
         */
        public void setCount(Long count) {
            this.count = count;
        }

        /**
         * Gets the amount.
         *
         * @return the amount
         */
        public BigDecimal getAmount() {
            return amount;
        }

        /**
         * Sets the amount.
         *
         * @param amount the amount
         */
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }

    /**
     * Inner class for payment method summary data.
     */
    public static class PaymentSummary {
        private Long count;
        private BigDecimal amount;

        /**
         * Default constructor.
         */
        public PaymentSummary() {
        }

        /**
         * Constructs a PaymentSummary with count and amount.
         *
         * @param count  the number of payments with this method
         * @param amount the total amount of payments with this method
         */
        public PaymentSummary(Long count, BigDecimal amount) {
            this.count = count;
            this.amount = amount;
        }

        /**
         * Gets the count.
         *
         * @return the count
         */
        public Long getCount() {
            return count;
        }

        /**
         * Sets the count.
         *
         * @param count the count
         */
        public void setCount(Long count) {
            this.count = count;
        }

        /**
         * Gets the amount.
         *
         * @return the amount
         */
        public BigDecimal getAmount() {
            return amount;
        }

        /**
         * Sets the amount.
         *
         * @param amount the amount
         */
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
}
