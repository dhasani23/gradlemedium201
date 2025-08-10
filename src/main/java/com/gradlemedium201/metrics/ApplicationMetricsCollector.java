package com.gradlemedium201.metrics;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.ThreadMXBean;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Component for collecting application-specific metrics.
 * Responsible for gathering, processing, and storing application metrics
 * including memory usage, CPU utilization, and application-specific counters.
 */
@Component
public class ApplicationMetricsCollector {

    private static final Logger LOGGER = Logger.getLogger(ApplicationMetricsCollector.class.getName());

    // Dependencies
    private final SystemMetricsService systemMetricsService;

    // Collection interval in milliseconds
    private final long collectionInterval;

    // Executor service for scheduling metrics collection
    private ScheduledExecutorService executorService;

    // JMX beans for collecting system metrics
    private final MemoryMXBean memoryMXBean;
    private final OperatingSystemMXBean osMXBean;
    private final ThreadMXBean threadMXBean;

    /**
     * Constructor for ApplicationMetricsCollector.
     *
     * @param systemMetricsService Service for system metrics management
     * @param collectionInterval   Interval for metrics collection in milliseconds (injected from configuration)
     */
    @Autowired
    public ApplicationMetricsCollector(
            SystemMetricsService systemMetricsService,
            @Value("${metrics.collection.interval:60000}") long collectionInterval) {
        this.systemMetricsService = systemMetricsService;
        this.collectionInterval = collectionInterval;
        
        // Initialize JMX beans for metric collection
        this.memoryMXBean = ManagementFactory.getMemoryMXBean();
        this.osMXBean = ManagementFactory.getOperatingSystemMXBean();
        this.threadMXBean = ManagementFactory.getThreadMXBean();
    }

    /**
     * Initialize the metrics collector and start scheduled collection.
     */
    @PostConstruct
    public void initialize() {
        LOGGER.info("Initializing ApplicationMetricsCollector with collection interval: " + collectionInterval + " ms");
        scheduleMetricsCollection();
    }

    /**
     * Collects application-specific metrics and updates the SystemMetricsService.
     * This method gathers various metrics including memory usage, CPU utilization,
     * thread counts, and other application-specific metrics.
     */
    public void collectApplicationMetrics() {
        try {
            LOGGER.fine("Collecting application metrics...");
            
            // Collect memory metrics
            Map<String, Long> memoryMetrics = getMemoryMetrics();
            for (Map.Entry<String, Long> entry : memoryMetrics.entrySet()) {
                systemMetricsService.recordMetric("app." + entry.getKey(), entry.getValue());
            }
            
            // Collect CPU metrics
            Map<String, Double> cpuMetrics = getCpuMetrics();
            for (Map.Entry<String, Double> entry : cpuMetrics.entrySet()) {
                systemMetricsService.recordMetric("app." + entry.getKey(), entry.getValue());
            }
            
            // Collect thread metrics
            systemMetricsService.recordMetric("app.threads.count", threadMXBean.getThreadCount());
            systemMetricsService.recordMetric("app.threads.daemon", threadMXBean.getDaemonThreadCount());
            systemMetricsService.recordMetric("app.threads.peak", threadMXBean.getPeakThreadCount());
            
            // TODO: Add more application-specific metrics as needed
            
            LOGGER.fine("Application metrics collection completed");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error collecting application metrics", e);
            // FIXME: Consider better error handling strategy - maybe retry or alert mechanism
        }
    }

    /**
     * Schedules periodic metrics collection based on the configured interval.
     * Uses a ScheduledExecutorService to run the collection task.
     */
    public void scheduleMetricsCollection() {
        try {
            // Shutdown existing executor if it exists
            if (executorService != null && !executorService.isShutdown()) {
                executorService.shutdown();
            }
            
            // Create new executor service
            executorService = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread thread = new Thread(r, "metrics-collector-thread");
                thread.setDaemon(true);
                return thread;
            });
            
