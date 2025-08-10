package com.gradlemedium201.commonutils.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Error response object containing error codes, messages, and validation details.
 * This class is used to provide structured error information in API responses.
 */
public class ErrorDTO extends BaseDTO {

    // Error code indicating the type of error
    private String errorCode;
    
    // Descriptive error message
    private String errorMessage;
    
    // List of field-specific error messages for validation errors
    private List<String> fieldErrors;
    
    // Timestamp when the error occurred
    private LocalDateTime timestamp;
    
    // Request path where the error occurred
    private String path;

    /**
     * Default constructor.
     * Initializes an empty error DTO with current timestamp.
     */
    public ErrorDTO() {
        this.fieldErrors = new ArrayList<>();
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Constructor with error code and message.
     *
     * @param errorCode    The error code
     * @param errorMessage The error message
     */
    public ErrorDTO(String errorCode, String errorMessage) {
        this();
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    /**
     * Adds a field-specific error message to the list of field errors.
     * If the fieldErrors list is null, it will be initialized.
     *
     * @param fieldError The field-specific error message to add
     */
    public void addFieldError(String fieldError) {
        if (this.fieldErrors == null) {
            this.fieldErrors = new ArrayList<>();
        }
        this.fieldErrors.add(fieldError);
    }

    /**
     * Gets the error code.
     *
     * @return The error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Sets the error code.
     *
     * @param errorCode The error code to set
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * Gets the error message.
     *
     * @return The error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message.
     *
     * @param errorMessage The error message to set
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Gets the list of field errors.
     *
     * @return The list of field-specific error messages
     */
    public List<String> getFieldErrors() {
        return fieldErrors;
    }

    /**
     * Sets the list of field errors.
     *
     * @param fieldErrors The list of field-specific error messages to set
     */
    public void setFieldErrors(List<String> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }

    /**
     * Gets the error timestamp.
     *
     * @return The timestamp when the error occurred
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the error timestamp.
     *
     * @param timestamp The timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the request path where the error occurred.
     *
     * @return The request path
     */
    public String getPath() {
        return path;
    }

    /**
     * Sets the request path where the error occurred.
     *
     * @param path The request path to set
     */
    public void setPath(String path) {
        this.path = path;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "ErrorDTO{" +
                "errorCode='" + errorCode + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", fieldErrors=" + fieldErrors +
                ", timestamp=" + timestamp +
                ", path='" + path + '\'' +
                "} " + super.toString();
    }
}