package com.gradlemedium201.monitoring;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

/**
 * Component for monitoring application performance and response times.
 * 
 * PerformanceMonitor tracks response times for different operations in the system,
 * calculates performance metrics, and determines whether operations are meeting
 * defined performance thresholds.
 * 
 * @since 1.0
 */
public class PerformanceMonitor {

    /**
     * Map storing performance data (response times) for different operations.
     * Key: operation name, Value: list of response times in milliseconds
     */
    private final Map<String, List<Long>> performanceData;
    
    /**
     * Map storing performance thresholds for different operations.
     * Key: operation name, Value: threshold in milliseconds
     * If an operation's average response time exceeds its threshold, it's considered unacceptable.
     */
    private final Map<String, Long> thresholds;
    
    /**
     * Constructs a new PerformanceMonitor with empty performance data and thresholds.
     */
    public PerformanceMonitor() {
        this.performanceData = new HashMap<>();
        this.thresholds = new HashMap<>();
    }
    
    /**
     * Records a response time for the specified operation.
     * 
     * @param operationName The name of the operation being monitored
     * @param responseTime The response time in milliseconds
     */
    public void recordResponseTime(String operationName, long responseTime) {
        if (operationName == null || operationName.trim().isEmpty()) {
            throw new IllegalArgumentException("Operation name cannot be null or empty");
        }
        
        if (responseTime < 0) {
            throw new IllegalArgumentException("Response time cannot be negative");
        }
        
        // Get or create the list for this operation
        List<Long> responseTimes = performanceData.computeIfAbsent(operationName, k -> new ArrayList<>());
        responseTimes.add(responseTime);
        
        // FIXME: Consider implementing a mechanism to prevent unbounded growth of the lists
        // by either limiting the number of entries or implementing a rolling window
    }
    
    /**
     * Calculates and returns the average response time for the specified operation.
     * 
     * @param operationName The name of the operation
     * @return The average response time in milliseconds, or 0.0 if no data exists
     */
    public double getAverageResponseTime(String operationName) {
        if (operationName == null || operationName.trim().isEmpty()) {
            throw new IllegalArgumentException("Operation name cannot be null or empty");
        }
        
        List<Long> responseTimes = performanceData.get(operationName);
        if (responseTimes == null || responseTimes.isEmpty()) {
            return 0.0;
        }
        
        OptionalDouble average = responseTimes.stream()
                .mapToLong(Long::longValue)
                .average();
        
        return average.orElse(0.0);
    }
    
    /**
     * Checks if the performance of the specified operation is acceptable
     * based on defined thresholds.
     * 
     * @param operationName The name of the operation to check
     * @return true if performance is acceptable (below threshold), false otherwise
     */
    public boolean isPerformanceAcceptable(String operationName) {
        if (operationName == null || operationName.trim().isEmpty()) {
            throw new IllegalArgumentException("Operation name cannot be null or empty");
        }
        
        // If no threshold is defined for this operation, assume performance is acceptable
        if (!thresholds.containsKey(operationName)) {
            return true;
        }
        
        double avgResponseTime = getAverageResponseTime(operationName);
        long threshold = thresholds.get(operationName);
        
        // Performance is acceptable if average response time is less than or equal to threshold
        return avgResponseTime <= threshold;
    }
    
    /**
     * Generates a comprehensive performance report for all monitored operations.
     * 
     * @return A formatted string representing the performance report
     */
    public String generatePerformanceReport() {
        StringBuilder report = new StringBuilder();
        report.append("PERFORMANCE REPORT\n");
        report.append("=================\n\n");
        
        if (performanceData.isEmpty()) {
            report.append("No performance data available.\n");
            return report.toString();
        }
        
        // Sort operations alphabetically for consistent reports
        List<String> operations = new ArrayList<>(performanceData.keySet());
        Collections.sort(operations);
        
        for (String operation : operations) {
            report.append("Operation: ").append(operation).append("\n");
            
            List<Long> times = performanceData.get(operation);
            double avgTime = getAverageResponseTime(operation);
            
            report.append("  Sample count: ").append(times.size()).append("\n");
            report.append("  Average response time: ").append(String.format("%.2f", avgTime)).append(" ms\n");
            
            // Calculate min and max if we have data
            if (!times.isEmpty()) {
                long min = Collections.min(times);
                long max = Collections.max(times);
                report.append("  Min response time: ").append(min).append(" ms\n");
                report.append("  Max response time: ").append(max).append(" ms\n");
            }
            
            // Add threshold information if available
            if (thresholds.containsKey(operation)) {
                long threshold = thresholds.get(operation);
                report.append("  Threshold: ").append(threshold).append(" ms\n");
                report.append("  Status: ").append(isPerformanceAcceptable(operation) ? "ACCEPTABLE" : "EXCEEDS THRESHOLD").append("\n");
            } else {
                report.append("  Status: No threshold defined\n");
            }
            
            report.append("\n");
        }
        
        // Add a summary section
        report.append("SUMMARY\n");
        report.append("=======\n");
        int totalOperations = operations.size();
        long acceptableCount = operations.stream()
                .filter(this::isPerformanceAcceptable)
                .count();
        
        report.append("Total operations monitored: ").append(totalOperations).append("\n");
        report.append("Operations within threshold: ").append(acceptableCount).append("\n");
        report.append("Operations exceeding threshold: ").append(totalOperations - acceptableCount).append("\n");
        
        // TODO: Add visualization data in a format that could be easily parsed by a UI component
        
        return report.toString();
    }
    
    /**
     * Sets or updates the performance threshold for an operation.
     * 
     * @param operationName The name of the operation
     * @param thresholdMs The threshold in milliseconds
     */
    public void setThreshold(String operationName, long thresholdMs) {
        if (operationName == null || operationName.trim().isEmpty()) {
            throw new IllegalArgumentException("Operation name cannot be null or empty");
        }
        
        if (thresholdMs <= 0) {
            throw new IllegalArgumentException("Threshold must be positive");
        }
        
        thresholds.put(operationName, thresholdMs);
    }
    
    /**
     * Gets the current threshold for an operation.
     * 
     * @param operationName The name of the operation
     * @return The threshold in milliseconds, or null if no threshold is set
     */
    public Long getThreshold(String operationName) {
        if (operationName == null || operationName.trim().isEmpty()) {
            throw new IllegalArgumentException("Operation name cannot be null or empty");
        }
        
        return thresholds.get(operationName);
    }
    
    /**
     * Clears all performance data for an operation while retaining its threshold.
     * 
     * @param operationName The name of the operation to clear data for
     */
    public void clearPerformanceData(String operationName) {
        if (operationName == null || operationName.trim().isEmpty()) {
            throw new IllegalArgumentException("Operation name cannot be null or empty");
        }
        
        if (performanceData.containsKey(operationName)) {
            performanceData.get(operationName).clear();
        }
    }
    
    /**
     * Clears all performance data while retaining thresholds.
     */
    public void clearAllPerformanceData() {
        performanceData.values().forEach(List::clear);
    }
}