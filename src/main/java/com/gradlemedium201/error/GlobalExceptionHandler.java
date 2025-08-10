package com.gradlemedium201.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for managing uncaught exceptions across the application.
 * Provides centralized exception handling for REST controllers.
 */
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // Logger for exception handling
    private final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    // Service for centralized error handling
    @Autowired
    private ErrorHandlingService errorHandlingService;
    
    /**
     * Handles generic exceptions.
     * 
     * @param ex The exception that was thrown
     * @param request The web request during which the exception was thrown
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex, WebRequest request) {
        String context = request.getDescription(false);
        logger.error("Unhandled exception occurred: {}", ex.getMessage(), ex);
        
        // Delegate to error handling service for centralized processing
        errorHandlingService.handleError(ex, "Global handler - " + context);
        
        // Build and return standard error response
        Map<String, Object> errorResponse = buildErrorResponse(
                "An unexpected error occurred. Please try again later.", 
                HttpStatus.INTERNAL_SERVER_ERROR);
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Handles validation exceptions thrown by the @Valid annotation.
     * 
     * @param ex The method argument validation exception
     * @return ResponseEntity with validation error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        logger.warn("Validation error: {}", ex.getMessage());
        
        // Collect all field errors into a map
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        fieldError -> fieldError.getField(),
                        fieldError -> fieldError.getDefaultMessage(),
                        (existing, replacement) -> existing + ", " + replacement
                ));
        
        // Build standard error response
        Map<String, Object> errorResponse = buildErrorResponse(
                "Validation failed. Please check the provided data.",
                HttpStatus.BAD_REQUEST);
        
        // Add field-specific errors
        errorResponse.put("fieldErrors", fieldErrors);
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handles constraint violation exceptions.
     * 
     * @param ex The constraint violation exception
     * @param request The web request during which the exception was thrown
     * @return ResponseEntity with validation error details
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(
            ConstraintViolationException ex, WebRequest request) {
        
        String context = request.getDescription(false);
        logger.warn("Constraint violation: {}", ex.getMessage());
        errorHandlingService.handleError(ex, "Validation error - " + context);
        
        // Collect all constraint violations
        Map<String, String> violations = ex.getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        violation -> violation.getMessage(),
                        (existing, replacement) -> existing + ", " + replacement
                ));
        
        // Build standard error response
        Map<String, Object> errorResponse = buildErrorResponse(
                "Validation constraints violated",
                HttpStatus.BAD_REQUEST);
        
        // Add constraint violations
        errorResponse.put("violations", violations);
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handles resource not found exceptions.
     * 
     * @param ex The exception that was thrown
     * @param request The web request during which the exception was thrown
     * @return ResponseEntity with not found error details
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {
        
        String context = request.getDescription(false);
        logger.info("Resource not found: {}", ex.getMessage());
        errorHandlingService.handleError(ex, "Resource not found - " + context);
        
        // Build and return standard error response
        Map<String, Object> errorResponse = buildErrorResponse(
                ex.getMessage(),
                HttpStatus.NOT_FOUND);
        
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Builds standardized error response object.
     * 
     * @param message Error message to include
     * @param status HTTP status for the response
     * @return Map containing standardized error response fields
     */
    private Map<String, Object> buildErrorResponse(String message, HttpStatus status) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("status", status.value());
        errorResponse.put("error", status.getReasonPhrase());
        errorResponse.put("message", message);
        
        // Add a unique error reference ID that can be used for tracking
        errorResponse.put("errorId", generateErrorId());
        
        return errorResponse;
    }
    
    /**
     * Generates a unique error ID for tracking purposes.
     * 
     * @return String containing a unique error identifier
     */
    private String generateErrorId() {
        return String.format("%d-%s", System.currentTimeMillis(), 
                java.util.UUID.randomUUID().toString().substring(0, 8));
    }
    
    /**
     * Custom exception for resource not found errors.
     */
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
        
        public ResourceNotFoundException(String resourceType, Object identifier) {
            super(String.format("%s with id '%s' not found", resourceType, identifier));
        }
    }
    
    // TODO: Add more specific exception handlers for business-specific exceptions
    // TODO: Implement internationalization support for error messages
    
    // FIXME: Current implementation exposes too much information in production environments
    // Need to add environment-specific error responses
    // FIXME: Error ID generation should be improved for better tracking and logging correlation
}