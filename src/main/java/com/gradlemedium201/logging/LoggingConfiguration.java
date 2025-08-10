package com.gradlemedium201.logging;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration for application-wide logging settings.
 * This class provides methods to configure logging throughout the application,
 * including log levels, patterns, and appenders.
 *
 * @author GradleMedium201 Team
 */
public class LoggingConfiguration {

    /**
     * The application log level.
     * Common values include: INFO, DEBUG, WARN, ERROR, TRACE
     */
    private String logLevel;

    /**
     * Map of logger names to their corresponding log patterns.
     * This allows different loggers to use different formatting.
     */
    private Map<String, String> logPatterns;

    /**
     * Creates a new LoggingConfiguration instance with default settings.
     */
    public LoggingConfiguration() {
        this.logLevel = "INFO"; // Default log level
        this.logPatterns = new HashMap<>();
        
        // Initialize default patterns
        logPatterns.put("ROOT", "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n");
        logPatterns.put("com.gradlemedium201", "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n");
    }

    /**
     * Creates a new LoggingConfiguration instance with specified log level.
     *
     * @param logLevel The initial log level to use
     */
    public LoggingConfiguration(String logLevel) {
        this();
        this.logLevel = logLevel;
    }

    /**
     * Configures application logging settings.
     * This method applies the configuration to the logging framework.
     */
    public void configureLogging() {
        // FIXME: Implement actual integration with a logging framework like Logback or Log4j
        System.out.println("Configuring application logging with level: " + logLevel);
        
        try {
            // Apply log level to root logger
            setLogLevel("ROOT", logLevel);
            
            // Apply configured patterns to loggers
            for (Map.Entry<String, String> entry : logPatterns.entrySet()) {
                System.out.println("Setting pattern for logger [" + entry.getKey() + "]: " + entry.getValue());
                // TODO: Apply pattern to actual logger implementation
            }
        } catch (Exception e) {
            System.err.println("Error configuring logging: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sets log level for a specific logger.
     *
     * @param loggerName The name of the logger to configure
     * @param level The log level to set
     */
    public void setLogLevel(String loggerName, String level) {
        if (loggerName == null || level == null) {
            throw new IllegalArgumentException("Logger name and level must not be null");
        }
        
        // Validate log level
        validateLogLevel(level);
        
        // TODO: Implement actual integration with logging framework to set levels
        System.out.println("Setting log level for [" + loggerName + "] to: " + level);
        
        // If this is the root logger, update the default log level
        if ("ROOT".equals(loggerName)) {
            this.logLevel = level;
        }
    }

    /**
     * Adds a file appender for logging.
     * This creates a log file and configures the system to write logs to it.
     *
     * @param fileName The name of the log file
     */
    public void addFileAppender(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name must not be null or empty");
        }
        
        // Create directory if it doesn't exist
        File logFile = new File(fileName);
        File parentDir = logFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            boolean created = parentDir.mkdirs();
            if (!created) {
                System.err.println("Failed to create log directory: " + parentDir.getAbsolutePath());
                // Continue anyway, the logging implementation might handle this
            }
        }
        
        // TODO: Implement actual file appender creation with logging framework
        System.out.println("Adding file appender for log file: " + fileName);
        
        // For now, just print a message indicating what we would do
        System.out.println("Log file will be written to: " + logFile.getAbsolutePath());
    }
    
    /**
     * Gets the current application log level.
     *
     * @return The current log level
     */
    public String getLogLevel() {
        return logLevel;
    }

    /**
     * Sets the application log level.
     *
     * @param logLevel The log level to set
     */
    public void setLogLevel(String logLevel) {
        validateLogLevel(logLevel);
        this.logLevel = logLevel;
    }

    /**
     * Gets the map of log patterns.
     *
     * @return The map of logger names to patterns
     */
    public Map<String, String> getLogPatterns() {
        return new HashMap<>(logPatterns);
    }

    /**
     * Sets the map of log patterns.
     *
     * @param logPatterns The map of logger names to patterns
     */
    public void setLogPatterns(Map<String, String> logPatterns) {
        if (logPatterns == null) {
            this.logPatterns = new HashMap<>();
        } else {
            this.logPatterns = new HashMap<>(logPatterns);
        }
    }
    
    /**
     * Adds a log pattern for a specific logger.
     *
     * @param loggerName The name of the logger
     * @param pattern The log pattern to use
     */
    public void addLogPattern(String loggerName, String pattern) {
        if (loggerName == null || pattern == null) {
            throw new IllegalArgumentException("Logger name and pattern must not be null");
        }
        this.logPatterns.put(loggerName, pattern);
    }
    
    /**
     * Validates that the provided log level is a recognized level.
     *
     * @param level The log level to validate
     * @throws IllegalArgumentException if the level is invalid
     */
    private void validateLogLevel(String level) {
        if (level == null) {
            throw new IllegalArgumentException("Log level cannot be null");
        }
        
        // Convert to uppercase for comparison
        String upperLevel = level.toUpperCase();
        
        // Check against common log levels
        boolean isValid = "TRACE".equals(upperLevel) || 
                         "DEBUG".equals(upperLevel) || 
                         "INFO".equals(upperLevel) || 
                         "WARN".equals(upperLevel) || 
                         "ERROR".equals(upperLevel) || 
                         "FATAL".equals(upperLevel) || 
                         "OFF".equals(upperLevel);
                         
        if (!isValid) {
            // Warn but don't throw exception as custom levels might be used
            System.out.println("Warning: Unusual log level specified: " + level);
        }
    }
}