            // Schedule periodic metrics collection
            executorService.scheduleAtFixedRate(
                this::collectApplicationMetrics,
                0,  // initial delay
                collectionInterval,  // period
                TimeUnit.MILLISECONDS
            );
            
            LOGGER.info("Metrics collection scheduled at fixed rate of " + collectionInterval + " ms");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to schedule metrics collection", e);
            throw new RuntimeException("Failed to initialize metrics collection", e);
        }
    }

    /**
     * Returns memory usage metrics including heap and non-heap memory.
     *
     * @return Map containing memory metrics with names as keys and values in bytes
     */
    public Map<String, Long> getMemoryMetrics() {
        Map<String, Long> metrics = new HashMap<>();
        
        // Heap memory metrics
        metrics.put("memory.heap.used", memoryMXBean.getHeapMemoryUsage().getUsed());
        metrics.put("memory.heap.committed", memoryMXBean.getHeapMemoryUsage().getCommitted());
        metrics.put("memory.heap.max", memoryMXBean.getHeapMemoryUsage().getMax());
        
        // Non-heap memory metrics
        metrics.put("memory.nonheap.used", memoryMXBean.getNonHeapMemoryUsage().getUsed());
        metrics.put("memory.nonheap.committed", memoryMXBean.getNonHeapMemoryUsage().getCommitted());
        
        // Calculate heap usage percentage (guard against division by zero)
        long maxHeap = memoryMXBean.getHeapMemoryUsage().getMax();
        if (maxHeap > 0) {
            double usagePercentage = (double) memoryMXBean.getHeapMemoryUsage().getUsed() / maxHeap * 100.0;
            metrics.put("memory.heap.usage_percentage", Math.round(usagePercentage));
        } else {
            metrics.put("memory.heap.usage_percentage", 0L);
        }
        
        return metrics;
    }

    /**
     * Returns CPU usage metrics including system load and CPU time.
     *
     * @return Map containing CPU metrics with names as keys and values as percentages or times
     */
    public Map<String, Double> getCpuMetrics() {
        Map<String, Double> metrics = new HashMap<>();
        
        // System load average (may be -1.0 if not available)
        double systemLoadAvg = osMXBean.getSystemLoadAverage();
        if (systemLoadAvg >= 0) {
            metrics.put("cpu.system.load_average", systemLoadAvg);
        } else {
            metrics.put("cpu.system.load_average", 0.0);
            // FIXME: Find alternative way to get system load on platforms that don't support getSystemLoadAverage
        }
        
        // Available processors
        metrics.put("cpu.available_processors", (double) osMXBean.getAvailableProcessors());
        
        // Try to get CPU usage percentage if available
        if (osMXBean instanceof com.sun.management.OperatingSystemMXBean) {
            com.sun.management.OperatingSystemMXBean sunOSBean = 
                (com.sun.management.OperatingSystemMXBean) osMXBean;
            
            try {
                // This is a Sun/Oracle JVM specific API
                double cpuLoad = sunOSBean.getProcessCpuLoad() * 100.0;
                if (cpuLoad >= 0) {
                    metrics.put("cpu.process.load", cpuLoad);
                }
                
                double systemCpuLoad = sunOSBean.getSystemCpuLoad() * 100.0;
                if (systemCpuLoad >= 0) {
                    metrics.put("cpu.system.load", systemCpuLoad);
                }
                
                // CPU time in nanoseconds
                long cpuTime = sunOSBean.getProcessCpuTime();
                metrics.put("cpu.process.time_ns", (double) cpuTime);
                
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to collect some CPU metrics", e);
                // Continue with metrics collection despite partial failure
            }
        }
        
        return metrics;
    }
    
    /**
     * Stops the metrics collection scheduler.
     * Should be called when the application is shutting down.
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            try {
                LOGGER.info("Shutting down metrics collector");
                executorService.shutdown();
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                LOGGER.log(Level.WARNING, "Interrupted while shutting down metrics collector", e);
                Thread.currentThread().interrupt();
            }
        }
    }
}