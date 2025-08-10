package com.gradlemedium201.webservices.dto;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Response object for validation errors containing field-specific error messages.
 * This class is used to provide detailed feedback about validation failures
 * in API requests, specifying which fields failed validation and why.
 * 
 * @author gradlemedium201
 */
public class ValidationErrorResponse {
    
    /**
     * Indicates if the request was successful. Always false for validation errors.
     */
    private boolean success;
    
    /**
     * General validation error message.
     */
    private String message;
    
    /**
     * Map of field names to error messages.
     */
    private Map<String, String> fieldErrors;
    
    /**
     * Timestamp of the validation error.
     */
    private LocalDateTime timestamp;
    
    /**
     * Constructs a new ValidationErrorResponse with a default error message.
     */
    public ValidationErrorResponse() {
        this("Validation failed");
    }
    
    /**
     * Constructs a new ValidationErrorResponse with the specified error message.
     * 
     * @param message the general validation error message
     */
    public ValidationErrorResponse(String message) {
        this.success = false;
        this.message = message;
        this.fieldErrors = new HashMap<String, String>();
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Adds a field-specific error message.
     * 
     * @param field the name of the field that failed validation
     * @param message the validation error message for the field
     */
    public void addFieldError(String field, String message) {
        if (field == null || field.trim().isEmpty()) {
            // FIXME: Consider if we should handle null/empty field names differently
            return;
        }
        
        this.fieldErrors.put(field, message);
    }
    
    /**
     * Checks if there are any field validation errors.
     * 
     * @return true if there are field validation errors, false otherwise
     */
    public boolean hasFieldErrors() {
        return !this.fieldErrors.isEmpty();
    }
    
    // Getters and setters
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        // TODO: Consider if we should allow setting success to true for validation errors
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
    
    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors != null ? fieldErrors : new HashMap<String, String>();
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    /**
     * Returns a string representation of the ValidationErrorResponse object
     *
     * @return String representation
     */
    public String toString() {
        return "ValidationErrorResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", fieldErrors=" + fieldErrors +
                ", timestamp=" + timestamp +
                '}';
    }
}