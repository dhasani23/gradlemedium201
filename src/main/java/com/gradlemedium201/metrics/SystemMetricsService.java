package com.gradlemedium201.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.PostConstruct;

/**
 * Service for collecting and managing system-wide metrics.
 * This service provides methods to record metrics, increment counters, 
 * and retrieve current system metrics.
 */
@Service
public class SystemMetricsService {

    private final MeterRegistry meterRegistry;
    
    /**
     * Cache of system metrics to avoid frequent calls to the meter registry
     * and to provide quick access to current metric values.
     */
    private final Map<String, Double> systemMetrics;
    
    /**
     * Map to keep track of registered counters to avoid duplicate registration
     */
    private final Map<String, Counter> counters;

    /**
     * Constructor for SystemMetricsService
     *
     * @param meterRegistry The Micrometer meter registry for metrics collection
     */
    @Autowired
    public SystemMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.systemMetrics = new ConcurrentHashMap<>();
        this.counters = new ConcurrentHashMap<>();
    }

    /**
     * Initialize default metrics after bean creation
     */
    @PostConstruct
    public void initializeDefaultMetrics() {
        // Register JVM metrics that might be useful for system monitoring
        recordMetric("system.startup.time", System.currentTimeMillis());
        
        // TODO: Add more default system metrics like memory usage, CPU load, etc.
    }

    /**
     * Records a metric value
     *
     * @param metricName The name of the metric to record
     * @param value The value to record for the metric
     */
    public void recordMetric(String metricName, double value) {
        if (metricName == null || metricName.trim().isEmpty()) {
            throw new IllegalArgumentException("Metric name cannot be null or empty");
        }
        
        // Store the value in the local cache
        systemMetrics.put(metricName, value);
        
        // Register or update the gauge in the MeterRegistry
        Gauge.builder(metricName, systemMetrics, metrics -> metrics.getOrDefault(metricName, 0.0))
             .description("System metric: " + metricName)
             .register(meterRegistry);
    }

    /**
     * Increments a counter metric
     *
     * @param counterName The name of the counter to increment
     */
    public void incrementCounter(String counterName) {
        if (counterName == null || counterName.trim().isEmpty()) {
            throw new IllegalArgumentException("Counter name cannot be null or empty");
        }
        
        // Get or create the counter
        Counter counter = counters.computeIfAbsent(
            counterName, 
            name -> Counter.builder(counterName)
                          .description("Counter metric: " + counterName)
                          .register(meterRegistry)
        );
        
        // Increment the counter
        counter.increment();
        
        // Update the local cache
        double currentValue = systemMetrics.getOrDefault(counterName, 0.0);
        systemMetrics.put(counterName, currentValue + 1);
    }

    /**
     * Returns current system metrics
     *
     * @return Map of metric names to their current values
     */
    public Map<String, Double> getSystemMetrics() {
        return Collections.unmodifiableMap(systemMetrics);
    }

    /**
     * Resets all metrics to zero
     * 
     * FIXME: This method currently only resets the local cache but not the actual counters
     * in MeterRegistry. Proper implementation would need to remove and re-register meters.
     */
    public void resetMetrics() {
        // Clear the local cache
        systemMetrics.clear();
        
        // TODO: Consider if we should clear and re-initialize the counters in MeterRegistry
        // This is complex as MeterRegistry doesn't support direct resetting of counters
        
        // Re-initialize default metrics
        initializeDefaultMetrics();
    }
    
    /**
     * Gets the specific metric value
     *
     * @param metricName The name of the metric to retrieve
     * @return The current value of the metric or null if not found
     */
    public Double getMetric(String metricName) {
        return systemMetrics.get(metricName);
    }
}