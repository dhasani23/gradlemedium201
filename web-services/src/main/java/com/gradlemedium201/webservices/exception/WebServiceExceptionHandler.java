package com.gradlemedium201.webservices.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

import com.gradlemedium201.businesslogic.exception.BusinessLogicException;
import com.gradlemedium201.webservices.dto.ApiResponse;
import com.gradlemedium201.webservices.dto.ValidationErrorResponse;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * Global exception handler for all REST controllers, handling validation errors, 
 * business logic exceptions, and system errors with appropriate HTTP status codes.
 * 
 * This handler centralizes exception handling across the web services layer,
 * providing consistent error responses to clients.
 */
@ControllerAdvice
public class WebServiceExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(WebServiceExceptionHandler.class);

    /**
     * Handles validation exceptions and returns structured error response.
     * This method processes MethodArgumentNotValidException which is thrown when
     * @Valid validation fails on request parameters.
     *
     * @param ex The validation exception
     * @return ResponseEntity containing validation error details with HTTP 400 status
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        logger.warn("Validation error: {}", ex.getMessage());
        
        ValidationErrorResponse response = new ValidationErrorResponse("Validation failed");
        
        // Process field errors
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        for (FieldError error : fieldErrors) {
            response.addFieldError(error.getField(), error.getDefaultMessage());
            logger.debug("Field error: {} - {}", error.getField(), error.getDefaultMessage());
        }
        
        // Process global errors
        List<ObjectError> globalErrors = ex.getBindingResult().getGlobalErrors();
        for (ObjectError error : globalErrors) {
            response.addFieldError("global", error.getDefaultMessage());
            logger.debug("Global error: {}", error.getDefaultMessage());
        }
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handles business logic exceptions with appropriate HTTP status.
     * This method processes BusinessLogicException which is thrown when
     * a business rule validation fails.
     *
     * @param ex The business logic exception
     * @return ResponseEntity containing error details with appropriate HTTP status
     */
    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<ApiResponse> handleBusinessLogicException(BusinessLogicException ex, HttpServletRequest request) {
        // Log the exception with the request URL for context
        logger.warn("Business logic exception at {}: {} - {}", 
                request.getRequestURI(), ex.getCode(), ex.getMessage());
        
        // Create error response using the status and code from the exception
        ApiResponse response = ApiResponse.error(ex.getMessage(), ex.getCode());
        
        // Return response with the HTTP status specified in the exception
        return ResponseEntity
                .status(ex.getStatus())
                .body(response);
    }

    /**
     * Handles generic exceptions and returns internal server error.
     * This is a catch-all handler for any unhandled exceptions.
     *
     * @param ex The exception
     * @return ResponseEntity containing error details with HTTP 500 status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        // Log the exception with stack trace for debugging
        logger.error("Unhandled exception at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        
        // For security reasons, do not expose detailed error information to clients
        ApiResponse response = ApiResponse.error(
                "An unexpected error occurred. Please contact support if the problem persists.",
                "INTERNAL_SERVER_ERROR"
        );
        
        // Add request ID or tracking info for support
        // TODO: Implement request tracing ID for better error correlation
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
    
    /**
     * Handles IllegalArgumentException specifically.
     * These exceptions typically represent validation problems at the service layer.
     *
     * @param ex The illegal argument exception
     * @return ResponseEntity containing error details with HTTP 400 status
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        logger.warn("Illegal argument exception: {}", ex.getMessage());
        
        ApiResponse response = ApiResponse.error(ex.getMessage(), "INVALID_ARGUMENT");
        
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
    
    /**
     * Handles resource not found scenarios.
     * This is useful for cases where a requested entity doesn't exist.
     *
     * @param ex The resource not found exception
     * @return ResponseEntity containing error details with HTTP 404 status
     */
    @ExceptionHandler(javax.persistence.EntityNotFoundException.class)
    public ResponseEntity<ApiResponse> handleEntityNotFoundException(Exception ex) {
        logger.warn("Entity not found: {}", ex.getMessage());
        
        ApiResponse response = ApiResponse.error(ex.getMessage(), "RESOURCE_NOT_FOUND");
        
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }
    
    // FIXME: Add specific handlers for security exceptions, connection exceptions,
    // and other expected error scenarios that need special handling
}