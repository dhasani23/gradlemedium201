package com.gradlemedium201.businesslogic.reporting;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Data container class for sales report information.
 */
public class SalesReportData {
    
    private LocalDate reportDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalSales;
    private Integer orderCount;
    private Double averageOrderValue;
    private List<TopSellingProduct> topSellingProducts;
    private Map<String, Double> salesByCategory;
    private List<DailySalesRecord> dailySalesRecords;
    
    public SalesReportData() {
        // Default constructor
    }
    
    /**
     * Container class for top selling product information
     */
    public static class TopSellingProduct {
        private String productId;
        private String productName;
        private Integer quantitySold;
        private Double revenue;
        
        public TopSellingProduct(String productId, String productName, Integer quantitySold, Double revenue) {
            this.productId = productId;
            this.productName = productName;
            this.quantitySold = quantitySold;
            this.revenue = revenue;
        }
        
        // Getters and setters
        public String getProductId() {
            return productId;
        }
        
        public void setProductId(String productId) {
            this.productId = productId;
        }
        
        public String getProductName() {
            return productName;
        }
        
        public void setProductName(String productName) {
            this.productName = productName;
        }
        
        public Integer getQuantitySold() {
            return quantitySold;
        }
        
        public void setQuantitySold(Integer quantitySold) {
            this.quantitySold = quantitySold;
        }
        
        public Double getRevenue() {
            return revenue;
        }
        
        public void setRevenue(Double revenue) {
            this.revenue = revenue;
        }
    }
    
    /**
     * Container class for daily sales record information
     */
    public static class DailySalesRecord {
        private LocalDate date;
        private Double totalSales;
        private Integer orderCount;
        
        public DailySalesRecord(LocalDate date, Double totalSales, Integer orderCount) {
            this.date = date;
            this.totalSales = totalSales;
            this.orderCount = orderCount;
        }
        
        // Getters and setters
        public LocalDate getDate() {
            return date;
        }
        
        public void setDate(LocalDate date) {
            this.date = date;
        }
        
        public Double getTotalSales() {
            return totalSales;
        }
        
        public void setTotalSales(Double totalSales) {
            this.totalSales = totalSales;
        }
        
        public Integer getOrderCount() {
            return orderCount;
        }
        
        public void setOrderCount(Integer orderCount) {
            this.orderCount = orderCount;
        }
    }
    
    // Getters and setters
    public LocalDate getReportDate() {
        return reportDate;
    }
    
    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }
    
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
    
    public Double getTotalSales() {
        return totalSales;
    }
    
    public void setTotalSales(Double totalSales) {
        this.totalSales = totalSales;
    }
    
    public Integer getOrderCount() {
        return orderCount;
    }
    
    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }
    
    public Double getAverageOrderValue() {
        return averageOrderValue;
    }
    
    public void setAverageOrderValue(Double averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
    }
    
    public List<TopSellingProduct> getTopSellingProducts() {
        return topSellingProducts;
    }
    
    public void setTopSellingProducts(List<TopSellingProduct> topSellingProducts) {
        this.topSellingProducts = topSellingProducts;
    }
    
    public Map<String, Double> getSalesByCategory() {
        return salesByCategory;
    }
    
    public void setSalesByCategory(Map<String, Double> salesByCategory) {
        this.salesByCategory = salesByCategory;
    }
    
    public List<DailySalesRecord> getDailySalesRecords() {
        return dailySalesRecords;
    }
    
    public void setDailySalesRecords(List<DailySalesRecord> dailySalesRecords) {
        this.dailySalesRecords = dailySalesRecords;
    }
}