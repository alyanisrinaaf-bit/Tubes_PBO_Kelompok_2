package com.f1merchandise.model;

import com.f1merchandise.enums.PaymentMethod;
import com.f1merchandise.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model class representing a payment in the system.
 * Maps to the 'payments' table in the database.
 */
public class Payment {

    private Long id;
    private Long orderId;
    private PaymentMethod paymentMethod;
    private BigDecimal amount;
    private PaymentStatus status;
    private String paymentProof;
    private LocalDateTime paidAt;
    private LocalDateTime verifiedAt;
    private Long verifiedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Additional fields from joined tables for convenience
    private String orderNumber;
    private BigDecimal orderTotalAmount;
    private Long customerId;
    private String customerName;
    private String customerEmail;

    /**
     * Default constructor.
     */
    public Payment() {
    }

    /**
     * Gets the payment ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the payment ID.
     *
     * @param id the ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the order ID.
     *
     * @return the order ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the order ID.
     *
     * @param orderId the order ID
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Gets the payment method.
     *
     * @return the payment method
     */
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Sets the payment method.
     *
     * @param paymentMethod the payment method
     */
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Gets the payment amount.
     *
     * @return the amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the payment amount.
     *
     * @param amount the amount
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Gets the payment status.
     *
     * @return the status
     */
    public PaymentStatus getStatus() {
        return status;
    }

    /**
     * Sets the payment status.
     *
     * @param status the status
     */
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    /**
     * Gets the payment proof path.
     *
     * @return the payment proof path
     */
    public String getPaymentProof() {
        return paymentProof;
    }

    /**
     * Sets the payment proof path.
     *
     * @param paymentProof the payment proof path
     */
    public void setPaymentProof(String paymentProof) {
        this.paymentProof = paymentProof;
    }

    /**
     * Gets the paid at timestamp.
     *
     * @return the paid at timestamp
     */
    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    /**
     * Sets the paid at timestamp.
     *
     * @param paidAt the paid at timestamp
     */
    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    /**
     * Gets the verified at timestamp.
     *
     * @return the verified at timestamp
     */
    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    /**
     * Sets the verified at timestamp.
     *
     * @param verifiedAt the verified at timestamp
     */
    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    /**
     * Gets the ID of the admin who verified the payment.
     *
     * @return the verified by user ID
     */
    public Long getVerifiedBy() {
        return verifiedBy;
    }

    /**
     * Sets the ID of the admin who verified the payment.
     *
     * @param verifiedBy the verified by user ID
     */
    public void setVerifiedBy(Long verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    /**
     * Gets the creation timestamp.
     *
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp.
     *
     * @param createdAt the creation timestamp
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets the update timestamp.
     *
     * @return the update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the update timestamp.
     *
     * @param updatedAt the update timestamp
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Gets the order number.
     *
     * @return the order number
     */
    public String getOrderNumber() {
        return orderNumber;
    }

    /**
     * Sets the order number.
     *
     * @param orderNumber the order number
     */
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    /**
     * Gets the order total amount.
     *
     * @return the order total amount
     */
    public BigDecimal getOrderTotalAmount() {
        return orderTotalAmount;
    }

    /**
     * Sets the order total amount.
     *
     * @param orderTotalAmount the order total amount
     */
    public void setOrderTotalAmount(BigDecimal orderTotalAmount) {
        this.orderTotalAmount = orderTotalAmount;
    }

    /**
     * Gets the customer ID.
     *
     * @return the customer ID
     */
    public Long getCustomerId() {
        return customerId;
    }

    /**
     * Sets the customer ID.
     *
     * @param customerId the customer ID
     */
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    /**
     * Gets the customer name.
     *
     * @return the customer name
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Sets the customer name.
     *
     * @param customerName the customer name
     */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /**
     * Gets the customer email.
     *
     * @return the customer email
     */
    public String getCustomerEmail() {
        return customerEmail;
    }

    /**
     * Sets the customer email.
     *
     * @param customerEmail the customer email
     */
    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }
}
