package com.gradlemedium201.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Centralized service for handling and logging application errors.
 * This service provides methods for consistent error handling,
 * error metrics collection, and reporting across the application.
 */
@Service
public class ErrorHandlingService {

    // Logger for error handling
    private final Logger logger = LoggerFactory.getLogger(ErrorHandlingService.class);
    
    // Counter for different error types
    private final Map<String, Integer> errorCounts = new ConcurrentHashMap<>();
    
    // List of registered error handlers
    private final List<ErrorHandler> errorHandlers = new ArrayList<>();
    
    // Timestamp of last error
    private long lastErrorTimestamp = 0;
    
    /**
     * Handles and logs an error with context.
     * 
     * @param error The throwable error that occurred
     * @param context The context in which the error occurred
     */
    public void handleError(Throwable error, String context) {
        if (error == null) {
            logger.warn("Null error received in context: {}", context);
            return;
        }
        
        String errorType = error.getClass().getSimpleName();
        
        // Log the error with context
        logger.error("Error in {}: {} - {}", context, errorType, error.getMessage(), error);
        
        // Record error for metrics
        recordErrorMetrics(errorType);
        
        // Update last error timestamp
        lastErrorTimestamp = System.currentTimeMillis();
        
        // Notify registered error handlers
        notifyErrorHandlers(error);
        
        // TODO: Add integration with monitoring systems for critical errors
    }
    
    /**
     * Records error metrics for monitoring.
     * 
     * @param errorType The type of error that occurred
     */
    public void recordErrorMetrics(String errorType) {
        if (errorType == null || errorType.isEmpty()) {
            errorType = "UNKNOWN";
        }
        
        // Thread-safe increment of error count
        errorCounts.compute(errorType, (key, count) -> (count == null) ? 1 : count + 1);
        
        // FIXME: Potential memory leak if too many unique error types are recorded
        // Need to implement a cleanup mechanism or limit the number of tracked types
    }
    
    /**
     * Returns error statistics and report.
     * 
     * @return A map containing error statistics and reporting information
     */
    public Map<String, Object> getErrorReport() {
        Map<String, Object> report = new HashMap<>();
        
        // Add basic error metrics
        report.put("totalErrorCount", errorCounts.values().stream().mapToInt(Integer::intValue).sum());
        report.put("errorTypeCount", errorCounts.size());
        report.put("errorCountByType", new HashMap<>(errorCounts));
        report.put("lastErrorTimestamp", lastErrorTimestamp);
        
        // Add additional diagnostic information
        if (lastErrorTimestamp > 0) {
            report.put("timeSinceLastError", System.currentTimeMillis() - lastErrorTimestamp);
        }
        
        return report;
    }
    
    /**
     * Notifies registered error handlers about an error.
     * 
     * @param error The throwable error to notify handlers about
     */
    public void notifyErrorHandlers(Throwable error) {
        for (ErrorHandler handler : errorHandlers) {
            try {
                handler.handleError(error);
            } catch (Exception e) {
                // Prevent cascading failures from error handlers
                logger.warn("Error handler failed: {}", e.getMessage(), e);
            }
        }
    }
    
    /**
     * Registers a new error handler.
     * 
     * @param handler The error handler to register
     * @return true if the handler was added, false if it was already registered
     */
    public boolean registerErrorHandler(ErrorHandler handler) {
        if (handler == null) {
            return false;
        }
        
        if (errorHandlers.contains(handler)) {
            return false;
        }
        
        return errorHandlers.add(handler);
    }
    
    /**
     * Unregisters an error handler.
     * 
     * @param handler The error handler to unregister
     * @return true if the handler was removed, false if it wasn't registered
     */
    public boolean unregisterErrorHandler(ErrorHandler handler) {
        return errorHandlers.remove(handler);
    }
    
    /**
     * Clears error metrics data.
     */
    public void clearErrorMetrics() {
        errorCounts.clear();
    }
    
    /**
     * Interface for error handlers that can be registered with this service.
     */
    public interface ErrorHandler {
        /**
         * Handle an error that occurred in the application.
         * 
         * @param error The throwable error that occurred
         */
        void handleError(Throwable error);
    }
}