package com.gradlemedium201.commonutils.exception;

/**
 * Custom exception for validation failures with detailed error messages and field-specific information.
 * This exception provides context about which field failed validation and what the rejected value was.
 * It extends BaseException to maintain consistency with the application's exception hierarchy.
 *
 * @author gradlemedium201
 * @version 1.0
 */
public class ValidationException extends BaseException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Name of the field that failed validation
     */
    private final String fieldName;
    
    /**
     * Value that was rejected during validation
     */
    private final Object rejectedValue;

    /**
     * Constructs a new ValidationException with the specified message.
     *
     * @param message the detail message about the validation failure
     */
    public ValidationException(String message) {
        super(message);
        this.fieldName = null;
        this.rejectedValue = null;
    }
    
    /**
     * Constructs a new ValidationException with the specified message and field name.
     *
     * @param message the detail message about the validation failure
     * @param fieldName the name of the field that failed validation
     */
    public ValidationException(String message, String fieldName) {
        super(message);
        this.fieldName = fieldName;
        this.rejectedValue = null;
        
        // FIXME: Consider logging the field name for audit purposes
    }
    
    /**
     * Constructs a new ValidationException with the specified message, field name, and rejected value.
     *
     * @param message the detail message about the validation failure
     * @param fieldName the name of the field that failed validation
     * @param rejectedValue the value that was rejected during validation
     */
    public ValidationException(String message, String fieldName, Object rejectedValue) {
        super(message);
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
        
        // TODO: Add support for multiple field validation failures in a single exception
    }
    
    /**
     * Gets the name of the field that failed validation.
     *
     * @return the field name, may be null if not specified
     */
    public String getFieldName() {
        return fieldName;
    }
    
    /**
     * Gets the value that was rejected during validation.
     *
     * @return the rejected value, may be null if not specified
     */
    public Object getRejectedValue() {
        return rejectedValue;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        
        if (fieldName != null) {
            sb.append(" [fieldName=").append(fieldName).append("]");
        }
        
        if (rejectedValue != null) {
            sb.append(" [rejectedValue=")
              .append(rejectedValue instanceof String ? "\"" + rejectedValue + "\"" : rejectedValue)
              .append("]");
        }
        
        return sb.toString();
    }
    
    /**
     * Creates a more detailed validation exception by adding field and value information
     * to an existing validation exception.
     *
     * @param message the new message
     * @param fieldName the field name
     * @param rejectedValue the rejected value
     * @return a new ValidationException with the specified details
     */
    public static ValidationException forField(String message, String fieldName, Object rejectedValue) {
        return new ValidationException(message, fieldName, rejectedValue);
    }
    
    /**
     * Determines if this validation exception is related to a specific field.
     *
     * @param targetFieldName the field name to check
     * @return true if this exception is related to the specified field, false otherwise
     */
    public boolean isForField(String targetFieldName) {
        return fieldName != null && fieldName.equals(targetFieldName);
    }
}