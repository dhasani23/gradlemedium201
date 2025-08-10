package com.gradlemedium201.businesslogic.model.report;

import java.math.BigDecimal;

/**
 * Detailed performance data for an individual product.
 * Includes sales metrics, revenue, and quantity sold.
 */
public class ProductPerformanceData {
    private Long productId;
    private String productName;
    private String productSku;
    private int quantitySold;
    private BigDecimal revenue;
    private String categoryName;
    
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
    
    public String getProductSku() {
        return productSku;
    }
    
    public void setProductSku(String productSku) {
        this.productSku = productSku;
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
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    /**
     * Calculate average revenue per unit
     * @return average unit price
     */
    public BigDecimal getAverageUnitPrice() {
        if (quantitySold == 0) {
            return BigDecimal.ZERO;
        }
        return revenue.divide(new BigDecimal(quantitySold), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    @Override
    public String toString() {
        return "ProductPerformanceData{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", productSku='" + productSku + '\'' +
                ", quantitySold=" + quantitySold +
                ", revenue=" + revenue +
                ", categoryName='" + categoryName + '\'' +
                '}';
    }
}