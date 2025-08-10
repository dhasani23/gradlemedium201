package com.gradlemedium201.properties;

/**
 * Configuration properties class for application settings.
 * This class holds various application-level configuration parameters
 * that can be set via properties files or environment variables.
 * 
 * @author gradlemedium201
 * @version 1.0
 */
public class ApplicationProperties {

    /**
     * Name of the application
     */
    private String applicationName;
    
    /**
     * Application version
     */
    private String version;
    
    /**
     * Current environment (dev, prod, etc.)
     */
    private String environment;
    
    /**
     * Whether metrics collection is enabled
     */
    private boolean enableMetrics;

    /**
     * Default constructor
     */
    public ApplicationProperties() {
        // Default initialization
        this.applicationName = "GradleMedium201";
        this.version = "1.0.0";
        this.environment = "dev";
        this.enableMetrics = true;
    }

    /**
     * Parameterized constructor
     * 
     * @param applicationName Name of the application
     * @param version Application version
     * @param environment Current environment (dev, prod, etc.)
     * @param enableMetrics Whether metrics collection is enabled
     */
    public ApplicationProperties(String applicationName, String version, String environment, boolean enableMetrics) {
        this.applicationName = applicationName;
        this.version = version;
        this.environment = environment;
        this.enableMetrics = enableMetrics;
    }

    /**
     * Returns the application name
     * 
     * @return String application name
     */
    public String getApplicationName() {
        return applicationName;
    }

    /**
     * Sets the application name
     * 
     * @param applicationName The name to set
     */
    public void setApplicationName(String applicationName) {
        if (applicationName == null || applicationName.trim().isEmpty()) {
            // FIXME: Consider using a more specific exception type
            throw new IllegalArgumentException("Application name cannot be null or empty");
        }
        this.applicationName = applicationName;
    }

    /**
     * Returns the application version
     * 
     * @return String version
     */
    public String getVersion() {
        return version;
    }

    /**
     * Sets the application version
     * 
     * @param version The version to set
     */
    public void setVersion(String version) {
        // TODO: Add version format validation (e.g., semantic versioning)
        this.version = version;
    }

    /**
     * Returns the current environment
     * 
     * @return String environment
     */
    public String getEnvironment() {
        return environment;
    }

    /**
     * Sets the current environment
     * 
     * @param environment The environment to set
     */
    public void setEnvironment(String environment) {
        // Validate environment value
        if (environment != null) {
            // Convert to lowercase for consistent environment naming
            String normalizedEnv = environment.toLowerCase();
            
            // TODO: Consider using an enum or constants for valid environments
            if (!normalizedEnv.equals("dev") && 
                !normalizedEnv.equals("test") && 
                !normalizedEnv.equals("staging") && 
                !normalizedEnv.equals("prod")) {
                
                // Log a warning but still accept the value
                System.out.println("Warning: Unexpected environment value: " + environment);
            }
            
            this.environment = normalizedEnv;
        } else {
            this.environment = "dev"; // Default to dev if null
        }
    }

    /**
     * Returns whether metrics are enabled
     * 
     * @return boolean true if metrics are enabled, false otherwise
     */
    public boolean isMetricsEnabled() {
        return enableMetrics;
    }

    /**
     * Sets whether metrics collection is enabled
     * 
     * @param enableMetrics The value to set
     */
    public void setEnableMetrics(boolean enableMetrics) {
        this.enableMetrics = enableMetrics;
    }

    /**
     * Returns a string representation of the ApplicationProperties
     * 
     * @return String representation of this object
     */
    @Override
    public String toString() {
        return "ApplicationProperties{" +
                "applicationName='" + applicationName + '\'' +
                ", version='" + version + '\'' +
                ", environment='" + environment + '\'' +
                ", enableMetrics=" + enableMetrics +
                '}';
    }
    
    /**
     * Determines if the current environment is production
     * 
     * @return boolean true if the environment is production, false otherwise
     */
    public boolean isProductionEnvironment() {
        return "prod".equals(environment);
    }
    
    /**
     * Determines if the current environment is development
     * 
     * @return boolean true if the environment is development, false otherwise
     */
    public boolean isDevelopmentEnvironment() {
        return "dev".equals(environment);
    }
    
    /**
     * Creates a new instance with default values for testing
     * 
     * @return ApplicationProperties instance with test values
     */
    public static ApplicationProperties createTestInstance() {
        return new ApplicationProperties("TestApp", "1.0-TEST", "test", false);
    }
}