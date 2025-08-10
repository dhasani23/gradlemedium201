package com.gradlemedium201.configuration.environment;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.AbstractEnvironment;
import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Environment detection service class that identifies the current runtime environment.
 * This service provides methods to detect the current active environment (development,
 * testing, production) and retrieve environment-specific properties.
 * 
 * @author gradlemedium201
 * @version 1.0
 */
@Service
public class EnvironmentDetector {

    /**
     * Spring environment instance used to access profiles and properties
     */
    private final Environment environment;
    
    /**
     * Map of environment identifiers with their friendly names
     */
    private final Map<String, String> environmentNames;

    /**
     * Constants for common environment profiles
     */
    public static final String DEV_PROFILE = "dev";
    public static final String TEST_PROFILE = "test";
    public static final String PROD_PROFILE = "prod";
    
    /**
     * Constructor with Spring environment dependency injection
     * 
     * @param environment the Spring Environment instance
     */
    @Autowired
    public EnvironmentDetector(Environment environment) {
        this.environment = environment;
        this.environmentNames = new HashMap<>();
        initializeEnvironmentNames();
    }
    
    /**
     * Initialize the environment names mapping
     */
    @PostConstruct
    private void initializeEnvironmentNames() {
        environmentNames.put(DEV_PROFILE, "Development");
        environmentNames.put(TEST_PROFILE, "Testing");
        environmentNames.put(PROD_PROFILE, "Production");
        // TODO: Add more environment mappings as needed
    }
    
    /**
     * Detects and returns the current environment name based on active profiles
     * 
     * @return the current environment name (friendly name if available)
     */
    public String detectEnvironment() {
        String[] activeProfiles = environment.getActiveProfiles();
        
        // If no active profiles, check default profiles
        if (activeProfiles.length == 0) {
            activeProfiles = environment.getDefaultProfiles();
        }
        
        // Look for recognized environment profiles
        for (String profile : activeProfiles) {
            if (environmentNames.containsKey(profile)) {
                return environmentNames.get(profile);
            }
        }
        
        // FIXME: This could return null if no recognized profiles are found
        // Consider adding a default or unknown environment response
        return activeProfiles.length > 0 ? activeProfiles[0] : "Unknown";
    }
    
    /**
     * Checks if the application is running in development environment
     * 
     * @return true if running in development environment
     */
    public boolean isDevelopment() {
        return Arrays.asList(environment.getActiveProfiles()).contains(DEV_PROFILE);
    }
    
    /**
     * Checks if the application is running in production environment
     * 
     * @return true if running in production environment
     */
    public boolean isProduction() {
        return Arrays.asList(environment.getActiveProfiles()).contains(PROD_PROFILE);
    }
    
    /**
     * Checks if the application is running in testing environment
     * 
     * @return true if running in testing environment
     */
    public boolean isTest() {
        return Arrays.asList(environment.getActiveProfiles()).contains(TEST_PROFILE);
    }
    
    /**
     * Returns environment-specific properties as a Map
     * 
     * @return Map of property names to their values
     */
    public Map<String, Object> getEnvironmentProperties() {
        Map<String, Object> properties = new HashMap<>();
        
        // Get property sources
        if (environment instanceof AbstractEnvironment) {
            MutablePropertySources propertySources = ((AbstractEnvironment) environment).getPropertySources();
            
            // Extract properties from each source
            StreamSupport.stream(propertySources.spliterator(), false)
                .filter(propertySource -> propertySource instanceof EnumerablePropertySource)
                .map(propertySource -> ((EnumerablePropertySource<?>) propertySource).getPropertyNames())
                .flatMap(Arrays::stream)
                .distinct()
                .forEach(key -> {
                    try {
                        // Only add non-sensitive properties (avoid passwords, keys, etc.)
                        if (!isSensitiveProperty(key)) {
                            properties.put(key, environment.getProperty(key));
                        }
                    } catch (Exception e) {
                        // Log error or silently skip problem properties
                        // TODO: Add proper logging
                    }
                });
        }
        
        return properties;
    }
    
    /**
     * Check if a property is sensitive and should not be exposed
     * 
     * @param propertyName the property name to check
     * @return true if the property is sensitive
     */
    private boolean isSensitiveProperty(String propertyName) {
        String lowerCaseName = propertyName.toLowerCase();
        return lowerCaseName.contains("password") || 
               lowerCaseName.contains("secret") || 
               lowerCaseName.contains("key") ||
               lowerCaseName.contains("token");
    }
    
    /**
     * Gets the current active profiles
     * 
     * @return array of active profile names
     */
    public String[] getActiveProfiles() {
        return environment.getActiveProfiles();
    }
    
    /**
     * Get environment property value with type conversion
     * 
     * @param key the property key
     * @param targetType the target type for conversion
     * @param defaultValue the default value if property is not found
     * @param <T> the target type
     * @return the property value converted to target type or default value
     */
    public <T> T getProperty(String key, Class<T> targetType, T defaultValue) {
        return environment.getProperty(key, targetType, defaultValue);
    }
}