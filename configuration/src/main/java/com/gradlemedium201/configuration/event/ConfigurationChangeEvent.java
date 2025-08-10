package com.gradlemedium201.configuration.event;

import org.springframework.context.ApplicationEvent;

/**
 * Event triggered when configuration properties change.
 * This event is published when configuration values are modified at runtime.
 */
public class ConfigurationChangeEvent extends ApplicationEvent {
    private static final long serialVersionUID = 1L;
    
    private final String propertyName;
    private final Object oldValue;
    private final Object newValue;
    private final String source;
    
    /**
     * Creates a new configuration change event.
     * 
     * @param source The source of the configuration change
     * @param propertyName The name of the property that changed
     * @param oldValue The previous value
     * @param newValue The new value
     */
    public ConfigurationChangeEvent(Object source, String propertyName, Object oldValue, Object newValue) {
        super(source);
        this.propertyName = propertyName;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.source = source instanceof String ? (String) source : source.getClass().getSimpleName();
    }
    
    /**
     * Gets the name of the property that was changed
     *
     * @return property name
     */
    public String getPropertyName() {
        return propertyName;
    }
    
    /**
     * Gets the old value before the change
     *
     * @return old property value
     */
    public Object getOldValue() {
        return oldValue;
    }
    
    /**
     * Gets the new value after the change
     *
     * @return new property value
     */
    public Object getNewValue() {
        return newValue;
    }
    
    /**
     * Gets the source of the configuration change
     *
     * @return source identifier
     */
    public String getSourceIdentifier() {
        return source;
    }
    
    @Override
    public String toString() {
        return "ConfigurationChangeEvent{" +
                "propertyName='" + propertyName + '\'' +
                ", oldValue=" + oldValue +
                ", newValue=" + newValue +
                ", source='" + source + '\'' +
                '}';
    }
}