package com.gradlemedium201.health;

import com.gradlemedium201.integration.ModuleIntegrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.RuntimeMXBean;
import java.util.HashMap;
import java.util.Map;

/**
 * Custom health indicator for monitoring application health status.
 * This class provides detailed health information about the application
 * including module status and system metrics.
 */
@Component
public class ApplicationHealthIndicator implements HealthIndicator {

    private final ModuleIntegrationService moduleIntegrationService;

    @Autowired
    public ApplicationHealthIndicator(ModuleIntegrationService moduleIntegrationService) {
        this.moduleIntegrationService = moduleIntegrationService;
    }

    /**
     * Returns the overall health status of the application.
     * Health status is determined by checking module health and collecting
     * system metrics.
     *
     * @return Health object with status and details
     */
    @Override
    public Health health() {
        boolean modulesHealthy = checkModulesHealth();
        
        if (modulesHealthy) {
            return Health.up()
                    .withDetails(getApplicationMetrics())
                    .build();
        } else {
            return Health.down()
                    .withDetail("error", "One or more modules are not healthy")
                    .withDetails(getApplicationMetrics())
                    .build();
        }
    }

    /**
     * Checks if all modules are healthy by querying the ModuleIntegrationService.
     * 
     * @return true if all modules are healthy, false otherwise
     */
    public boolean checkModulesHealth() {
        try {
            // Get status of all modules from integration service
            Map<String, Boolean> moduleStatuses = moduleIntegrationService.getModuleStatuses();
            
            // Check if any module is unhealthy
            for (Map.Entry<String, Boolean> entry : moduleStatuses.entrySet()) {
                if (!entry.getValue()) {
                    // FIXME: Add more detailed diagnostics for unhealthy modules
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            // TODO: Implement better error handling with specific recovery strategies
            return false;
        }
    }

    /**
     * Collects and returns application metrics for health reporting.
     * Includes memory usage, uptime, thread count, and other system metrics.
     *
     * @return Map containing application metrics
     */
    public Map<String, Object> getApplicationMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        // Get memory metrics
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        long heapMemoryUsed = memoryBean.getHeapMemoryUsage().getUsed();
        long heapMemoryMax = memoryBean.getHeapMemoryUsage().getMax();
        
        // Get runtime metrics
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        long uptime = runtimeBean.getUptime();
        
        // Get thread metrics
        int threadCount = ManagementFactory.getThreadMXBean().getThreadCount();
        
        // Add metrics to map
        metrics.put("heap.used", heapMemoryUsed);
        metrics.put("heap.max", heapMemoryMax);
        metrics.put("heap.usage_percentage", (double) heapMemoryUsed / heapMemoryMax * 100);
        metrics.put("uptime.ms", uptime);
        metrics.put("uptime.seconds", uptime / 1000);
        metrics.put("threads.count", threadCount);
        
        try {
            // Add module-specific metrics
            // TODO: Enhance with more granular module-specific metrics
            metrics.put("modules.count", moduleIntegrationService.getModuleCount());
            metrics.put("modules.active", moduleIntegrationService.getActiveModuleCount());
        } catch (Exception e) {
            // In case of error, add error information to metrics
            metrics.put("modules.error", e.getMessage());
        }
        
        return metrics;
    }
}