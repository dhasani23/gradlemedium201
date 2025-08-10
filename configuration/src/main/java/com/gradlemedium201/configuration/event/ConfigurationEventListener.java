package com.gradlemedium201.configuration.event;

import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.gradlemedium201.configuration.notification.NotificationService;

/**
 * Configuration event listener class that handles configuration change events and notifications.
 * This service listens for application events, particularly focusing on configuration changes,
 * and delegates handling to appropriate event handlers.
 *
 * @author gradlemedium201
 */
@Service
public class ConfigurationEventListener implements ApplicationListener<ApplicationEvent> {
    private static final Logger logger = LoggerFactory.getLogger(ConfigurationEventListener.class);
    
    /**
     * Map of event type to handlers for delegating event processing.
     * Uses ConcurrentHashMap for thread safety when handlers are registered dynamically.
     */
    private final Map<String, EventHandler> eventHandlers = new ConcurrentHashMap<>();
    
    /**
     * Service for sending notifications when configuration changes occur.
     */
    private final NotificationService notificationService;
    
    /**
     * Creates a new ConfigurationEventListener with required dependencies.
     *
     * @param notificationService Service for sending notifications
     */
    @Autowired
    public ConfigurationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }
    
    /**
     * Initializes the event listener with default handlers.
     */
    @PostConstruct
    public void init() {
        logger.info("Initializing ConfigurationEventListener");
        
        // Register default handlers for common event types
        registerEventHandler("database", event -> {
            notificationService.sendWarningNotification("Database configuration changed: " + event.getPropertyName());
            // Additional database-specific handling logic would go here
            return true;
        });
        
        registerEventHandler("security", event -> {
            notificationService.sendWarningNotification("Security configuration changed: " + event.getPropertyName());
            logger.warn("Security configuration change detected: {} changed from {} to {}",
                    event.getPropertyName(), event.getOldValue(), event.getNewValue());
            return true;
        });
    }
    
    /**
     * Handles application events, filtering for relevant configuration events.
     * 
     * @param event The application event to process
     */
    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        logger.debug("Received application event: {}", event.getClass().getSimpleName());
        
        if (event instanceof ConfigurationChangeEvent) {
            handleConfigurationChange((ConfigurationChangeEvent) event);
        }
        // Other event types can be handled in the future if needed
    }
    
    /**
     * Specialized handler for configuration change events.
     * Determines the appropriate handler based on the property name and delegates processing.
     * 
     * @param changeEvent The configuration change event to handle
     */
    public void handleConfigurationChange(ConfigurationChangeEvent changeEvent) {
        logger.info("Handling configuration change: {}", changeEvent.getPropertyName());
        
        // Determine the configuration category from the property name
        String category = extractCategory(changeEvent.getPropertyName());
        
        // Get the appropriate handler for this category
        EventHandler handler = eventHandlers.get(category);
        
        if (handler != null) {
            // Process with the registered handler
            boolean success = handler.handleEvent(changeEvent);
            
            if (success) {
                logger.debug("Configuration change handled successfully: {}", changeEvent.getPropertyName());
            } else {
                logger.warn("Failed to handle configuration change: {}", changeEvent.getPropertyName());
                notificationService.sendErrorNotification("Failed to process configuration change: " + 
                        changeEvent.getPropertyName());
            }
        } else {
            // Use default handling for unregistered categories
            logger.info("No specific handler found for category '{}', using default handling", category);
            defaultHandleConfigurationChange(changeEvent);
        }
    }
    
    /**
     * Extracts the configuration category from a property name.
     * For example, "database.url" would return "database".
     * 
     * @param propertyName The property name to analyze
     * @return The extracted category or "general" if no category is found
     */
    private String extractCategory(String propertyName) {
        if (propertyName == null || propertyName.isEmpty()) {
            return "general";
        }
        
        int dotIndex = propertyName.indexOf('.');
        if (dotIndex > 0) {
            return propertyName.substring(0, dotIndex);
        }
        
        return "general";
    }
    
    /**
     * Default handling for configuration changes without specific handlers.
     * 
     * @param changeEvent The configuration change event
     */
    private void defaultHandleConfigurationChange(ConfigurationChangeEvent changeEvent) {
        // Log the change
        logger.info("Configuration change detected: {} changed from {} to {}",
                changeEvent.getPropertyName(), changeEvent.getOldValue(), changeEvent.getNewValue());
        
        // Notify about the change
        notificationService.sendInfoNotification(
                String.format("Configuration changed: %s updated", changeEvent.getPropertyName())
        );
        
        // Additional default handling logic could be added here
    }
    
    /**
     * Registers an event handler for a specific event type.
     * Allows dynamic registration of handlers for different configuration categories.
     * 
     * @param eventType The event type/category to register for
     * @param handler The handler to process events of this type
     */
    public void registerEventHandler(String eventType, EventHandler handler) {
        if (eventType == null || eventType.isEmpty()) {
            logger.warn("Cannot register handler for null or empty event type");
            return;
        }
        
        if (handler == null) {
            logger.warn("Cannot register null handler for event type: {}", eventType);
            return;
        }
        
        logger.info("Registering handler for event type: {}", eventType);
        eventHandlers.put(eventType, handler);
    }
    
    /**
     * Gets the current set of registered event handlers.
     * 
     * @return Map of event types to handlers
     */
    public Map<String, EventHandler> getEventHandlers() {
        // Return a defensive copy to prevent direct modification
        return new HashMap<>(eventHandlers);
    }
}