package com.gradlemedium201.webservices.dto.order;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * Request DTO for updating order status and information.
 * This class is used to update the status, tracking number and estimated delivery date
 * of an existing order.
 */
public class OrderUpdateRequest {

    @NotBlank(message = "Order status cannot be blank")
    private String status;
    
    private String trackingNumber;
    
    private LocalDate estimatedDelivery;
    
    /**
     * Default constructor
     */
    public OrderUpdateRequest() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Fully parameterized constructor
     * 
     * @param status New order status (PENDING, CONFIRMED, SHIPPED, DELIVERED)
     * @param trackingNumber Shipping tracking number
     * @param estimatedDelivery Updated estimated delivery date
     */
    public OrderUpdateRequest(String status, String trackingNumber, LocalDate estimatedDelivery) {
        this.status = status;
        this.trackingNumber = trackingNumber;
        this.estimatedDelivery = estimatedDelivery;
    }
    
    /**
     * Get order status
     * 
     * @return the order status
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Set order status
     * 
     * @param status the order status to set
     */
    public void setStatus(String status) {
        this.status = status;
        
        // FIXME: Should validate that status is one of the allowed values
        // Consider using an enum instead of String for better type safety
    }
    
    /**
     * Get tracking number
     * 
     * @return the shipping tracking number
     */
    public String getTrackingNumber() {
        return trackingNumber;
    }
    
    /**
     * Set tracking number
     * 
     * @param trackingNumber the shipping tracking number to set
     */
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
        
        // TODO: Add validation for tracking number format based on shipping provider requirements
    }
    
    /**
     * Get estimated delivery date
     * 
     * @return the estimated delivery date
     */
    public LocalDate getEstimatedDelivery() {
        return estimatedDelivery;
    }
    
    /**
     * Set estimated delivery date
     * 
     * @param estimatedDelivery the estimated delivery date to set
     */
    public void setEstimatedDelivery(LocalDate estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
        
        // TODO: Add validation to ensure estimatedDelivery is not in the past
        // and is within a reasonable timeframe (e.g., not more than 30 days in the future)
    }
    
    /**
     * Validates that if status is SHIPPED or DELIVERED, tracking number should be provided
     * 
     * @return true if the validation passes, false otherwise
     */
    public boolean validateShippingInformation() {
        if ("SHIPPED".equals(status) || "DELIVERED".equals(status)) {
            return trackingNumber != null && !trackingNumber.trim().isEmpty();
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "OrderUpdateRequest{" +
                "status='" + status + '\'' +
                ", trackingNumber='" + trackingNumber + '\'' +
                ", estimatedDelivery=" + estimatedDelivery +
                '}';
    }
}