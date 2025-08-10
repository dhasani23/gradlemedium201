package com.gradlemedium201.webservices.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gradlemedium201.webservices.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Custom access denied handler for handling authorization failures.
 * This handler is triggered when an authenticated user tries to access
 * a resource they don't have sufficient permissions for.
 */
@Component
public class AccessDeniedHandler implements org.springframework.security.web.access.AccessDeniedHandler {

    /**
     * Logger for access denied handler
     */
    private final Logger logger = LoggerFactory.getLogger(AccessDeniedHandler.class);

    /**
     * ObjectMapper for JSON response serialization
     */
    private final ObjectMapper objectMapper;

    /**
     * Constructor for dependency injection
     *
     * @param objectMapper JSON serializer
     */
    public AccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Handle access denied scenarios and send appropriate response
     * Responds with a 403 Forbidden status and a JSON payload
     *
     * @param request the HttpServletRequest
     * @param response the HttpServletResponse
     * @param accessDeniedException the exception that triggered this handler
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) {
        logger.warn("Access denied to path: {}, user: {}, reason: {}",
                request.getRequestURI(),
                request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous",
                accessDeniedException.getMessage());
        
        try {
            // Set response status and content type
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            // Create access denied response
            ApiResponse errorResponse = createAccessDeniedResponse(
                    "Access denied: You don't have permission to access this resource");
            
            // Write response as JSON
            objectMapper.writeValue(response.getOutputStream(), errorResponse);
            
        } catch (IOException e) {
            // FIXME: Find a better way to handle this exception without throwing it
            logger.error("Failed to write access denied response", e);
        }
        
        // TODO: Consider adding audit logging for security events
    }

    /**
     * Create response for access denied scenarios
     *
     * @param message the error message
     * @return a formatted ApiResponse
     */
    protected ApiResponse createAccessDeniedResponse(String message) {
        ApiResponse response = new ApiResponse();
        response.setSuccess(false);
        response.setMessage(message);
        response.setData(null);
        response.setTimestamp(LocalDateTime.now());
        
        return response;
    }
}