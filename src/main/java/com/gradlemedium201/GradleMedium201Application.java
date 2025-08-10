package com.gradlemedium201;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main Spring Boot application class that serves as the entry point for the e-commerce platform.
 * This class initializes the Spring Boot application context and bootstraps the application.
 * It brings together all modules including data-model, business-logic, web-services, and configuration.
 * 
 * The e-commerce platform manages product catalogs, customer accounts, shopping carts, 
 * order processing, payments, and inventory tracking.
 * 
 * @author GradleMedium201 Team
 * @version 1.0
 */
@SpringBootApplication
public class GradleMedium201Application {
    
    private static final Logger logger = LoggerFactory.getLogger(GradleMedium201Application.class);
    
    /**
     * Main method to start the Spring Boot application.
     * Initializes the Spring application context and bootstraps the application.
     * Logs application startup events and catches any startup exceptions.
     * 
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        try {
            logger.info("Starting GradleMedium201 E-commerce Platform");
            
            // Record application startup time for performance monitoring
            long startTime = System.currentTimeMillis();
            
            // Initialize and run Spring Boot application
            ConfigurableApplicationContext context = SpringApplication.run(GradleMedium201Application.class, args);
            
            // Calculate and log application startup time
            long startupTime = System.currentTimeMillis() - startTime;
            logger.info("GradleMedium201 E-commerce Platform started successfully in {} ms", startupTime);
            
            // Log active Spring profiles
            String[] activeProfiles = context.getEnvironment().getActiveProfiles();
            if (activeProfiles.length == 0) {
                logger.info("No active profiles set, using default configuration");
            } else {
                logger.info("Active profiles: {}", String.join(", ", activeProfiles));
            }
            
            // TODO: Implement automatic module health verification on startup
            // FIXME: Need to add graceful shutdown hook for unexpected termination
        } catch (Exception e) {
            logger.error("Failed to start GradleMedium201 E-commerce Platform", e);
            System.exit(1);
        }
    }
}