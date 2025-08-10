package com.gradlemedium201.commonutils.exception;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Base exception class providing common functionality for all custom exceptions in the application.
 * This class extends RuntimeException and adds additional context information like error codes
 * and timestamps to help with troubleshooting and error handling.
 *
 * @author gradlemedium201
 * @version 1.0
 */
public class BaseException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Error code associated with this exception
     */
    private String errorCode;
    
    /**
     * Timestamp when the exception occurred
     */
    private final LocalDateTime timestamp;
    
    /**
     * Constructs a new BaseException with the specified message.
     *
     * @param message the detail message
     */
    public BaseException(String message) {
        super(message);
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructs a new BaseException with the specified message and error code.
     *
     * @param message the detail message
     * @param errorCode the error code associated with this exception
     */
    public BaseException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
        
        // FIXME: Validate error code format once standards are established
    }
    
    /**
     * Constructs a new BaseException with the specified message and cause.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     */
    public BaseException(String message, Throwable cause) {
        super(message, cause);
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructs a new BaseException with the specified message, cause, and error code.
     * This constructor is not part of the specified API but added for completeness.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     * @param errorCode the error code associated with this exception
     */
    public BaseException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Gets the error code associated with this exception.
     *
     * @return the error code, may be null if not specified
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Gets the timestamp when this exception occurred.
     *
     * @return the timestamp when the exception was created
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Sets the error code for this exception.
     * Added for cases where the error code needs to be set after exception creation.
     *
     * @param errorCode the error code to set
     */
    protected void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        BaseException that = (BaseException) o;
        return Objects.equals(errorCode, that.errorCode) &&
               Objects.equals(getMessage(), that.getMessage()) &&
               Objects.equals(getCause(), that.getCause());
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(errorCode, getMessage(), getCause());
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getName())
          .append(": ")
          .append(getMessage());
          
        if (errorCode != null) {
            sb.append(" [errorCode=").append(errorCode).append("]");
        }
        
        sb.append(" [timestamp=").append(timestamp).append("]");
        
        if (getCause() != null) {
            sb.append(", caused by: ").append(getCause());
        }
        
        return sb.toString();
    }

    // TODO: Add support for localized messages using ResourceBundle
    // TODO: Consider adding support for multiple error codes or error details
}