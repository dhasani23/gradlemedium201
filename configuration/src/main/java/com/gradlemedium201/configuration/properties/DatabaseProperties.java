package com.gradlemedium201.configuration.properties;

import java.util.Objects;

/**
 * Database-specific configuration properties including connection settings and pool configuration.
 * This class holds all the necessary properties to configure and connect to the database.
 * 
 * @author GradleMedium201 Team
 * @version 1.0
 */
public class DatabaseProperties {
    
    /**
     * Database connection URL
     * Format depends on the database vendor, e.g. jdbc:mysql://localhost:3306/dbname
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
     * Database driver class name
     * e.g. com.mysql.cj.jdbc.Driver for MySQL, org.postgresql.Driver for PostgreSQL
     */
    private String driverClassName;
    
    /**
     * Maximum connection pool size
     * Controls the maximum number of connections that can be created in the pool
     */
    private int maxPoolSize;
    
    /**
     * Minimum connection pool size
     * Controls the minimum number of connections that should be maintained in the pool
     */
    private int minPoolSize;
    
    /**
     * Default constructor
     */
    public DatabaseProperties() {
        // Default values
        this.maxPoolSize = 10;
        this.minPoolSize = 5;
    }
    
    /**
     * Parameterized constructor
     * 
     * @param url Database connection URL
     * @param username Database username
     * @param password Database password
     * @param driverClassName Database driver class name
     * @param maxPoolSize Maximum connection pool size
     * @param minPoolSize Minimum connection pool size
     */
    public DatabaseProperties(String url, String username, String password, String driverClassName, 
                              int maxPoolSize, int minPoolSize) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.driverClassName = driverClassName;
        this.maxPoolSize = maxPoolSize;
        this.minPoolSize = minPoolSize;
    }
    
    /**
     * Gets the database URL
     * 
     * @return The database connection URL
     */
    public String getUrl() {
        return url;
    }
    
    /**
     * Sets the database URL
     * 
     * @param url The database connection URL to set
     */
    public void setUrl(String url) {
        this.url = url;
    }
    
    /**
     * Gets the database username
     * 
     * @return The database username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Sets the database username
     * 
     * @param username The database username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Gets the database password
     * 
     * @return The database password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Sets the database password
     * 
     * @param password The database password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * Gets the database driver class name
     * 
     * @return The database driver class name
     */
    public String getDriverClassName() {
        return driverClassName;
    }
    
    /**
     * Sets the database driver class name
     * 
     * @param driverClassName The database driver class name to set
     */
    public void setDriverClassName(String driverClassName) {
        this.driverClassName = driverClassName;
    }
    
    /**
     * Gets the maximum connection pool size
     * 
     * @return The maximum connection pool size
     */
    public int getMaxPoolSize() {
        return maxPoolSize;
    }
    
    /**
     * Sets the maximum connection pool size
     * 
     * @param maxPoolSize The maximum connection pool size to set
     */
    public void setMaxPoolSize(int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }
    
    /**
     * Gets the minimum connection pool size
     * 
     * @return The minimum connection pool size
     */
    public int getMinPoolSize() {
        return minPoolSize;
    }
    
    /**
     * Sets the minimum connection pool size
     * 
     * @param minPoolSize The minimum connection pool size to set
     */
    public void setMinPoolSize(int minPoolSize) {
        this.minPoolSize = minPoolSize;
    }
    
    /**
     * Validates database connection properties to ensure they are properly configured.
     * Checks for null or empty values for critical connection parameters.
     * 
     * @return true if all required properties are valid, false otherwise
     */
    public boolean validateConnectionProperties() {
        // Check if URL is provided
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        
        // Check if username is provided
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        // Check if driver class name is provided
        if (driverClassName == null || driverClassName.trim().isEmpty()) {
            return false;
        }
        
        // Check if pool sizes are valid
        if (maxPoolSize <= 0 || minPoolSize <= 0 || minPoolSize > maxPoolSize) {
            return false;
        }
        
        // All validations passed
        return true;
    }
    
    /**
     * Returns a string representation of the database properties
     * Password is masked for security reasons
     */
    @Override
    public String toString() {
        return "DatabaseProperties{" +
                "url='" + url + '\'' +
                ", username='" + username + '\'' +
                ", password='********'" + // Mask password for security
                ", driverClassName='" + driverClassName + '\'' +
                ", maxPoolSize=" + maxPoolSize +
                ", minPoolSize=" + minPoolSize +
                '}';
    }
    
    /**
     * Compares this DatabaseProperties object with another object
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        DatabaseProperties that = (DatabaseProperties) o;
        
        return maxPoolSize == that.maxPoolSize &&
                minPoolSize == that.minPoolSize &&
                Objects.equals(url, that.url) &&
                Objects.equals(username, that.username) &&
                Objects.equals(password, that.password) &&
                Objects.equals(driverClassName, that.driverClassName);
    }
    
    /**
     * Generates a hash code for this DatabaseProperties object
     */
    @Override
    public int hashCode() {
        return Objects.hash(url, username, password, driverClassName, maxPoolSize, minPoolSize);
    }
    
    /**
     * TODO: Add support for additional connection properties like timeout settings
     * TODO: Implement connection property encryption for sensitive data
     */
}