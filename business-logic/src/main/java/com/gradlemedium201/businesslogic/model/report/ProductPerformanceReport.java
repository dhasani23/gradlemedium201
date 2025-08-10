package com.gradlemedium201.businesslogic.model.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Report containing product performance data for a specified period.
 * Includes sales metrics, revenue breakdown, and category performance.
 */
public class ProductPerformanceReport {
    private LocalDate startDate;
    private LocalDate endDate;
    private List<ProductPerformanceData> productData;
    private int totalProducts;
    private BigDecimal totalRevenue;
    private int totalQuantitySold;
    
    // Getters and setters
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public List<ProductPerformanceData> getProductData() {
        return productData;
    }
    
    public void setProductData(List<ProductPerformanceData> productData) {
        this.productData = productData;
    }
    
    public int getTotalProducts() {
        return totalProducts;
    }
    
    public void setTotalProducts(int totalProducts) {
        this.totalProducts = totalProducts;
    }
    
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    
    public int getTotalQuantitySold() {
        return totalQuantitySold;
    }
    
    public void setTotalQuantitySold(int totalQuantitySold) {
        this.totalQuantitySold = totalQuantitySold;
    }
    
    /**
     * Calculate average revenue per product
     * @return average revenue amount
     */
    public BigDecimal getAverageRevenuePerProduct() {
        if (totalProducts == 0) {
            return BigDecimal.ZERO;
        }
        return totalRevenue.divide(new BigDecimal(totalProducts), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    @Override
    public String toString() {
        return "ProductPerformanceReport{" +
                "startDate=" + startDate +
                ", endDate=" + endDate +
                ", totalProducts=" + totalProducts +
                ", totalRevenue=" + totalRevenue +
                ", totalQuantitySold=" + totalQuantitySold +
                '}';
    }
}