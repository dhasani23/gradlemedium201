package com.gradlemedium201.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Health indicator for monitoring the health of integrated modules.
 * This component performs health checks on the registered modules and
 * provides health metrics to the Spring Boot Actuator health endpoint.
 */
@Component
public class ModuleHealthIndicator implements HealthIndicator {

    /**
     * List of module service names to check for health status.
     */
    private List<String> moduleServices;
    
    /**
     * Cache for module health status to avoid repeated checks.
     */
    private final Map<String, Boolean> moduleHealthCache;
    
    /**
     * Constructor for ModuleHealthIndicator.
     */
    public ModuleHealthIndicator() {
        this.moduleServices = new ArrayList<>();
        this.moduleHealthCache = new ConcurrentHashMap<>();
    }

    /**
     * Returns the health status of all modules.
     * This method is called by Spring Boot Actuator to determine overall health.
     *
     * @return Health object containing status and additional details
     */
    @Override
    public Health health() {
        Map<String, String> moduleStatus = getModuleStatus();
        boolean allModulesHealthy = moduleStatus.values().stream()
                .allMatch("UP"::equals);
        
        if (allModulesHealthy) {
            return Health.up()
                    .withDetails(moduleStatus)
                    .build();
        } else {
            // Identify which modules are down
            List<String> downModules = moduleStatus.entrySet().stream()
                    .filter(entry -> !"UP".equals(entry.getValue()))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
            
            return Health.down()
                    .withDetail("downModules", downModules)
                    .withDetails(moduleStatus)
                    .build();
        }
    }

    /**
     * Checks the health of a specific module.
     * This method performs the actual health check logic for a module.
     *
     * @param moduleName Name of the module to check
     * @return true if the module is healthy, false otherwise
     */
    public boolean checkModuleHealth(String moduleName) {
        // Check if we have a cached result to avoid repeated checks
        if (moduleHealthCache.containsKey(moduleName)) {
            return moduleHealthCache.get(moduleName);
        }
        
        // TODO: Implement actual module health check logic
        // This could involve:
        // 1. Checking if the module service is available
        // 2. Verifying the module is responding correctly
        // 3. Testing critical functionality of the module
        
        boolean isHealthy;
        
        try {
            // Mock implementation - in a real application, this would
            // perform actual health checks specific to each module
            
            // FIXME: Replace with actual module health check implementation
            isHealthy = !moduleName.contains("unhealthy");
            
            // Store result in cache with a TTL (handled by a scheduled task)
            moduleHealthCache.put(moduleName, isHealthy);
            
            return isHealthy;
        } catch (Exception e) {
            // Log the exception
            // FIXME: Add proper exception logging
            
            // Cache the negative result
            moduleHealthCache.put(moduleName, false);
            return false;
        }
    }

    /**
     * Returns the status of all modules.
     * This method collects health status information from all registered modules.
     *
     * @return Map containing module names and their health status
     */
    public Map<String, String> getModuleStatus() {
        Map<String, String> status = new HashMap<>();
        
        // Check each module and add its status to the result map
        for (String moduleName : moduleServices) {
            boolean isHealthy = checkModuleHealth(moduleName);
            status.put(moduleName, isHealthy ? "UP" : "DOWN");
        }
        
        // If no modules are registered, add a warning
        if (status.isEmpty()) {
            status.put("warning", "No modules registered for health checking");
        }
        
        return status;
    }
    
    /**
     * Registers a module for health checking.
     * 
     * @param moduleName Name of the module to register
     */
    public void registerModule(String moduleName) {
        if (!moduleServices.contains(moduleName)) {
            moduleServices.add(moduleName);
        }
    }
    
    /**
     * Unregisters a module from health checking.
     * 
     * @param moduleName Name of the module to unregister
     */
    public void unregisterModule(String moduleName) {
        moduleServices.remove(moduleName);
        moduleHealthCache.remove(moduleName);
    }
    
    /**
     * Clears the health status cache.
     * This forces fresh health checks on the next request.
     */
    public void clearHealthCache() {
        moduleHealthCache.clear();
    }
    
    /**
     * Sets the list of module service names to check.
     * 
     * @param moduleServices List of module names
     */
    public void setModuleServices(List<String> moduleServices) {
        this.moduleServices = new ArrayList<>(moduleServices);
        // Clear cache when module list changes
        clearHealthCache();
    }
    
    /**
     * Gets the list of module service names being checked.
     * 
     * @return List of module names
     */
    public List<String> getModuleServices() {
        return new ArrayList<>(moduleServices);
    }
}