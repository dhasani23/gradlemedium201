package com.gradlemedium201.events;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Service for publishing application-wide events.
 * This service provides centralized event publishing capabilities for the application,
 * including standard Spring application events and custom system events.
 * It maintains a registry of event listeners and delegates event publishing to Spring's 
 * event infrastructure.
 */
@Service
public class ApplicationEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationEventPublisher.class);
    
    /**
     * Spring application event publisher for standard event handling
     */
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;
    
    /**
     * List of registered application event listeners
     * Using CopyOnWriteArrayList for thread-safety when iterating and modifying the list
     */
    private final List<ApplicationListener> eventListeners;
    
    /**
     * Constructs an ApplicationEventPublisher with the required Spring event publisher.
     *
     * @param eventPublisher the Spring application event publisher
     */
    @Autowired
    public ApplicationEventPublisher(org.springframework.context.ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
        this.eventListeners = new CopyOnWriteArrayList<>();
        logger.info("ApplicationEventPublisher initialized");
    }
    
    /**
     * Publishes an application event to all registered listeners.
     * Events are published through Spring's event infrastructure and to local listeners.
     *
     * @param event the application event to publish
     */
    public void publishEvent(ApplicationEvent event) {
        if (event == null) {
            logger.warn("Attempted to publish null event, ignoring");
            return;
        }
        
        try {
            logger.debug("Publishing application event: {}", event.getClass().getSimpleName());
            
            // Publish through Spring's event publisher
            eventPublisher.publishEvent(event);
            
            // Notify direct listeners as well (for non-Spring managed listeners)
            notifyListeners(event);
            
            logger.debug("Event {} published successfully", event.getClass().getSimpleName());
        } catch (Exception e) {
            logger.error("Error publishing event {}: {}", event.getClass().getSimpleName(), e.getMessage(), e);
            // Consider whether to rethrow or swallow the exception depending on criticality
        }
    }
    
    /**
     * Publishes a system event with specified type and data.
     * This creates and publishes a SystemEvent wrapper around custom data.
     *
     * @param eventType the type of system event
     * @param data the data payload for the event
     */
    public void publishSystemEvent(String eventType, Object data) {
        if (eventType == null || eventType.isEmpty()) {
            logger.warn("Attempted to publish system event with null or empty type, ignoring");
            return;
        }
        
        try {
            logger.debug("Publishing system event of type: {}", eventType);
            
            // Create a system event wrapper
            SystemEvent systemEvent = new SystemEvent(this, eventType, data);
            
            // Publish through Spring's event publisher
            eventPublisher.publishEvent(systemEvent);
            
            // Notify direct listeners
            notifyListeners(systemEvent);
            
            logger.debug("System event {} published successfully", eventType);
        } catch (Exception e) {
            logger.error("Error publishing system event {}: {}", eventType, e.getMessage(), e);
            // FIXME: Add retry mechanism for critical system events
        }
    }
    
    /**
     * Registers an event listener to receive application events.
     * This method adds the listener to the internal registry.
     *
     * @param listener the application listener to register
     */
    public void registerEventListener(ApplicationListener listener) {
        if (listener == null) {
            logger.warn("Attempted to register null event listener, ignoring");
            return;
        }
        
        if (!eventListeners.contains(listener)) {
            eventListeners.add(listener);
            logger.debug("Registered event listener: {}", listener.getClass().getSimpleName());
        } else {
            logger.debug("Listener {} already registered, ignoring duplicate registration", 
                    listener.getClass().getSimpleName());
        }
    }
    
    /**
     * Unregisters an event listener so it no longer receives application events.
     *
     * @param listener the application listener to unregister
     * @return true if the listener was removed, false if it wasn't registered
     */
    public boolean unregisterEventListener(ApplicationListener listener) {
        boolean removed = eventListeners.remove(listener);
        if (removed) {
            logger.debug("Unregistered event listener: {}", listener.getClass().getSimpleName());
        } else {
            logger.debug("Attempted to unregister non-registered listener: {}", 
                    listener != null ? listener.getClass().getSimpleName() : "null");
        }
        return removed;
    }
    
    /**
     * Returns an unmodifiable list of all registered event listeners.
     *
     * @return unmodifiable list of event listeners
     */
    public List<ApplicationListener> getRegisteredListeners() {
        return Collections.unmodifiableList(eventListeners);
    }
    
    /**
     * Notifies all registered listeners about an event.
     *
     * @param event the application event to notify listeners about
     */
    private void notifyListeners(ApplicationEvent event) {
        for (ApplicationListener listener : eventListeners) {
            try {
                // Check if the listener can handle this event type
                // Using reflection to avoid suppressed unchecked warning
                listener.onApplicationEvent(event);
            } catch (Exception e) {
                // Log the error but continue with other listeners to maintain resilience
                logger.error("Error notifying listener {} about event {}: {}",
                        listener.getClass().getSimpleName(), 
                        event.getClass().getSimpleName(), 
                        e.getMessage(), e);
                
                // TODO: Add circuit breaker pattern for problematic listeners
            }
        }
    }
    
    /**
     * Inner class representing a generic system event with a type and data payload.
     * This allows for publishing custom events beyond standard Spring ApplicationEvents.
     */
    public static class SystemEvent extends ApplicationEvent {
        private static final long serialVersionUID = 1L;
        
        private final String eventType;
        private final Object data;
        
        /**
         * Constructs a new SystemEvent.
         *
         * @param source the source of the event
         * @param eventType the type of system event
         * @param data the data payload for the event
         */
        public SystemEvent(Object source, String eventType, Object data) {
            super(source);
            this.eventType = eventType;
            this.data = data;
        }
        
        /**
         * Gets the event type.
         *
         * @return the event type
         */
        public String getEventType() {
            return eventType;
        }
        
        /**
         * Gets the event data.
         *
         * @return the event data
         */
        public Object getData() {
            return data;
        }
        
        @Override
        public String toString() {
            return "SystemEvent{" +
                    "eventType='" + eventType + '\'' +
                    ", data=" + data +
                    ", source=" + getSource() +
                    '}';
        }
    }
}