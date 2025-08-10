package com.gradlemedium201.commonutils.dto;

import java.time.LocalDateTime;
import com.gradlemedium201.commonutils.constants.ApplicationConstants;

/**
 * ResponseDTO
 * 
 * Standard response wrapper containing status, message, and data payload for API responses.
 * This class provides a consistent structure for all API responses in the application,
 * with utility methods for creating success and error responses.
 * 
 * @version 1.0
 * @since Java 8
 */
public class ResponseDTO extends BaseDTO {
    
    /** Serial version UID for serialization */
    private static final long serialVersionUID = 2L;
    
    /**
     * Response status (success/error)
     */
    private String status;
    
    /**
     * Response message
     */
    private String message;
    
    /**
     * Response data payload
     */
    private Object data;
    
    /**
     * Response timestamp
     */
    private LocalDateTime timestamp;
    
    /**
     * Default constructor
     * Initializes the response with current timestamp
     */
    public ResponseDTO() {
        super();
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructor with status and message
     * 
     * @param status  Response status (success/error)
     * @param message Response message
     */
    public ResponseDTO(String status, String message) {
        this();
        this.status = status;
        this.message = message;
    }
    
    /**
     * Constructor with status, message, and data
     * 
     * @param status  Response status (success/error)
     * @param message Response message
     * @param data    Response data payload
     */
    public ResponseDTO(String status, String message, Object data) {
        this(status, message);
        this.data = data;
    }
    
    /**
     * Create a successful response with data
     * 
     * @param data Response data payload
     * @return New ResponseDTO instance with success status and data
     */
    public static ResponseDTO success(Object data) {
        return new ResponseDTO(ApplicationConstants.SUCCESS_STATUS, "Request processed successfully", data);
    }
    
    /**
     * Create a successful response with message and data
     * 
     * @param message Customized success message
     * @param data    Response data payload
     * @return New ResponseDTO instance with success status, message and data
     */
    public static ResponseDTO success(String message, Object data) {
        return new ResponseDTO(ApplicationConstants.SUCCESS_STATUS, message, data);
    }
    
    /**
     * Create an error response with message
     * 
     * @param message Error message
     * @return New ResponseDTO instance with error status and message
     */
    public static ResponseDTO error(String message) {
        return new ResponseDTO(ApplicationConstants.ERROR_STATUS, message);
    }
    
    /**
     * Get the response status
     * 
     * @return Response status
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Set the response status
     * 
     * @param status Response status
     */
    public void setStatus(String status) {
        this.status = status;
    }
    
    /**
     * Get the response message
     * 
     * @return Response message
     */
    public String getMessage() {
        return message;
    }
    
    /**
     * Set the response message
     * 
     * @param message Response message
     */
    public void setMessage(String message) {
        this.message = message;
    }
    
    /**
     * Get the response data payload
     * 
     * @return Response data
     */
    public Object getData() {
        return data;
    }
    
    /**
     * Set the response data payload
     * 
     * @param data Response data
     */
    public void setData(Object data) {
        this.data = data;
    }
    
    /**
     * Get the response timestamp
     * 
     * @return Response timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Set the response timestamp
     * 
     * @param timestamp Response timestamp
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    /**
     * Generate string representation of the ResponseDTO
     * 
     * @return String representation with all fields
     */
    @Override
    public String toString() {
        return "ResponseDTO [" +
                "status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", data=" + (data != null ? "present" : "null") +
                ", timestamp=" + timestamp +
                ", " + super.toString() + 
                ']';
    }
    
    // TODO: Add support for localized messages using a MessageSource
    
    // FIXME: Consider adding better handling for different data types with appropriate serialization
    // FIXME: Add validation to ensure status is only set to valid values
}