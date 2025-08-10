package com.gradlemedium201.events;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Base class for system-wide events.
 * 
 * SystemEvent provides a foundation for all events that occur within the application.
 * It contains basic information about an event such as its type, when it occurred,
 * and additional contextual data.
 */
public class SystemEvent {
    
    // The source object that generated this event
    private final Object source;
    
    // Type of the system event
    private final String eventType;
    
    // Timestamp when the event occurred
    private final LocalDateTime timestamp;
    
    // Additional event data stored as key-value pairs
    private final Map<String, Object> eventData;

    /**
     * Constructor for system event.
     * 
     * @param source    The source object that generated this event
     * @param eventType The type of the system event
     */
    public SystemEvent(Object source, String eventType) {
        this.source = Objects.requireNonNull(source, "Event source cannot be null");
        this.eventType = Objects.requireNonNull(eventType, "Event type cannot be null");
        this.timestamp = LocalDateTime.now();
        this.eventData = new HashMap<>();
    }

    /**
     * Returns the event type.
     * 
     * @return The type of this system event
     */
    public String getEventType() {
        return eventType;
    }
    
    /**
     * Returns the timestamp when the event occurred.
     * 
     * @return The timestamp of this event
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Returns the source that generated this event.
     * 
     * @return The source object
     */
    public Object getSource() {
        return source;
    }
    
    /**
     * Returns all event data as a map.
     * 
     * @return A map containing all event data
     */
    public Map<String, Object> getEventData() {
        // Return a defensive copy to prevent modification of internal state
        return new HashMap<>(eventData);
    }

    /**
     * Adds data to the event.
     * 
     * @param key   The key for the data
     * @param value The data value to add
     * @throws IllegalArgumentException if key is null or empty
     */
    public void addEventData(String key, Object value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Event data key cannot be null or empty");
        }
        eventData.put(key, value);
    }
    
    /**
     * Gets a specific piece of event data by key.
     *
     * @param key The key to retrieve data for
     * @return The data value, or null if not found
     */
    public Object getEventDataValue(String key) {
        return eventData.get(key);
    }
    
    /**
     * Checks if the event contains data for the specified key.
     *
     * @param key The key to check
     * @return true if the event contains data for the key, false otherwise
     */
    public boolean hasEventData(String key) {
        return eventData.containsKey(key);
    }
    
    @Override
    public String toString() {
        return "SystemEvent{" +
                "eventType='" + eventType + '\'' +
                ", timestamp=" + timestamp +
                ", source=" + source +
                ", eventData=" + eventData +
                '}';
    }
    
    // TODO: Consider adding event filtering capabilities
    
    // FIXME: Need to ensure thread safety for concurrent event handling
}