package com.gradlemedium201.properties;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration properties for database connection settings.
 * Contains database connection parameters and pool configuration settings.
 * 
 * This class is responsible for storing and validating database configuration 
 * parameters used throughout the application.
 */
public class DatabaseProperties {

    /**
     * Database connection URL
     */
    private String url;

    /**
     * Database username for authentication
     */
    private String username;

    /**
     * Database password for authentication
     */
    private String password;

    /**
     * Database driver class name used for establishing connections
     */
    private String driverClassName;

    /**
     * Maximum connection pool size
     * Default value is 10 connections
     */
    private int maxPoolSize = 10;

    /**
     * Default constructor
     */
    public DatabaseProperties() {
        // Default constructor
    }

    /**
     * Parameterized constructor with essential connection parameters
     *
     * @param url Database connection URL
     * @param username Database username
     * @param password Database password
     * @param driverClassName Database driver class name
     */
    public DatabaseProperties(String url, String username, String password, String driverClassName) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.driverClassName = driverClassName;
    }

    /**
     * Get the database connection URL
     * 
     * @return Database connection URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Set the database connection URL
     * 
     * @param url Database connection URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Get database username
     * 
     * @return Database username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Set database username
     * 
     * @param username Database username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Get database password
     * 
     * @return Database password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Set database password
     * 
     * @param password Database password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Get database driver class name
     * 
     * @return Database driver class name
     */
    public String getDriverClassName() {
        return driverClassName;
    }

    /**
     * Set database driver class name
     * 
     * @param driverClassName Database driver class name
     */
    public void setDriverClassName(String driverClassName) {
        this.driverClassName = driverClassName;
    }

    /**
     * Get maximum connection pool size
     * 
     * @return Maximum connection pool size
     */
    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    /**
     * Set maximum connection pool size
     * 
     * @param maxPoolSize Maximum connection pool size
     */
    public void setMaxPoolSize(int maxPoolSize) {
        // Ensure pool size is at least 1
        if (maxPoolSize < 1) {
            // FIXME: Consider throwing IllegalArgumentException instead of silently fixing the value
            this.maxPoolSize = 1;
        } else {
            this.maxPoolSize = maxPoolSize;
        }
    }

    /**
     * Returns the database connection URL.
     * This method is provided for better semantic clarity when configuring
     * the database connection.
     * 
     * @return Database connection URL
     */
    public String getConnectionUrl() {
        return url;
    }

    /**
     * Validates database configuration to ensure all required properties are set.
     * 
     * @return true if configuration is valid, false otherwise
     */
    public boolean validateConfiguration() {
        // Check if essential fields are present
        boolean isValid = url != null && !url.trim().isEmpty() &&
                         username != null && !username.trim().isEmpty() &&
                         password != null &&
                         driverClassName != null && !driverClassName.trim().isEmpty();
        
        // Additional validation could be added here
        // TODO: Add more specific validation for different database types
        // TODO: Add URL format validation based on driver class
        
        return isValid;
    }

    /**
     * Returns connection pool configuration as a map of settings.
     * This method aggregates all connection pool related properties into a 
     * map for easy consumption by connection pool providers.
     * 
     * @return Map containing connection pool configuration properties
     */
    public Map<String, Object> getPoolConfiguration() {
        Map<String, Object> poolConfig = new HashMap<>();
        
        poolConfig.put("maxPoolSize", maxPoolSize);
        poolConfig.put("url", url);
        poolConfig.put("username", username);
        poolConfig.put("password", password);
        poolConfig.put("driverClassName", driverClassName);
        
        // Add additional default pool configuration
        poolConfig.put("autoCommit", true);
        poolConfig.put("connectionTimeout", 30000);
        poolConfig.put("idleTimeout", 600000);
        poolConfig.put("minimumIdle", 5);
        poolConfig.put("poolName", "DatabaseConnectionPool");
        
        // TODO: Add support for custom pool properties
        
        return poolConfig;
    }
    
    @Override
    public String toString() {
        // Security: Don't include password in toString
        return "DatabaseProperties{" +
               "url='" + url + '\'' +
               ", username='" + username + '\'' +
               ", password='[PROTECTED]'" +
               ", driverClassName='" + driverClassName + '\'' +
               ", maxPoolSize=" + maxPoolSize +
               '}';
    }
}