package com.gradlemedium201.businesslogic.model.report;

import java.math.BigDecimal;
import java.time.Month;

/**
 * Financial summary report for a specific month.
 * Includes revenue, costs, profit, and key financial metrics.
 */
public class FinancialSummary {
    private Month month;
    private int year;
    private BigDecimal totalRevenue;
    private BigDecimal totalCosts;
    private BigDecimal grossProfit;
    private double profitMargin;
    private int orderCount;
    private BigDecimal totalShippingCost;
    private BigDecimal totalTax;
    
    // Getters and setters
    public Month getMonth() {
        return month;
    }
    
    public void setMonth(Month month) {
        this.month = month;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    
    public BigDecimal getTotalCosts() {
        return totalCosts;
    }
    
    public void setTotalCosts(BigDecimal totalCosts) {
        this.totalCosts = totalCosts;
    }
    
    public BigDecimal getGrossProfit() {
        return grossProfit;
    }
    
    public void setGrossProfit(BigDecimal grossProfit) {
        this.grossProfit = grossProfit;
    }
    
    public double getProfitMargin() {
        return profitMargin;
    }
    
    public void setProfitMargin(double profitMargin) {
        this.profitMargin = profitMargin;
    }
    
    public int getOrderCount() {
        return orderCount;
    }
    
    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }
    
    public BigDecimal getTotalShippingCost() {
        return totalShippingCost;
    }
    
    public void setTotalShippingCost(BigDecimal totalShippingCost) {
        this.totalShippingCost = totalShippingCost;
    }
    
    public BigDecimal getTotalTax() {
        return totalTax;
    }
    
    public void setTotalTax(BigDecimal totalTax) {
        this.totalTax = totalTax;
    }
    
    /**
     * Calculate average order value
     * @return average order value
     */
    public BigDecimal getAverageOrderValue() {
        if (orderCount == 0) {
            return BigDecimal.ZERO;
        }
        return totalRevenue.divide(new BigDecimal(orderCount), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    @Override
    public String toString() {
        return "FinancialSummary{" +
                "month=" + month +
                ", year=" + year +
                ", totalRevenue=" + totalRevenue +
                ", grossProfit=" + grossProfit +
                ", profitMargin=" + profitMargin + "%" +
                ", orderCount=" + orderCount +
                '}';
    }
}