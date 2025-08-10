package com.gradlemedium201.configuration.cache;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Cache configuration class managing cache managers, cache stores, and caching strategies.
 * This class provides centralized configuration for application caching needs,
 * supporting custom cache creation and expiration policies.
 */
@Configuration
@EnableCaching
public class CacheConfiguration {
    
    /**
     * Spring cache manager for handling different caches
     */
    private CacheManager cacheManager;
    
    /**
     * List of predefined cache names used in the application
     */
    private List<String> cacheNames;
    
    /**
     * Default cache expiration time in seconds
     */
    @Value("${cache.default-expiration:3600}")
    private long defaultExpiration;
    
    /**
     * Constructor to initialize cache configuration
     */
    public CacheConfiguration() {
        this.cacheNames = new ArrayList<>();
        // Add default cache names
        this.cacheNames.add("users");
        this.cacheNames.add("products");
        this.cacheNames.add("configurations");
    }
    
    /**
     * Creates and configures the cache manager bean
     * 
     * @return The configured CacheManager instance
     */
    @Bean
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        
        // Set cache names
        cacheManager.setCacheNames(cacheNames);
        
        // Store the cache manager instance for later use
        this.cacheManager = cacheManager;
        
        // Apply default configuration
        for (String cacheName : cacheNames) {
            configureCacheExpiration(cacheName, defaultExpiration);
        }
        
        return cacheManager;
    }
    
    /**
     * Creates a new cache with the specified name
     * 
     * @param cacheName The name of the cache to create
     * @return The newly created Cache instance
     */
    public Cache createCache(String cacheName) {
        if (cacheManager == null) {
            // FIXME: This shouldn't happen in normal operation, but we need to handle it gracefully
            throw new IllegalStateException("Cache manager not initialized. Call cacheManager() first.");
        }
        
        if (!cacheNames.contains(cacheName)) {
            cacheNames.add(cacheName);
        }
        
        // Create new cache with default configuration
        Cache cache = new ConcurrentMapCache(cacheName);
        
        // TODO: Implement more sophisticated cache creation with additional parameters
        // such as initial capacity, load factor, etc.
        
        return cache;
    }
    
    /**
     * Configures expiration for a specific cache
     * 
     * @param cacheName The name of the cache to configure
     * @param expiration The expiration time in seconds
     */
    public void configureCacheExpiration(String cacheName, long expiration) {
        // Currently using ConcurrentMapCache which doesn't support expiration directly
        // This method serves as a placeholder for more sophisticated cache implementations
        
        // TODO: Replace with a cache implementation that supports expiration policies
        // For example, Caffeine or Ehcache can be integrated to support expiration
        
        if (cacheManager == null || !cacheNames.contains(cacheName)) {
            // Add cache name if it doesn't exist
            if (!cacheNames.contains(cacheName)) {
                cacheNames.add(cacheName);
            }
            
            // Log a warning but don't fail - cache may not be initialized yet
            System.out.println("Warning: Cache manager not initialized or cache doesn't exist: " + cacheName);
            return;
        }
        
        // For demonstration purposes, we'll just log the expiration setting
        System.out.println("Setting expiration for cache '" + cacheName + "' to " + expiration + " seconds");
    }
    
    /**
     * Gets the list of configured cache names
     * 
     * @return List of cache names
     */
    public List<String> getCacheNames() {
        return new ArrayList<>(cacheNames);
    }
    
    /**
     * Gets the default expiration time for caches
     * 
     * @return Default expiration time in seconds
     */
    public long getDefaultExpiration() {
        return defaultExpiration;
    }
    
    /**
     * Sets the default expiration time for all caches
     * 
     * @param defaultExpiration Default expiration time in seconds
     */
    public void setDefaultExpiration(long defaultExpiration) {
        this.defaultExpiration = defaultExpiration;
        
        // Apply new expiration to all existing caches
        for (String cacheName : cacheNames) {
            configureCacheExpiration(cacheName, defaultExpiration);
        }
    }
}