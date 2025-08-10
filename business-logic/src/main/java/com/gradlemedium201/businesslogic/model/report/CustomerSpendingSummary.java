package com.gradlemedium201.businesslogic.model.report;

import java.math.BigDecimal;

/**
 * Summary of spending data for an individual customer.
 * Used in customer analytics reports to identify top customers and spending patterns.
 */
public class CustomerSpendingSummary {
    private Long customerId;
    private String customerName;
    private int orderCount;
    private BigDecimal totalSpent;
    private BigDecimal averageOrderValue;
    
    // Getters and setters
    public Long getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public int getOrderCount() {
        return orderCount;
    }
    
    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }
    
    public BigDecimal getTotalSpent() {
        return totalSpent;
    }
    
    public void setTotalSpent(BigDecimal totalSpent) {
        this.totalSpent = totalSpent;
    }
    
    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }
    
    public void setAverageOrderValue(BigDecimal averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
    }
    
    @Override
    public String toString() {
        return "CustomerSpendingSummary{" +
                "customerId=" + customerId +
                ", customerName='" + customerName + '\'' +
                ", orderCount=" + orderCount +
                ", totalSpent=" + totalSpent +
                ", averageOrderValue=" + averageOrderValue +
                '}';
    }
}