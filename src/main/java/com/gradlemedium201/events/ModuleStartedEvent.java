package com.gradlemedium201.events;

/**
 * Event published when a module has started successfully.
 * 
 * This event is triggered after a module completes its startup sequence
 * and is ready for operation. It contains information about the module name
 * and the time taken to start the module.
 */
public class ModuleStartedEvent extends SystemEvent {
    
    // Name of the module that started
    private final String moduleName;
    
    // Time taken to start the module in milliseconds
    private final long startupTime;

    /**
     * Constructor for module started event.
     * 
     * @param source      The source object that generated this event
     * @param moduleName  Name of the module that started
     * @param startupTime Time taken to start the module in milliseconds
     * @throws IllegalArgumentException if moduleName is null or empty, or if startupTime is negative
     */
    public ModuleStartedEvent(Object source, String moduleName, long startupTime) {
        super(source, "MODULE_STARTED");
        
        if (moduleName == null || moduleName.trim().isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be null or empty");
        }
        
        if (startupTime < 0) {
            throw new IllegalArgumentException("Startup time cannot be negative");
        }
        
        this.moduleName = moduleName;
        this.startupTime = startupTime;
        
        // Add event data for consistent access pattern through the SystemEvent base class
        addEventData("moduleName", moduleName);
        addEventData("startupTime", startupTime);
    }

    /**
     * Returns the name of the started module.
     * 
     * @return The name of the module that started
     */
    public String getModuleName() {
        return moduleName;
    }

    /**
     * Returns the startup time in milliseconds.
     * 
     * @return The time taken to start the module in milliseconds
     */
    public long getStartupTime() {
        return startupTime;
    }
    
    @Override
    public String toString() {
        return "ModuleStartedEvent{" +
                "moduleName='" + moduleName + '\'' +
                ", startupTime=" + startupTime + " ms" +
                ", timestamp=" + getTimestamp() +
                '}';
    }
    
    // TODO: Add method to calculate if startup time is within acceptable threshold
    
    // FIXME: Consider adding module dependencies information
}