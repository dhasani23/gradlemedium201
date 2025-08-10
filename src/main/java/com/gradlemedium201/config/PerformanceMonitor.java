package com.gradlemedium201.config;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

import org.springframework.stereotype.Component;

/**
 * Performance monitoring component for tracking request metrics and timings.
 * Collects performance data about API requests and system operations.
 */
@Component
public class PerformanceMonitor {

    // Map to track total request time per endpoint
    private final Map<String, LongAdder> totalTimePerEndpoint = new ConcurrentHashMap<>();
    
    // Map to track request count per endpoint
    private final Map<String, LongAdder> requestCountPerEndpoint = new ConcurrentHashMap<>();
    
    // Map to track maximum request time per endpoint
    private final Map<String, AtomicLong> maxTimePerEndpoint = new ConcurrentHashMap<>();
    
    // Overall statistics
    private final LongAdder totalRequestCount = new LongAdder();
    private final LongAdder totalRequestTime = new LongAdder();
    private final AtomicLong startupTime = new AtomicLong(System.currentTimeMillis());
    
    /**
     * Records request execution time for a specific endpoint
     *
     * @param endpoint The API endpoint path
     * @param timeMs The execution time in milliseconds
     */
    public void recordRequestTime(String endpoint, long timeMs) {
        // Update overall statistics
        totalRequestCount.increment();
        totalRequestTime.add(timeMs);
        
        // Update endpoint-specific statistics
        totalTimePerEndpoint.computeIfAbsent(endpoint, k -> new LongAdder()).add(timeMs);
        requestCountPerEndpoint.computeIfAbsent(endpoint, k -> new LongAdder()).increment();
        
        // Update maximum time
        maxTimePerEndpoint.computeIfAbsent(endpoint, k -> new AtomicLong(0))
            .accumulateAndGet(timeMs, Math::max);
    }
    
    /**
     * Gets the average response time for a specific endpoint
     *
     * @param endpoint The API endpoint path
     * @return The average response time in milliseconds, or 0 if no data exists
     */
    public double getAverageResponseTime(String endpoint) {
        LongAdder totalTime = totalTimePerEndpoint.get(endpoint);
        LongAdder count = requestCountPerEndpoint.get(endpoint);
        
        if (totalTime != null && count != null && count.sum() > 0) {
            return (double) totalTime.sum() / count.sum();
        }
        
        return 0;
    }
    
    /**
     * Gets the maximum response time for a specific endpoint
     *
     * @param endpoint The API endpoint path
     * @return The maximum response time in milliseconds, or 0 if no data exists
     */
    public long getMaxResponseTime(String endpoint) {
        AtomicLong maxTime = maxTimePerEndpoint.get(endpoint);
        return maxTime != null ? maxTime.get() : 0;
    }
    
    /**
     * Gets the total request count for a specific endpoint
     *
     * @param endpoint The API endpoint path
     * @return The total number of requests to this endpoint
     */
    public long getRequestCount(String endpoint) {
        LongAdder count = requestCountPerEndpoint.get(endpoint);
        return count != null ? count.sum() : 0;
    }
    
    /**
     * Gets the overall average response time across all endpoints
     *
     * @return The average response time in milliseconds
     */
    public double getOverallAverageResponseTime() {
        long count = totalRequestCount.sum();
        return count > 0 ? (double) totalRequestTime.sum() / count : 0;
    }
    
    /**
     * Gets the overall request count
     *
     * @return The total number of requests processed
     */
    public long getOverallRequestCount() {
        return totalRequestCount.sum();
    }
    
    /**
     * Gets performance statistics for all endpoints
     *
     * @return Map of endpoint to performance statistics
     */
    public Map<String, EndpointStats> getAllEndpointStats() {
        Map<String, EndpointStats> result = new ConcurrentHashMap<>();
        
        for (String endpoint : requestCountPerEndpoint.keySet()) {
            EndpointStats stats = new EndpointStats();
            stats.setTotalRequests(getRequestCount(endpoint));
            stats.setAverageResponseTime(getAverageResponseTime(endpoint));
            stats.setMaxResponseTime(getMaxResponseTime(endpoint));
            
            result.put(endpoint, stats);
        }
        
        return result;
    }
    
    /**
     * Gets application uptime in milliseconds
     *
     * @return The application uptime
     */
    public long getUptime() {
        return System.currentTimeMillis() - startupTime.get();
    }
    
    /**
     * Resets all performance statistics
     */
    public void resetStatistics() {
        totalTimePerEndpoint.clear();
        requestCountPerEndpoint.clear();
        maxTimePerEndpoint.clear();
        totalRequestCount.reset();
        totalRequestTime.reset();
        startupTime.set(System.currentTimeMillis());
    }
    
    /**
     * Inner class representing endpoint performance statistics
     */
    public static class EndpointStats {
        private long totalRequests;
        private double averageResponseTime;
        private long maxResponseTime;
        
        public long getTotalRequests() {
            return totalRequests;
        }
        
        public void setTotalRequests(long totalRequests) {
            this.totalRequests = totalRequests;
        }
        
        public double getAverageResponseTime() {
            return averageResponseTime;
        }
        
        public void setAverageResponseTime(double averageResponseTime) {
            this.averageResponseTime = averageResponseTime;
        }
        
        public long getMaxResponseTime() {
            return maxResponseTime;
        }
        
        public void setMaxResponseTime(long maxResponseTime) {
            this.maxResponseTime = maxResponseTime;
        }
    }
}