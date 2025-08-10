package com.gradlemedium201.configuration.profile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Conditional;
import org.springframework.core.env.Environment;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Profile-specific configuration class handling different environment settings.
 * This class provides functionality to manage Spring profiles and configure
 * beans based on active profiles.
 * 
 * @author GradleMedium201
 */
@Configuration
public class ProfileConfiguration {
    
    private static final Logger logger = Logger.getLogger(ProfileConfiguration.class.getName());
    
    @Autowired
    private Environment environment;
    
    private String[] activeProfiles;
    
    /**
     * Returns the currently active profiles.
     * 
     * @return array of active profile names
     */
    public String[] getActiveProfiles() {
        if (activeProfiles == null) {
            activeProfiles = environment.getActiveProfiles();
            
            // If no active profiles are explicitly set, return default profiles
            if (activeProfiles.length == 0) {
                activeProfiles = environment.getDefaultProfiles();
            }
            
            logger.info("Active profiles: " + Arrays.toString(activeProfiles));
        }
        return activeProfiles;
    }
    
    /**
     * Checks if a specific profile is active.
     * 
     * @param profile the profile name to check
     * @return true if the profile is active, false otherwise
     */
    public boolean isProfileActive(String profile) {
        if (profile == null || profile.isEmpty()) {
            return false;
        }
        
        String[] profiles = getActiveProfiles();
        return Arrays.stream(profiles).anyMatch(p -> p.equalsIgnoreCase(profile));
    }
    
    /**
     * Configures beans based on active profiles.
     * This method sets up different beans depending on which profiles are active.
     * 
     * FIXME: Consider using Spring's @Profile annotation instead of programmatic detection
     * for cleaner bean configuration
     */
    public void configureProfileSpecificBeans() {
        logger.info("Configuring profile-specific beans");
        
        // Check for development profile
        if (isProfileActive("dev")) {
            configureDevelopmentBeans();
        }
        
        // Check for test profile
        if (isProfileActive("test")) {
            configureTestBeans();
        }
        
        // Check for production profile
        if (isProfileActive("prod")) {
            configureProductionBeans();
        }
        
        // TODO: Add support for custom profiles
    }
    
    /**
     * Provides a map of profile-specific settings which can be used
     * throughout the application to adjust behavior based on the active profile.
     * 
     * @return Map containing profile-specific configuration settings
     */
    @Bean
    public Map<String, Object> profileSettings() {
        Map<String, Object> settings = new HashMap<>();
        
        if (isProfileActive("dev")) {
            settings.put("cacheEnabled", false);
            settings.put("debugMode", true);
            settings.put("logLevel", "DEBUG");
        } else if (isProfileActive("test")) {
            settings.put("cacheEnabled", true);
            settings.put("debugMode", true);
            settings.put("logLevel", "INFO");
        } else if (isProfileActive("prod")) {
            settings.put("cacheEnabled", true);
            settings.put("debugMode", false);
            settings.put("logLevel", "WARN");
        } else {
            // Default settings
            settings.put("cacheEnabled", false);
            settings.put("debugMode", false);
            settings.put("logLevel", "INFO");
        }
        
        return settings;
    }
    
    /**
     * Configures development environment specific beans.
     */
    private void configureDevelopmentBeans() {
        logger.info("Setting up development environment beans");
        // Development-specific bean configuration would go here
    }
    
    /**
     * Configures test environment specific beans.
     */
    private void configureTestBeans() {
        logger.info("Setting up test environment beans");
        // Test-specific bean configuration would go here
    }
    
    /**
     * Configures production environment specific beans.
     */
    private void configureProductionBeans() {
        logger.info("Setting up production environment beans");
        // Production-specific bean configuration would go here
    }
}