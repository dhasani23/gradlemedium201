package com.gradlemedium201.businesslogic.model.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Report containing sales data for a specified period.
 * Includes total sales, order counts, daily sales breakdown, and top selling products.
 */
public class SalesReport {
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalSales;
    private int orderCount;
    private BigDecimal averageOrderValue;
    private Map<LocalDate, BigDecimal> dailySales;
    private List<ProductSalesSummary> topSellingProducts;
    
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
    
    public BigDecimal getTotalSales() {
        return totalSales;
    }
    
    public void setTotalSales(BigDecimal totalSales) {
        this.totalSales = totalSales;
    }
    
    public int getOrderCount() {
        return orderCount;
    }
    
    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }
    
    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }
    
    public void setAverageOrderValue(BigDecimal averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
    }
    
    public Map<LocalDate, BigDecimal> getDailySales() {
        return dailySales;
    }
    
    public void setDailySales(Map<LocalDate, BigDecimal> dailySales) {
        this.dailySales = dailySales;
    }
    
    public List<ProductSalesSummary> getTopSellingProducts() {
        return topSellingProducts;
    }
    
    public void setTopSellingProducts(List<ProductSalesSummary> topSellingProducts) {
        this.topSellingProducts = topSellingProducts;
    }
    
    @Override
    public String toString() {
        return "SalesReport{" +
                "startDate=" + startDate +
                ", endDate=" + endDate +
                ", totalSales=" + totalSales +
                ", orderCount=" + orderCount +
                ", averageOrderValue=" + averageOrderValue +
                ", topSellingProducts.size=" + (topSellingProducts != null ? topSellingProducts.size() : 0) +
                '}';
    }
}