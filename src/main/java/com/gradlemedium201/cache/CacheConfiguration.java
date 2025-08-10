package com.gradlemedium201.cache;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cache.annotation.EnableCaching;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Configuration for application-level caching strategies.
 * This class provides centralized cache management and configuration for the application.
 * It allows for setting up different caches with varying time-to-live (TTL) values.
 */
@Configuration
@EnableCaching
public class CacheConfiguration {

    /**
     * List of cache names to be configured in the application.
     * These caches will be available for use throughout the application.
     */
    private List<String> cacheNames;
    
    /**
     * Default time-to-live for cache entries in milliseconds.
     * This value is used when no specific TTL is provided for a cache.
     */
    private long defaultTtl;
    
    /**
     * Internal storage of cache configuration parameters.
     */
    private Map<String, CacheConfig> cacheConfigurations;
    
    /**
     * Constructor initializes default values for the cache configuration.
     */
    public CacheConfiguration() {
        this.cacheNames = new ArrayList<>();
        this.defaultTtl = 3600000; // Default TTL of 1 hour
        this.cacheConfigurations = new ConcurrentHashMap<>();
    }

    /**
     * Creates and configures the cache manager with all defined caches.
     * Each cache is configured with its specified TTL or the default TTL if not specified.
     *
     * @return The configured CacheManager instance
     */
    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        List<ConcurrentMapCache> caches = new ArrayList<>();
        
        // Add each defined cache to the manager
        for (String cacheName : cacheNames) {
            ConcurrentMapCache cache = new ConcurrentMapCache(cacheName);
            caches.add(cache);
            
            // If no specific configuration exists for this cache, add one with default TTL
            if (!cacheConfigurations.containsKey(cacheName)) {
                configureCache(cacheName, defaultTtl);
            }
        }
        
        cacheManager.setCaches(caches);
        
        // TODO: Implement cache eviction based on TTL
        // FIXME: Current implementation doesn't actually enforce TTL, need to implement custom cache implementation
        
        return cacheManager;
    }
    
    /**
     * Configures a specific cache with a custom TTL value.
     * This allows different caches to have different expiration times.
     *
     * @param cacheName The name of the cache to configure
     * @param ttl The time-to-live for entries in this cache (in milliseconds)
     */
    public void configureCache(String cacheName, long ttl) {
        // Store the cache configuration
        cacheConfigurations.put(cacheName, new CacheConfig(ttl));
        
        // Add to cacheNames if not already present
        if (!cacheNames.contains(cacheName)) {
            cacheNames.add(cacheName);
        }
    }
    
    /**
     * Returns the current cache configuration as a map.
     * This can be used for monitoring or diagnostic purposes.
     *
     * @return A map containing cache configuration details
     */
    public Map<String, Object> getCacheConfiguration() {
        Map<String, Object> config = new HashMap<>();
        config.put("defaultTtl", defaultTtl);
        
        // Add individual cache configurations
        Map<String, Object> cacheConfigs = new HashMap<>();
        for (Map.Entry<String, CacheConfig> entry : cacheConfigurations.entrySet()) {
            Map<String, Object> cacheConfig = new HashMap<>();
            cacheConfig.put("ttl", entry.getValue().getTtl());
            cacheConfigs.put(entry.getKey(), cacheConfig);
        }
        
        config.put("caches", cacheConfigs);
        return config;
    }
    
    /**
     * Sets the list of cache names.
     *
     * @param cacheNames The list of cache names to set
     */
    public void setCacheNames(List<String> cacheNames) {
        this.cacheNames = cacheNames;
    }
    
    /**
     * Gets the list of cache names.
     *
     * @return The list of configured cache names
     */
    public List<String> getCacheNames() {
        return cacheNames;
    }
    
    /**
     * Sets the default TTL for all caches that don't have a specific TTL configured.
     *
     * @param defaultTtl The default time-to-live in milliseconds
     */
    public void setDefaultTtl(long defaultTtl) {
        this.defaultTtl = defaultTtl;
    }
    
    /**
     * Gets the default TTL for caches.
     *
     * @return The default time-to-live in milliseconds
     */
    public long getDefaultTtl() {
        return defaultTtl;
    }
    
    /**
     * Inner class to represent cache configuration parameters.
     */
    private static class CacheConfig {
        private final long ttl;
        
        public CacheConfig(long ttl) {
            this.ttl = ttl;
        }
        
        public long getTtl() {
            return ttl;
        }
    }
}