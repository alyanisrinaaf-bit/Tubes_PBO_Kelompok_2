package com.f1merchandise.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for order data.
 * Maps Order entity to API response format with user info and items.
 */
public class OrderResponse {

    private Long id;
    private String orderNumber;
    private String status;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private String shippingPhone;
    private String notes;
    private LocalDateTime approvedAt;
    private String approvedByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Customer info (from users table)
    private Long customerId;
    private String customerName;
    private String customerEmail;

    // Order items (optional, only for detail view)
    private List<OrderItemResponse> items;

    // Item count for list view
    private Integer itemCount;

    /**
     * Default constructor.
     */
    public OrderResponse() {
    }

    /**
     * Gets the order ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the order ID.
     *
     * @param id the ID
     */
    public void setId(Long id) {
        this.id = id;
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
     * Gets the order status.
     *
     * @return the status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the order status.
     *
     * @param status the status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the total amount.
     *
     * @return the total amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /**
     * Sets the total amount.
     *
     * @param totalAmount the total amount
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * Gets the shipping address.
     *
     * @return the shipping address
     */
    public String getShippingAddress() {
        return shippingAddress;
    }

    /**
     * Sets the shipping address.
     *
     * @param shippingAddress the shipping address
     */
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    /**
     * Gets the shipping phone.
     *
     * @return the shipping phone
     */
    public String getShippingPhone() {
        return shippingPhone;
    }

    /**
     * Sets the shipping phone.
     *
     * @param shippingPhone the shipping phone
     */
    public void setShippingPhone(String shippingPhone) {
        this.shippingPhone = shippingPhone;
    }

    /**
     * Gets the notes.
     *
     * @return the notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets the notes.
     *
     * @param notes the notes
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Gets the approved at timestamp.
     *
     * @return the approved at timestamp
     */
    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    /**
     * Sets the approved at timestamp.
     *
     * @param approvedAt the approved at timestamp
     */
    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    /**
     * Gets the name of the admin who approved the order.
     *
     * @return the approved by name
     */
    public String getApprovedByName() {
        return approvedByName;
    }

    /**
     * Sets the name of the admin who approved the order.
     *
     * @param approvedByName the approved by name
     */
    public void setApprovedByName(String approvedByName) {
        this.approvedByName = approvedByName;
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

    /**
     * Gets the order items.
     *
     * @return the list of order items
     */
    public List<OrderItemResponse> getItems() {
        return items;
    }

    /**
     * Sets the order items.
     *
     * @param items the list of order items
     */
    public void setItems(List<OrderItemResponse> items) {
        this.items = items;
    }

    /**
     * Gets the item count.
     *
     * @return the item count
     */
    public Integer getItemCount() {
        return itemCount;
    }

    /**
     * Sets the item count.
     *
     * @param itemCount the item count
     */
    public void setItemCount(Integer itemCount) {
        this.itemCount = itemCount;
    }
}
