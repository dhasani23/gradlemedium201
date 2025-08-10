package com.gradlemedium201.webservices.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gradlemedium201.webservices.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Custom authentication entry point for handling unauthorized access attempts.
 * This class provides the implementation for responding to unauthenticated requests
 * with appropriate HTTP status codes and JSON error messages.
 */
@Component
public class CustomAuthenticationEntryPoint implements org.springframework.security.web.AuthenticationEntryPoint {

    private final Logger logger;
    private final ObjectMapper objectMapper;

    /**
     * Constructor for AuthenticationEntryPoint
     * 
     * @param objectMapper for JSON response serialization
     */
    public CustomAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.logger = LoggerFactory.getLogger(CustomAuthenticationEntryPoint.class);
        this.objectMapper = objectMapper;
    }

    /**
     * Method called when a user tries to access a secured REST resource without providing valid credentials.
     * This method sends a 401 Unauthorized response with a JSON error message.
     *
     * @param request the HttpServletRequest that resulted in an AuthenticationException
     * @param response the HttpServletResponse to modify
     * @param authException the exception that caused the invocation
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        logger.error("Unauthorized access attempt: {}", authException.getMessage());
        
        // Log additional request information for debugging
        logger.debug("Request URL: {}", request.getRequestURL());
        logger.debug("Request method: {}", request.getMethod());
        logger.debug("Remote address: {}", request.getRemoteAddr());
        
        // Set response status and content type
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        
        // Create error response
        ApiResponse errorResponse = createErrorResponse(
                "Authentication failed: " + authException.getMessage());
        
        // Write response
        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }
    
    /**
     * Creates a standardized error response for authentication failures
     *
     * @param message the error message
     * @return ApiResponse object with error details
     */
    private ApiResponse createErrorResponse(String message) {
        ApiResponse response = new ApiResponse();
        response.setSuccess(false);
        response.setMessage(message);
        
        // TODO: Add more detailed error information for specific authentication failures
        
        // FIXME: Consider adding information about how to authenticate properly in development environments
        
        return response;
    }
}