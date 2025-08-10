package com.gradlemedium201.configuration.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;

/**
 * Service class responsible for collecting and reporting application metrics and performance data.
 * Provides methods for working with different types of metrics like counters, timers, and gauges.
 * Also collects system-level metrics such as memory usage, CPU load, and uptime.
 */
@Service
public class MetricsCollector {

    private final MeterRegistry meterRegistry;
    
    // Thread-safe maps to store metric references
    private final Map<String, Counter> counters;
    private final Map<String, Timer> timers;
    
    // Common tags for all metrics
    private static final String[] COMMON_TAG_KEYS = {"application", "environment"};
    private static final String[] COMMON_TAG_VALUES = {"gradlemedium201", "default"};

    /**
     * Constructor that initializes the metrics collector with the provided meter registry.
     * 
     * @param meterRegistry The Micrometer meter registry for registering metrics
     */
    public MetricsCollector(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.counters = new ConcurrentHashMap<>();
        this.timers = new ConcurrentHashMap<>();
    }
    
    /**
     * Initializes the metrics collector by registering some basic system metrics.
     */
    @PostConstruct
    public void init() {
        // Register JVM and system metrics at startup
        registerSystemMetrics();
    }

    /**
     * Increments a counter metric with the specified name.
     * If the counter doesn't exist, it will be created.
     * 
     * @param metricName The name of the counter metric to increment
     */
    public void incrementCounter(String metricName) {
        Counter counter = counters.computeIfAbsent(metricName, name -> {
            // Create counter with common tags
            return Counter.builder(name)
                    .tags(createTagArray(COMMON_TAG_KEYS, COMMON_TAG_VALUES))
                    .description("Counter metric: " + name)
                    .register(meterRegistry);
        });
        
        counter.increment();
    }

    /**
     * Records a timer metric with the specified name and duration.
     * If the timer doesn't exist, it will be created.
     * 
     * @param metricName The name of the timer metric to record
     * @param duration The duration to record
     */
    public void recordTimer(String metricName, Duration duration) {
        Timer timer = timers.computeIfAbsent(metricName, name -> {
            // Create timer with common tags
            return Timer.builder(name)
                    .tags(createTagArray(COMMON_TAG_KEYS, COMMON_TAG_VALUES))
                    .description("Timer metric: " + name)
                    .publishPercentiles(0.5, 0.95, 0.99) // Publish percentiles for better insights
                    .register(meterRegistry);
        });
        
        timer.record(duration);
    }

    /**
     * Creates a gauge metric with the specified name and value.
     * 
     * @param metricName The name of the gauge metric to create
     * @param value The initial value of the gauge
     * @return The created Gauge object
     */
    public Gauge createGauge(String metricName, Number value) {
        // Store the value in an array to allow modifications through the lambda
        final Number[] valueHolder = new Number[]{value};
        
        return Gauge.builder(metricName, valueHolder, holder -> holder[0].doubleValue())
                .tags(createTagArray(COMMON_TAG_KEYS, COMMON_TAG_VALUES))
                .description("Gauge metric: " + metricName)
                .register(meterRegistry);
    }

    /**
     * Collects system-level metrics including memory usage, CPU load, and uptime.
     * 
     * @return A map containing system metric names and their values
     */
    public Map<String, Object> collectSystemMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        // Get MX beans for system metrics
        MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
        OperatingSystemMXBean osMXBean = ManagementFactory.getOperatingSystemMXBean();
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        
        // Memory metrics
        metrics.put("memory.heap.used", memoryMXBean.getHeapMemoryUsage().getUsed());
        metrics.put("memory.heap.max", memoryMXBean.getHeapMemoryUsage().getMax());
        metrics.put("memory.nonheap.used", memoryMXBean.getNonHeapMemoryUsage().getUsed());
        
        // CPU metrics
        metrics.put("cpu.availableProcessors", osMXBean.getAvailableProcessors());
        metrics.put("cpu.systemLoadAverage", osMXBean.getSystemLoadAverage());
        
        // JVM metrics
        metrics.put("jvm.uptime", runtimeMXBean.getUptime());
        metrics.put("jvm.startTime", runtimeMXBean.getStartTime());
        
        // TODO: Add more detailed system metrics when required
        // FIXME: Some OS-specific metrics might not be available on all platforms
        
        return metrics;
    }
    
    /**
     * Registers system metrics with the meter registry.
     */
    private void registerSystemMetrics() {
        // Register JVM memory metrics
        MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
        Gauge.builder("jvm.memory.used", memoryMXBean, bean -> bean.getHeapMemoryUsage().getUsed())
                .tags("type", "heap")
                .description("JVM heap memory used")
                .register(meterRegistry);
                
        Gauge.builder("jvm.memory.max", memoryMXBean, bean -> bean.getHeapMemoryUsage().getMax())
                .tags("type", "heap")
                .description("JVM heap memory max")
                .register(meterRegistry);
        
        // Register CPU metrics
        OperatingSystemMXBean osMXBean = ManagementFactory.getOperatingSystemMXBean();
        Gauge.builder("system.cpu.load", osMXBean, bean -> bean.getSystemLoadAverage())
                .description("System CPU load average")
                .register(meterRegistry);
                
        // Register thread metrics
        Gauge.builder("jvm.threads.count", ManagementFactory.getThreadMXBean(), bean -> bean.getThreadCount())
                .description("JVM thread count")
                .register(meterRegistry);
    }
    
    /**
     * Helper method to create an array of alternating keys and values for tags.
     * This is necessary because the Micrometer API expects tags in the format:
     * key1, value1, key2, value2, ...
     * 
     * @param keys Array of tag keys
     * @param values Array of tag values
     * @return A single array with alternating keys and values
     */
    private String[] createTagArray(String[] keys, String[] values) {
        if (keys.length != values.length) {
            throw new IllegalArgumentException("Keys and values arrays must be the same length");
        }
        
        String[] tags = new String[keys.length * 2];
        for (int i = 0; i < keys.length; i++) {
            tags[i * 2] = keys[i];
            tags[i * 2 + 1] = values[i];
        }
        
        return tags;
    }
    
    /**
     * Gets the MeterRegistry used by this collector.
     * 
     * @return The MeterRegistry instance
     */
    public MeterRegistry getMeterRegistry() {
        return meterRegistry;
    }
}