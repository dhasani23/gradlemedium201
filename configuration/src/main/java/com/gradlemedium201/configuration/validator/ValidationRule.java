package com.gradlemedium201.configuration.validator;

/**
 * Interface representing a validation rule for a configuration property.
 * Each rule can validate a specific property value and provide a validation error message.
 */
public interface ValidationRule {
    
    /**
     * Validates the given property value according to the rule
     *
     * @param value the property value to validate
     * @return true if valid, false otherwise
     */
    boolean validate(Object value);
    
    /**
     * Returns the error message when validation fails
     *
     * @return the error message
     */
    String getErrorMessage();
}