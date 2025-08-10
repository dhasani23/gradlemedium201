package com.gradlemedium201.businesslogic.reporting;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Data container class for customer analytics information.
 */
public class CustomerAnalyticsData {
    
    private LocalDate reportDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalCustomers;
    private Integer newCustomers;
    private Integer returningCustomers;
    private Double averageCustomerLifetimeValue;
    private List<CustomerSegment> customerSegments;
    private List<TopCustomer> topCustomersByRevenue;
    private Map<String, Integer> customersByRegion;
    
    public CustomerAnalyticsData() {
        // Default constructor
    }
    
    /**
     * Container class for customer segment information
     */
    public static class CustomerSegment {
        private String segmentName;
        private Integer customerCount;
        private Double totalRevenue;
        private Double averageOrderValue;
        private Double percentageOfTotal;
        
        public CustomerSegment(String segmentName, Integer customerCount, Double totalRevenue,
                           Double averageOrderValue, Double percentageOfTotal) {
            this.segmentName = segmentName;
            this.customerCount = customerCount;
            this.totalRevenue = totalRevenue;
            this.averageOrderValue = averageOrderValue;
            this.percentageOfTotal = percentageOfTotal;
        }
        
        // Getters and setters
        public String getSegmentName() {
            return segmentName;
        }
        
        public void setSegmentName(String segmentName) {
            this.segmentName = segmentName;
        }
        
        public Integer getCustomerCount() {
            return customerCount;
        }
        
        public void setCustomerCount(Integer customerCount) {
            this.customerCount = customerCount;
        }
        
        public Double getTotalRevenue() {
            return totalRevenue;
        }
        
        public void setTotalRevenue(Double totalRevenue) {
            this.totalRevenue = totalRevenue;
        }
        
        public Double getAverageOrderValue() {
            return averageOrderValue;
        }
        
        public void setAverageOrderValue(Double averageOrderValue) {
            this.averageOrderValue = averageOrderValue;
        }
        
        public Double getPercentageOfTotal() {
            return percentageOfTotal;
        }
        
        public void setPercentageOfTotal(Double percentageOfTotal) {
            this.percentageOfTotal = percentageOfTotal;
        }
    }
    
    /**
     * Container class for top customer information
     */
    public static class TopCustomer {
        private String customerId;
        private String customerName;
        private Integer orderCount;
        private Double totalRevenue;
        private LocalDate firstPurchaseDate;
        
        public TopCustomer(String customerId, String customerName, Integer orderCount,
                       Double totalRevenue, LocalDate firstPurchaseDate) {
            this.customerId = customerId;
            this.customerName = customerName;
            this.orderCount = orderCount;
            this.totalRevenue = totalRevenue;
            this.firstPurchaseDate = firstPurchaseDate;
        }
        
        // Getters and setters
        public String getCustomerId() {
            return customerId;
        }
        
        public void setCustomerId(String customerId) {
            this.customerId = customerId;
        }
        
        public String getCustomerName() {
            return customerName;
        }
        
        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }
        
        public Integer getOrderCount() {
            return orderCount;
        }
        
        public void setOrderCount(Integer orderCount) {
            this.orderCount = orderCount;
        }
        
        public Double getTotalRevenue() {
            return totalRevenue;
        }
        
        public void setTotalRevenue(Double totalRevenue) {
            this.totalRevenue = totalRevenue;
        }
        
        public LocalDate getFirstPurchaseDate() {
            return firstPurchaseDate;
        }
        
        public void setFirstPurchaseDate(LocalDate firstPurchaseDate) {
            this.firstPurchaseDate = firstPurchaseDate;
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
    
    public Integer getTotalCustomers() {
        return totalCustomers;
    }
    
    public void setTotalCustomers(Integer totalCustomers) {
        this.totalCustomers = totalCustomers;
    }
    
    public Integer getNewCustomers() {
        return newCustomers;
    }
    
    public void setNewCustomers(Integer newCustomers) {
        this.newCustomers = newCustomers;
    }
    
    public Integer getReturningCustomers() {
        return returningCustomers;
    }
    
    public void setReturningCustomers(Integer returningCustomers) {
        this.returningCustomers = returningCustomers;
    }
    
    public Double getAverageCustomerLifetimeValue() {
        return averageCustomerLifetimeValue;
    }
    
    public void setAverageCustomerLifetimeValue(Double averageCustomerLifetimeValue) {
        this.averageCustomerLifetimeValue = averageCustomerLifetimeValue;
    }
    
    public List<CustomerSegment> getCustomerSegments() {
        return customerSegments;
    }
    
    public void setCustomerSegments(List<CustomerSegment> customerSegments) {
        this.customerSegments = customerSegments;
    }
    
    public List<TopCustomer> getTopCustomersByRevenue() {
        return topCustomersByRevenue;
    }
    
    public void setTopCustomersByRevenue(List<TopCustomer> topCustomersByRevenue) {
        this.topCustomersByRevenue = topCustomersByRevenue;
    }
    
    public Map<String, Integer> getCustomersByRegion() {
        return customersByRegion;
    }
    
    public void setCustomersByRegion(Map<String, Integer> customersByRegion) {
        this.customersByRegion = customersByRegion;
    }
}