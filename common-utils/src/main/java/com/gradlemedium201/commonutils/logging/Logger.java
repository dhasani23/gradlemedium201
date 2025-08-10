package com.gradlemedium201.commonutils.logging;

import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Enhanced logger wrapper around SLF4J that provides additional functionality
 * for structured logging, context management, and performance tracking.
 */
@Component
public class Logger {
    
    private final org.slf4j.Logger logger;
    
    /**
     * Creates a logger for the specified class.
     * 
     * @param clazz The class to create the logger for
     */
    public Logger(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
    }
    
    /**
     * Creates a logger with the specified name.
     * 
     * @param name The name of the logger
     */
    public Logger(String name) {
        this.logger = LoggerFactory.getLogger(name);
    }
    
    /**
     * Logs a message at INFO level.
     * 
     * @param message The message to log
     */
    public void info(String message) {
        logger.info(message);
    }
    
    /**
     * Logs a message at INFO level with context data.
     * 
     * @param message The message to log
     * @param context Map of context data to include in the log
     */
    public void info(String message, Map<String, String> context) {
        try {
            // Add context data to MDC
            if (context != null) {
                context.forEach(MDC::put);
            }
            logger.info(message);
        } finally {
            // Clean up MDC
            if (context != null) {
                context.keySet().forEach(MDC::remove);
            }
        }
    }
    
    /**
     * Logs a message at DEBUG level.
     * 
     * @param message The message to log
     */
    public void debug(String message) {
        logger.debug(message);
    }
    
    /**
     * Logs a message at DEBUG level with context data.
     * 
     * @param message The message to log
     * @param context Map of context data to include in the log
     */
    public void debug(String message, Map<String, String> context) {
        try {
            if (context != null) {
                context.forEach(MDC::put);
            }
            logger.debug(message);
        } finally {
            if (context != null) {
                context.keySet().forEach(MDC::remove);
            }
        }
    }
    
    /**
     * Logs a message at ERROR level.
     * 
     * @param message The message to log
     */
    public void error(String message) {
        logger.error(message);
    }
    
    /**
     * Logs a message at ERROR level with an exception.
     * 
     * @param message The message to log
     * @param exception The exception to include in the log
     */
    public void error(String message, Throwable exception) {
        logger.error(message, exception);
    }
    
    /**
     * Logs a message at ERROR level with context data and an exception.
     * 
     * @param message The message to log
     * @param exception The exception to include in the log
     * @param context Map of context data to include in the log
     */
    public void error(String message, Throwable exception, Map<String, String> context) {
        try {
            if (context != null) {
                context.forEach(MDC::put);
            }
            logger.error(message, exception);
        } finally {
            if (context != null) {
                context.keySet().forEach(MDC::remove);
            }
        }
    }
    
    /**
     * Logs a message at WARN level.
     * 
     * @param message The message to log
     */
    public void warn(String message) {
        logger.warn(message);
    }
    
    /**
     * Logs a message at WARN level with context data.
     * 
     * @param message The message to log
     * @param context Map of context data to include in the log
     */
    public void warn(String message, Map<String, String> context) {
        try {
            if (context != null) {
                context.forEach(MDC::put);
            }
            logger.warn(message);
        } finally {
            if (context != null) {
                context.keySet().forEach(MDC::remove);
            }
        }
    }
    
    /**
     * Sets a value in the Mapped Diagnostic Context for all subsequent log statements.
     * 
     * @param key The key for the MDC entry
     * @param value The value for the MDC entry
     */
    public void setContextValue(String key, String value) {
        MDC.put(key, value);
    }
    
    /**
     * Removes a value from the Mapped Diagnostic Context.
     * 
     * @param key The key to remove from MDC
     */
    public void removeContextValue(String key) {
        MDC.remove(key);
    }
    
    /**
     * Clears all values from the Mapped Diagnostic Context.
     */
    public void clearContext() {
        MDC.clear();
    }
}