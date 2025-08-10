package com.gradlemedium201.configuration.event;

/**
 * Interface for event handlers that process configuration change events.
 * Implementations of this interface can be registered with the ConfigurationEventListener
 * to handle specific types of configuration events.
 */
@FunctionalInterface
public interface EventHandler {
    
    /**
     * Handles a configuration change event.
     * 
     * @param event The configuration change event to handle
     * @return true if the event was handled successfully, false otherwise
     */
    boolean handleEvent(ConfigurationChangeEvent event);
}