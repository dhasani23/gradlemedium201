package com.gradlemedium201.configuration.validator;

/**
 * Class representing a validation error for a configuration property.
 * Contains the property name, actual value, and the error message.
 */
public class ValidationError {
    
    private final String propertyName;
    private final Object propertyValue;
    private final String errorMessage;
    
    /**
     * Creates a new validation error
     *
     * @param propertyName  name of the property that failed validation
     * @param propertyValue value of the property
     * @param errorMessage  error message describing the validation failure
     */
    public ValidationError(String propertyName, Object propertyValue, String errorMessage) {
        this.propertyName = propertyName;
        this.propertyValue = propertyValue;
        this.errorMessage = errorMessage;
    }
    
    /**
     * Gets the property name
     *
     * @return the property name
     */
    public String getPropertyName() {
        return propertyName;
    }
    
    /**
     * Gets the property value
     *
     * @return the property value
     */
    public Object getPropertyValue() {
        return propertyValue;
    }
    
    /**
     * Gets the error message
     *
     * @return the error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }
    
    @Override
    public String toString() {
        return "ValidationError{" +
                "propertyName='" + propertyName + '\'' +
                ", propertyValue=" + (propertyValue instanceof String ? "'" + propertyValue + "'" : propertyValue) +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}