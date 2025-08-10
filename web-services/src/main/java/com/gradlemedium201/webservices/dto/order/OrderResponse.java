package com.gradlemedium201.webservices.dto.order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for order information including status and tracking details.
 * This class provides a representation of an order for API responses without
 * exposing internal implementation details.
 */
public class OrderResponse {

    private Long id;
    private String orderNumber;
    private Long customerId;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;
    private String trackingNumber;
    private LocalDate estimatedDelivery;
    
    /**
     * Default constructor
     */
    public OrderResponse() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Fully parameterized constructor
     * 
     * @param id Order unique identifier
     * @param orderNumber Human-readable order number
     * @param customerId Customer ID who placed the order
     * @param orderDate Order placement timestamp
     * @param status Order status
     * @param totalAmount Total order amount
     * @param trackingNumber Shipping tracking number
     * @param estimatedDelivery Estimated delivery date
     */
    public OrderResponse(Long id, String orderNumber, Long customerId, LocalDateTime orderDate,
                        String status, BigDecimal totalAmount, String trackingNumber,
                        LocalDate estimatedDelivery) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.trackingNumber = trackingNumber;
        this.estimatedDelivery = estimatedDelivery;
    }
    
    /**
     * Check if order has been shipped
     * 
     * @return true if order status is SHIPPED or DELIVERED, false otherwise
     */
    public boolean isShipped() {
        return "SHIPPED".equals(status) || "DELIVERED".equals(status);
    }
    
    /**
     * Check if order has been delivered
     * 
     * @return true if order status is DELIVERED, false otherwise
     */
    public boolean isDelivered() {
        return "DELIVERED".equals(status);
    }
    
    /**
     * Get order ID
     * 
     * @return the order's unique identifier
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set order ID
     * 
     * @param id the order's unique identifier
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get order number
     * 
     * @return human-readable order number
     */
    public String getOrderNumber() {
        return orderNumber;
    }
    
    /**
     * Set order number
     * 
     * @param orderNumber human-readable order number
     */
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    /**
     * Get customer ID
     * 
     * @return customer ID who placed the order
     */
    public Long getCustomerId() {
        return customerId;
    }
    
    /**
     * Set customer ID
     * 
     * @param customerId customer ID who placed the order
     */
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    /**
     * Get order date
     * 
     * @return order placement timestamp
     */
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    /**
     * Set order date
     * 
     * @param orderDate order placement timestamp
     */
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    /**
     * Get order status
     * 
     * @return order status (PENDING, CONFIRMED, SHIPPED, DELIVERED)
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Set order status
     * 
     * @param status order status (PENDING, CONFIRMED, SHIPPED, DELIVERED)
     */
    public void setStatus(String status) {
        this.status = status;
        
        // FIXME: Should validate that status is one of the allowed values
        // Consider using an enum instead of a String for status
    }
    
    /**
     * Get total amount
     * 
     * @return total order amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * Set total amount
     * 
     * @param totalAmount total order amount
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
        
        // TODO: Consider adding validation to ensure totalAmount is not negative
    }
    
    /**
     * Get tracking number
     * 
     * @return shipping tracking number
     */
    public String getTrackingNumber() {
        return trackingNumber;
    }
    
    /**
     * Set tracking number
     * 
     * @param trackingNumber shipping tracking number
     */
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }
    
    /**
     * Get estimated delivery date
     * 
     * @return estimated delivery date
     */
    public LocalDate getEstimatedDelivery() {
        return estimatedDelivery;
    }
    
    /**
     * Set estimated delivery date
     * 
     * @param estimatedDelivery estimated delivery date
     */
    public void setEstimatedDelivery(LocalDate estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
        
        // TODO: Add validation to ensure estimatedDelivery is not in the past
    }
    
    @Override
    public String toString() {
        return "OrderResponse{" +
                "id=" + id +
                ", orderNumber='" + orderNumber + '\'' +
                ", customerId=" + customerId +
                ", orderDate=" + orderDate +
                ", status='" + status + '\'' +
                ", totalAmount=" + totalAmount +
                ", trackingNumber='" + trackingNumber + '\'' +
                ", estimatedDelivery=" + estimatedDelivery +
                '}';
    }
}