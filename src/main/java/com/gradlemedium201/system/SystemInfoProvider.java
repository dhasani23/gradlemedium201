package com.gradlemedium201.system;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Component for providing system information and environment details.
 * This class gathers and caches various system properties and environment
 * information for diagnostic and monitoring purposes.
 */
public class SystemInfoProvider {

    // System properties cache
    private Properties systemProperties;
    
    // Environment information cache
    private Map<String, String> environmentInfo;

    /**
     * Constructor initializes the system properties and environment information.
     */
    public SystemInfoProvider() {
        refreshSystemInfo();
    }

    /**
     * Returns comprehensive system information including JVM, OS, and memory details.
     * 
     * @return Map containing consolidated system information
     */
    public Map<String, Object> getSystemInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        
        // Add JVM information
        info.put("jvm", getJvmInfo());
        
        // Add OS information
        info.put("os", getOsInfo());
        
        // Add memory information
        info.put("memory", getMemoryInfo());
        
        // Add environment information
        info.put("environment", Collections.unmodifiableMap(environmentInfo));
        
        // Add system properties
        info.put("systemProperties", Collections.unmodifiableMap(new HashMap<>((Map) systemProperties)));
        
        return info;
    }

    /**
     * Returns detailed JVM information including version, uptime, and JVM arguments.
     * 
     * @return Map containing JVM-related information
     */
    public Map<String, Object> getJvmInfo() {
        Map<String, Object> jvmInfo = new LinkedHashMap<>();
        RuntimeMXBean runtimeMxBean = ManagementFactory.getRuntimeMXBean();
        
        jvmInfo.put("javaVersion", systemProperties.getProperty("java.version"));
        jvmInfo.put("javaVendor", systemProperties.getProperty("java.vendor"));
        jvmInfo.put("jvmName", systemProperties.getProperty("java.vm.name"));
        jvmInfo.put("jvmVersion", systemProperties.getProperty("java.vm.version"));
        jvmInfo.put("jvmVendor", systemProperties.getProperty("java.vm.vendor"));
        jvmInfo.put("startTime", runtimeMxBean.getStartTime());
        jvmInfo.put("uptime", runtimeMxBean.getUptime());
        jvmInfo.put("inputArguments", runtimeMxBean.getInputArguments());
        
        // FIXME: Some JVM arguments might contain sensitive information and should be filtered
        
        return jvmInfo;
    }

    /**
     * Returns detailed operating system information.
     * 
     * @return Map containing OS-related information
     */
    public Map<String, Object> getOsInfo() {
        Map<String, Object> osInfo = new LinkedHashMap<>();
        OperatingSystemMXBean osMxBean = ManagementFactory.getOperatingSystemMXBean();
        
        osInfo.put("name", systemProperties.getProperty("os.name"));
        osInfo.put("version", systemProperties.getProperty("os.version"));
        osInfo.put("arch", systemProperties.getProperty("os.arch"));
        osInfo.put("availableProcessors", osMxBean.getAvailableProcessors());
        osInfo.put("systemLoadAverage", osMxBean.getSystemLoadAverage());
        
        // Get additional OS-specific information if available
        // TODO: Add support for collecting additional OS metrics for monitoring purposes
        
        return osInfo;
    }

    /**
     * Returns memory usage information including heap and non-heap memory.
     * 
     * @return Map containing memory-related information in bytes
     */
    public Map<String, Long> getMemoryInfo() {
        Map<String, Long> memoryInfo = new LinkedHashMap<>();
        MemoryMXBean memoryMxBean = ManagementFactory.getMemoryMXBean();
        
        // Heap memory information
        memoryInfo.put("heapInit", memoryMxBean.getHeapMemoryUsage().getInit());
        memoryInfo.put("heapUsed", memoryMxBean.getHeapMemoryUsage().getUsed());
        memoryInfo.put("heapCommitted", memoryMxBean.getHeapMemoryUsage().getCommitted());
        memoryInfo.put("heapMax", memoryMxBean.getHeapMemoryUsage().getMax());
        
        // Non-heap memory information
        memoryInfo.put("nonHeapInit", memoryMxBean.getNonHeapMemoryUsage().getInit());
        memoryInfo.put("nonHeapUsed", memoryMxBean.getNonHeapMemoryUsage().getUsed());
        memoryInfo.put("nonHeapCommitted", memoryMxBean.getNonHeapMemoryUsage().getCommitted());
        memoryInfo.put("nonHeapMax", memoryMxBean.getNonHeapMemoryUsage().getMax());
        
        // Total physical memory and free memory if accessible
        try {
            // This requires additional permissions in some environments
            // FIXME: Handle SecurityException when accessing these properties
            com.sun.management.OperatingSystemMXBean sunOsBean = 
                (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
            
            memoryInfo.put("physicalMemoryTotal", sunOsBean.getTotalPhysicalMemorySize());
            memoryInfo.put("physicalMemoryFree", sunOsBean.getFreePhysicalMemorySize());
            memoryInfo.put("swapTotal", sunOsBean.getTotalSwapSpaceSize());
            memoryInfo.put("swapFree", sunOsBean.getFreeSwapSpaceSize());
        } catch (Exception e) {
            // Unable to access com.sun.management APIs, ignore and continue
            // TODO: Consider using alternative methods for retrieving physical memory information
        }
        
        return memoryInfo;
    }

    /**
     * Refreshes cached system information.
     * This method should be called when up-to-date information is required.
     */
    public void refreshSystemInfo() {
        // Capture system properties
        systemProperties = new Properties();
        systemProperties.putAll(System.getProperties());
        
        // Capture environment variables
        environmentInfo = new HashMap<>();
        environmentInfo.putAll(System.getenv());
    }
}