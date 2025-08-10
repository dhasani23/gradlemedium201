package com.gradlemedium201.businesslogic.reporting;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Data container class for financial report information.
 */
public class FinancialData {
    
    private LocalDate reportDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalRevenue;
    private Double totalCost;
    private Double grossProfit;
    private Double grossMarginPercentage;
    private Double operatingExpenses;
    private Double netProfit;
    private Double netProfitMargin;
    private List<RevenueCostRecord> monthlyBreakdown;
    private Map<String, Double> revenueByProductCategory;
    private Map<String, Double> expensesByCategory;
    
    public FinancialData() {
        // Default constructor
    }
    
    /**
     * Container class for revenue and cost breakdown records
     */
    public static class RevenueCostRecord {
        private String period; // Month/Year or date range
        private Double revenue;
        private Double cost;
        private Double profit;
        private Double profitMargin;
        
        public RevenueCostRecord(String period, Double revenue, Double cost, 
                              Double profit, Double profitMargin) {
            this.period = period;
            this.revenue = revenue;
            this.cost = cost;
            this.profit = profit;
            this.profitMargin = profitMargin;
        }
        
        // Getters and setters
        public String getPeriod() {
            return period;
        }
        
        public void setPeriod(String period) {
            this.period = period;
        }
        
        public Double getRevenue() {
            return revenue;
        }
        
        public void setRevenue(Double revenue) {
            this.revenue = revenue;
        }
        
        public Double getCost() {
            return cost;
        }
        
        public void setCost(Double cost) {
            this.cost = cost;
        }
        
        public Double getProfit() {
            return profit;
        }
        
        public void setProfit(Double profit) {
            this.profit = profit;
        }
        
        public Double getProfitMargin() {
            return profitMargin;
        }
        
        public void setProfitMargin(Double profitMargin) {
            this.profitMargin = profitMargin;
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
    
    public Double getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(Double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    
    public Double getTotalCost() {
        return totalCost;
    }
    
    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }
    
    public Double getGrossProfit() {
        return grossProfit;
    }
    
    public void setGrossProfit(Double grossProfit) {
        this.grossProfit = grossProfit;
    }
    
    public Double getGrossMarginPercentage() {
        return grossMarginPercentage;
    }
    
    public void setGrossMarginPercentage(Double grossMarginPercentage) {
        this.grossMarginPercentage = grossMarginPercentage;
    }
    
    public Double getOperatingExpenses() {
        return operatingExpenses;
    }
    
    public void setOperatingExpenses(Double operatingExpenses) {
        this.operatingExpenses = operatingExpenses;
    }
    
    public Double getNetProfit() {
        return netProfit;
    }
    
    public void setNetProfit(Double netProfit) {
        this.netProfit = netProfit;
    }
    
    public Double getNetProfitMargin() {
        return netProfitMargin;
    }
    
    public void setNetProfitMargin(Double netProfitMargin) {
        this.netProfitMargin = netProfitMargin;
    }
    
    public List<RevenueCostRecord> getMonthlyBreakdown() {
        return monthlyBreakdown;
    }
    
    public void setMonthlyBreakdown(List<RevenueCostRecord> monthlyBreakdown) {
        this.monthlyBreakdown = monthlyBreakdown;
    }
    
    public Map<String, Double> getRevenueByProductCategory() {
        return revenueByProductCategory;
    }
    
    public void setRevenueByProductCategory(Map<String, Double> revenueByProductCategory) {
        this.revenueByProductCategory = revenueByProductCategory;
    }
    
    public Map<String, Double> getExpensesByCategory() {
        return expensesByCategory;
    }
    
    public void setExpensesByCategory(Map<String, Double> expensesByCategory) {
        this.expensesByCategory = expensesByCategory;
    }
}