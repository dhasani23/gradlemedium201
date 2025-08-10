package com.gradlemedium201.businesslogic.model.report;

import java.math.BigDecimal;

/**
 * Summary of sales data for an individual product.
 * Used in reports to show product performance metrics.
 */
public class ProductSalesSummary {
    private Long productId;
    private String productName;
    private int quantitySold;
    private BigDecimal revenue;
    
    // Getters and setters
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public int getQuantitySold() {
        return quantitySold;
    }
    
    public void setQuantitySold(int quantitySold) {
        this.quantitySold = quantitySold;
    }
    
    public BigDecimal getRevenue() {
        return revenue;
    }
    
    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
    
    @Override
    public String toString() {
        return "ProductSalesSummary{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantitySold=" + quantitySold +
                ", revenue=" + revenue +
                '}';
    }
}