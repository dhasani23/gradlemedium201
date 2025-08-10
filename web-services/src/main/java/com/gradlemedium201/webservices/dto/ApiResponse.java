package com.gradlemedium201.webservices.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Generic response wrapper for all API responses containing status, message, and data.
 * Used to provide a consistent response structure across the application.
 */
public class ApiResponse implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // Indicates if the request was successful
    private boolean success;
    
    // Response message or error description
    private String message;
    
    // Response data payload
    private Object data;
    
    // Timestamp of the response
    private LocalDateTime timestamp;
    
    // Optional error code for specific error identification
    private String errorCode;

    /**
     * Default constructor.
     * Initializes timestamp to current date-time.
     */
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Constructor for responses with specified success status, message and data.
     * 
     * @param success Whether the request was successful
     * @param message The response message
     * @param data The response data
     */
    public ApiResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Constructor for error responses with an error code.
     * 
     * @param message The error message
     * @param errorCode The error code
     */
    public ApiResponse(String message, String errorCode) {
        this.success = false;
        this.message = message;
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Factory method to create a success response with data.
     * 
     * @param data The response data
     * @return ApiResponse with success status and data
     */
    public static ApiResponse success(Object data) {
        ApiResponse response = new ApiResponse();
        response.setSuccess(true);
        response.setData(data);
        return response;
    }

    /**
     * Factory method to create a success response with message and data.
     * 
     * @param message The success message
     * @param data The response data
     * @return ApiResponse with success status, message and data
     */
    public static ApiResponse success(String message, Object data) {
        ApiResponse response = new ApiResponse();
        response.setSuccess(true);
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    /**
     * Factory method to create an error response with message.
     * 
     * @param message The error message
     * @return ApiResponse with error status and message
     */
    public static ApiResponse error(String message) {
        ApiResponse response = new ApiResponse();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }

    /**
     * Factory method to create an error response with message and error code.
     * 
     * @param message The error message
     * @param errorCode The error code
     * @return ApiResponse with error status, message and error code
     */
    public static ApiResponse error(String message, String errorCode) {
        ApiResponse response = new ApiResponse();
        response.setSuccess(false);
        response.setMessage(message);
        response.setErrorCode(errorCode);
        return response;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * Returns a string representation of the ApiResponse object
     *
     * @return String representation
     */
    public String toString() {
        return "ApiResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", timestamp=" + timestamp +
                ", errorCode='" + errorCode + '\'' +
                '}';
    }
}