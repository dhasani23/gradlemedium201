package com.gradlemedium201.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Main application configuration class that enables auto-configuration and component scanning.
 * This class serves as the central configuration point for the application and provides
 * essential application information.
 * 
 * @author gradlemedium201
 * @version 1.0
 */
@Configuration
@EnableAutoConfiguration
@ComponentScan(basePackages = {
    "com.gradlemedium201.configuration", 
    "com.gradlemedium201.business", 
    "com.gradlemedium201.web", 
    "com.gradlemedium201.data"
})
public class ApplicationConfiguration {
    
    /**
     * Name of the application
     */
    @Value("${application.name:GradleMedium201}")
    private String applicationName;
    
    /**
     * Application version
     */
    @Value("${application.version:1.0.0}")
    private String version;
    
    /**
     * Returns application information including name and version.
     * This method provides a map containing key application metadata that can be used
     * for logging, monitoring, or displaying in UI components.
     *
     * @return Map containing application name, version and other relevant information
     */
    @Bean
    public Map<String, String> getApplicationInfo() {
        Map<String, String> appInfo = new HashMap<>();
        
        appInfo.put("name", applicationName);
        appInfo.put("version", version);
        
        // Add build timestamp if available
        String buildTimestamp = System.getProperty("build.timestamp");
        if (buildTimestamp != null && !buildTimestamp.isEmpty()) {
            appInfo.put("buildTimestamp", buildTimestamp);
        }
        
        // Add environment information
        String activeProfile = System.getProperty("spring.profiles.active");
        if (activeProfile != null && !activeProfile.isEmpty()) {
            appInfo.put("environment", activeProfile);
        }
        
        // FIXME: Consider adding more metadata like Java version, OS info
        
        return Collections.unmodifiableMap(appInfo);
    }
    
    /**
     * Configures component scanning for the application.
     * This method can be used to programmatically configure component scanning
     * beyond what's defined by annotations.
     * 
     * TODO: Add support for custom scanning based on profiles
     */
    public void componentScan() {
        // Default component scanning is already configured via annotations
        // This method allows for programmatic extension if needed in the future
        
        // Example of how this might be used:
        // if (environmentDetector.isDevelopment()) {
        //     // Add development-specific configurations
        // } else if (environmentDetector.isProduction()) {
        //     // Add production-specific configurations
        // }
    }
}