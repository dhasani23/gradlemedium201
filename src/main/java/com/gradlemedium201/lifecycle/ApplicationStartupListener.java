package com.gradlemedium201.lifecycle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

/**
 * Listener for application startup events to perform initialization tasks.
 * This component is triggered when the Spring application context is fully initialized
 * and ready. It performs various startup tasks such as system configuration validation,
 * initialization of resources, and publishing startup completion events.
 */
@Component
public class ApplicationStartupListener implements ApplicationListener<ApplicationEvent> {

    private final Logger logger;
    private final ApplicationEventPublisher applicationEventPublisher;
    
    private boolean startupTasksExecuted = false;

    /**
     * Constructor with dependency injection for required components.
     * 
     * @param applicationEventPublisher Publisher for application events
     */
    @Autowired
    public ApplicationStartupListener(ApplicationEventPublisher applicationEventPublisher) {
        this.logger = LoggerFactory.getLogger(ApplicationStartupListener.class);
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Handles application startup events by executing initialization tasks.
     * Only responds to ContextRefreshedEvent to ensure tasks are executed once the
     * application context is fully initialized.
     * 
     * @param event The application event
     */
    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        // Only process ContextRefreshedEvent which indicates the application context is initialized and ready
        if (event instanceof ContextRefreshedEvent && !startupTasksExecuted) {
            logger.info("Application context initialized. Beginning startup tasks...");
            
            try {
                performStartupTasks();
                startupTasksExecuted = true;
                logger.info("Application startup tasks completed successfully.");
            } catch (Exception e) {
                logger.error("Error during application startup tasks", e);
                // Consider if this should be a fatal error that terminates the application
                // throw new RuntimeException("Application startup failed", e);
            }
        }
    }

    /**
     * Performs necessary initialization tasks on startup.
     * Executes in sequence to ensure proper initialization order.
     */
    public void performStartupTasks() {
        logger.info("Executing startup tasks...");
        
        // Step 1: Validate system configuration
        boolean configValid = validateSystemConfiguration();
        if (!configValid) {
            logger.warn("System configuration validation failed. The application might not function correctly.");
            // TODO: Consider adding notification mechanism for invalid configuration
        }
        
        // Step 2: Initialize application resources
        initializeResources();
        
        // Step 3: Perform data integrity checks
        verifyDataIntegrity();
        
        // Step 4: Publish startup completion event
        // FIXME: Create appropriate event class instead of using generic ApplicationEvent
        publishStartupCompletedEvent();
    }

    /**
     * Validates system configuration on startup.
     * 
     * @return true if configuration is valid, false otherwise
     */
    public boolean validateSystemConfiguration() {
        logger.info("Validating system configuration...");
        
        try {
            // Check for required environment variables
            validateEnvironmentVariables();
            
            // Validate database connection
            validateDatabaseConnection();
            
            // Verify external service connections if needed
            validateExternalServices();
            
            return true;
        } catch (Exception e) {
            logger.error("System configuration validation failed", e);
            return false;
        }
    }
    
    /**
     * Initialize necessary application resources.
     */
    private void initializeResources() {
        logger.info("Initializing application resources...");
        
        // TODO: Add initialization of caches, connection pools, etc.
        
        // Simulate resource initialization with small delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Resource initialization interrupted");
        }
    }
    
    /**
     * Perform data integrity verification.
     */
    private void verifyDataIntegrity() {
        logger.info("Verifying data integrity...");
        
        // TODO: Implement data verification logic
        
        // For critical data inconsistencies, we might want to prevent startup
        boolean criticalIssueFound = false;
        if (criticalIssueFound) {
            logger.error("Critical data integrity issues found");
            // Handle critical issues appropriately
        }
    }
    
    /**
     * Validates required environment variables.
     */
    private void validateEnvironmentVariables() {
        logger.debug("Checking environment variables...");
        
        // Example environment variables to validate
        String[] requiredVars = {"JAVA_HOME", "APP_ENV"};
        
        for (String var : requiredVars) {
            if (System.getenv(var) == null) {
                logger.warn("Required environment variable {} not set", var);
            }
        }
    }
    
    /**
     * Validates database connection.
     */
    private void validateDatabaseConnection() {
        logger.debug("Validating database connection...");
        
        // In a real implementation, we would check the connection here
        // This might involve executing a simple query
        
        // TODO: Implement actual database connection test
    }
    
    /**
     * Validates external service connections.
     */
    private void validateExternalServices() {
        logger.debug("Validating external service connections...");
        
        // TODO: Implement checks for external services the application depends on
    }
    
    /**
     * Publishes an event signaling that startup is complete.
     */
    private void publishStartupCompletedEvent() {
        logger.info("Publishing startup completed event");
        
        // In a real implementation, we would create and publish a specific event here
        // applicationEventPublisher.publishEvent(new ApplicationStartupCompletedEvent(this));
        
        // FIXME: Create a proper event class for startup completion
    }
}