package com.gradlemedium201.businesslogic.model.report;

import java.time.LocalDate;
import java.util.List;

/**
 * Report containing customer analytics data for a specified period.
 * Includes customer metrics, retention rates, and spending patterns.
 */
public class CustomerAnalyticsReport {
    private ReportPeriod period;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalCustomers;
    private int newCustomers;
    private double retentionRate;
    private List<CustomerSpendingSummary> topSpenders;
    
    // Getters and setters
    public ReportPeriod getPeriod() {
        return period;
    }
    
    public void setPeriod(ReportPeriod period) {
        this.period = period;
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
    
    public int getTotalCustomers() {
        return totalCustomers;
    }
    
    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }
    
    public int getNewCustomers() {
        return newCustomers;
    }
    
    public void setNewCustomers(int newCustomers) {
        this.newCustomers = newCustomers;
    }
    
    public double getRetentionRate() {
        return retentionRate;
    }
    
    public void setRetentionRate(double retentionRate) {
        this.retentionRate = retentionRate;
    }
    
    public List<CustomerSpendingSummary> getTopSpenders() {
        return topSpenders;
    }
    
    public void setTopSpenders(List<CustomerSpendingSummary> topSpenders) {
        this.topSpenders = topSpenders;
    }
    
    /**
     * Calculate percentage of customers that are new within the period
     * @return percentage value
     */
    public double getNewCustomerPercentage() {
        if (totalCustomers == 0) {
            return 0.0;
        }
        return ((double) newCustomers / totalCustomers) * 100.0;
    }
    
    @Override
    public String toString() {
        return "CustomerAnalyticsReport{" +
                "period=" + period +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", totalCustomers=" + totalCustomers +
                ", newCustomers=" + newCustomers +
                ", retentionRate=" + retentionRate + "%" +
                ", topSpenders.size=" + (topSpenders != null ? topSpenders.size() : 0) +
                '}';
    }
}