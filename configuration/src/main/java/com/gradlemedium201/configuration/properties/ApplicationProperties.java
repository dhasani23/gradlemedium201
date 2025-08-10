package com.gradlemedium201.configuration.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties class holding application-specific settings and values.
 * This class is used to bind configuration values from application.properties or
 * environment variables.
 */
@Component
@ConfigurationProperties(prefix = "application")
public class ApplicationProperties {
    
    /**
     * The name of the application
     */
    private String name;
    
    /**
     * The version of the application
     */
    private String version;
    
    /**
     * Description of the application's purpose
     */
    private String description;
    
    /**
     * Current runtime environment (dev, test, prod)
     */
    private String environment;
    
    /**
     * Flag indicating if debug mode is enabled
     */
    private boolean debug;
    
    /**
     * Default constructor
     */
    public ApplicationProperties() {
        // Default values if configuration is not provided
        this.name = "gradlemedium201";
        this.version = "1.0.0";
        this.environment = "dev";
        this.debug = false;
    }
    
    /**
     * Gets the application name
     * 
     * @return the application name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the application name
     * 
     * @param name the application name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets the application version
     * 
     * @return the application version
     */
    public String getVersion() {
        return version;
    }
    
    /**
     * Sets the application version
     * 
     * @param version the application version to set
     */
    public void setVersion(String version) {
        this.version = version;
    }
    
    /**
     * Gets the application description
     * 
     * @return the application description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Sets the application description
     * 
     * @param description the application description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Gets the current environment
     * 
     * @return the current environment (dev, test, prod)
     */
    public String getEnvironment() {
        return environment;
    }
    
    /**
     * Sets the current environment
     * 
     * @param environment the environment to set
     */
    public void setEnvironment(String environment) {
        // Validate environment value
        if (environment != null && !environment.matches("(?i)dev|test|prod")) {
            // FIXME: Consider using an enum instead of String for better type safety
            throw new IllegalArgumentException("Environment must be one of: dev, test, prod");
        }
        this.environment = environment;
    }
    
    /**
     * Checks if debug mode is enabled
     * 
     * @return true if debug mode is enabled, false otherwise
     */
    public boolean isDebug() {
        return debug;
    }
    
    /**
     * Sets the debug mode flag
     * 
     * @param debug the debug flag to set
     */
    public void setDebug(boolean debug) {
        this.debug = debug;
    }
    
    @Override
    public String toString() {
        return "ApplicationProperties{" +
                "name='" + name + '\'' +
                ", version='" + version + '\'' +
                ", description='" + description + '\'' +
                ", environment='" + environment + '\'' +
                ", debug=" + debug +
                '}';
    }
    
    // TODO: Add validation for mandatory properties during application startup
    // TODO: Add method to reload properties at runtime if needed
}