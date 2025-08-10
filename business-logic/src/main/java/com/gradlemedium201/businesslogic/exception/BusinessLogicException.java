package com.gradlemedium201.businesslogic.exception;

import org.springframework.http.HttpStatus;

/**
 * Business logic exception with HTTP status
 */
public class BusinessLogicException extends RuntimeException {
    
    private final HttpStatus status;
    private final String code;
    
    public BusinessLogicException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.code = "BUSINESS_ERROR";
    }
    
    public BusinessLogicException(String message, String code, HttpStatus status) {
        super(message);
        this.status = status;
        this.code = code;
    }
    
    public BusinessLogicException(String message, Throwable cause, HttpStatus status) {
        super(message, cause);
        this.status = status;
        this.code = "BUSINESS_ERROR";
    }
    
    public HttpStatus getStatus() {
        return status;
    }
    
    public String getCode() {
        return code;
    }
}