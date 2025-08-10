package com.gradlemedium201.profile;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service for managing application profiles and environment-specific settings.
 * This class provides functionality to handle multiple application profiles,
 * load their configurations, and switch between them at runtime.
 * 
 * A profile represents a specific environment configuration (e.g., dev, test, prod)
 * with its own properties and settings.
 */
public class ApplicationProfileManager {
    
    private static final Logger LOGGER = Logger.getLogger(ApplicationProfileManager.class.getName());
    
    // Default profile configuration directory
    private static final String DEFAULT_CONFIG_DIR = "config/profiles";
    
    // Set of currently active profiles
    private final Set<String> activeProfiles;
    
    // Configuration for each profile
    private final Map<String, Properties> profileConfigurations;
    
    // Path to the profile configuration directory
    private final String configDir;
    
    /**
     * Default constructor. Uses the default configuration directory.
     */
    public ApplicationProfileManager() {
        this(DEFAULT_CONFIG_DIR);
    }
    
    /**
     * Constructor with custom configuration directory.
     * 
     * @param configDir The directory containing profile configurations
     */
    public ApplicationProfileManager(String configDir) {
        this.configDir = configDir;
        this.activeProfiles = new HashSet<>();
        this.profileConfigurations = new HashMap<>();
        
        // Default profile is always active
        this.activeProfiles.add("default");
    }
    
    /**
     * Returns the set of currently active profiles.
     * 
     * @return An unmodifiable set of active profile names
     */
    public Set<String> getActiveProfiles() {
        return Collections.unmodifiableSet(activeProfiles);
    }
    
    /**
     * Checks if a specific profile is currently active.
     * 
     * @param profileName The name of the profile to check
     * @return true if the profile is active, false otherwise
     */
    public boolean isProfileActive(String profileName) {
        if (profileName == null || profileName.trim().isEmpty()) {
            return false;
        }
        return activeProfiles.contains(profileName);
    }
    
    /**
     * Loads configuration for a specific profile. If the configuration is already loaded,
     * returns the cached version unless forced to reload.
     * 
     * @param profileName The name of the profile to load
     * @return The properties for the requested profile
     */
    public Properties loadProfileConfiguration(String profileName) {
        return loadProfileConfiguration(profileName, false);
    }
    
    /**
     * Loads configuration for a specific profile with option to force reload.
     * 
     * @param profileName The name of the profile to load
     * @param forceReload Whether to force reload even if already cached
     * @return The properties for the requested profile
     */
    public Properties loadProfileConfiguration(String profileName, boolean forceReload) {
        if (profileName == null || profileName.trim().isEmpty()) {
            throw new IllegalArgumentException("Profile name cannot be null or empty");
        }
        
        // Return cached configuration if available and not forced to reload
        if (!forceReload && profileConfigurations.containsKey(profileName)) {
            return profileConfigurations.get(profileName);
        }
        
        // Load profile configuration from file
        Properties properties = new Properties();
        Path configPath = Paths.get(configDir, profileName + ".properties");
        
        // Check if the profile configuration file exists
        if (Files.exists(configPath)) {
            try (InputStream input = new FileInputStream(configPath.toFile())) {
                properties.load(input);
                profileConfigurations.put(profileName, properties);
                LOGGER.info("Loaded configuration for profile: " + profileName);
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Failed to load configuration for profile: " + profileName, e);
                // Return empty properties in case of error
                properties = new Properties();
                profileConfigurations.put(profileName, properties);
            }
        } else {
            LOGGER.warning("Configuration file not found for profile: " + profileName);
            // Store empty properties to avoid repeatedly trying to load non-existent file
            profileConfigurations.put(profileName, properties);
        }
        
        return properties;
    }
    
    /**
     * Switches to a different profile by activating it and deactivating all others.
     * This will make the specified profile the only active one.
     * 
     * @param profileName The name of the profile to activate
     */
    public void switchProfile(String profileName) {
        if (profileName == null || profileName.trim().isEmpty()) {
            throw new IllegalArgumentException("Profile name cannot be null or empty");
        }
        
        // Load the profile configuration if not already loaded
        loadProfileConfiguration(profileName);
        
        // Clear currently active profiles (except default which is always active)
        activeProfiles.clear();
        activeProfiles.add("default");
        
        // Activate the requested profile
        activeProfiles.add(profileName);
        
        LOGGER.info("Switched to profile: " + profileName);
    }
    
    /**
     * Adds a profile to the set of active profiles without deactivating others.
     * This allows multiple profiles to be active simultaneously.
     * 
     * @param profileName The name of the profile to activate
     */
    public void activateProfile(String profileName) {
        if (profileName == null || profileName.trim().isEmpty()) {
            throw new IllegalArgumentException("Profile name cannot be null or empty");
        }
        
        // Load the profile configuration if not already loaded
        loadProfileConfiguration(profileName);
        
        // Add the profile to active profiles
        activeProfiles.add(profileName);
        
        LOGGER.info("Activated profile: " + profileName);
    }
    
    /**
     * Deactivates a specific profile.
     * 
     * @param profileName The name of the profile to deactivate
     * @return true if the profile was active and has been deactivated, false otherwise
     */
    public boolean deactivateProfile(String profileName) {
        // Cannot deactivate default profile
        if ("default".equals(profileName)) {
            LOGGER.warning("Cannot deactivate default profile");
            return false;
        }
        
        boolean removed = activeProfiles.remove(profileName);
        if (removed) {
            LOGGER.info("Deactivated profile: " + profileName);
        }
        
        return removed;
    }
    
    /**
     * Clears all profile configurations from cache.
     * This forces reload of profile properties on next access.
     */
    public void clearConfigurationCache() {
        profileConfigurations.clear();
        LOGGER.info("Cleared profile configuration cache");
    }
    
    /**
     * Gets a merged Properties object containing all properties from active profiles.
     * Properties from profiles activated later override properties from profiles activated earlier.
     * 
     * @return A Properties object with all properties from active profiles
     */
    public Properties getMergedConfiguration() {
        Properties mergedProperties = new Properties();
        
        // Apply properties from all active profiles in order
        for (String profile : activeProfiles) {
            Properties profileProps = loadProfileConfiguration(profile);
            mergedProperties.putAll(profileProps);
        }
        
        return mergedProperties;
    }
    
    /**
     * Gets a specific property value from the active profile configuration.
     * 
     * @param key The property key to look up
     * @return The property value or null if not found
     */
    public String getProperty(String key) {
        return getMergedConfiguration().getProperty(key);
    }
    
    /**
     * Gets a specific property value with a default fallback.
     * 
     * @param key The property key to look up
     * @param defaultValue Default value to return if the key is not found
     * @return The property value or the default value if not found
     */
    public String getProperty(String key, String defaultValue) {
        return getMergedConfiguration().getProperty(key, defaultValue);
    }
}