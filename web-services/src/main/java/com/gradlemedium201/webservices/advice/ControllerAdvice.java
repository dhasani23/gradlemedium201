package com.gradlemedium201.webservices.advice;

import com.gradlemedium201.commonutils.logging.Logger;
import com.gradlemedium201.webservices.util.RequestIdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.HandlerMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Global controller advice for cross-cutting concerns like logging, monitoring, 
 * and response transformation. This class adds common functionality to all controllers
 * in the application without requiring explicit configuration in each controller.
 */
@org.springframework.web.bind.annotation.ControllerAdvice
public class ControllerAdvice {

    /**
     * Logger instance for controller advice
     */
    private final Logger logger;
    
    /**
     * Generator for unique request IDs
     */
    private final RequestIdGenerator requestIdGenerator;
    
    /**
     * Request attribute name for storing request ID
     */
    private static final String REQUEST_ID_ATTRIBUTE = "requestId";
    
    /**
     * Request header for request ID
     */
    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    
    /**
     * Response header for request tracking
     */
    private static final String TRACKING_HEADER = "X-Tracking-ID";

    /**
     * Constructor for dependency injection
     * 
     * @param logger Logger instance for request/response logging
     * @param requestIdGenerator Generator for unique request IDs
     */
    @Autowired
    public ControllerAdvice(Logger logger, RequestIdGenerator requestIdGenerator) {
        this.logger = new Logger(ControllerAdvice.class);
        this.requestIdGenerator = requestIdGenerator;
    }
    
    /**
     * Add unique request ID to all controller responses.
     * This method is executed before any controller method and adds a request ID
     * to the model that can be used in views or other response processing.
     * 
     * @param model Spring MVC model object
     * @param request The HTTP servlet request
     */
    @ModelAttribute
    public void addRequestId(Model model, HttpServletRequest request) {
        // Check if request already has an ID (from header)
        String requestId = request.getHeader(REQUEST_ID_HEADER);
        
        // If no request ID is present, generate a new one
        if (requestId == null || requestId.trim().isEmpty()) {
            requestId = requestIdGenerator.generateRequestId();
            // Store it as a request attribute so other components can access it
            request.setAttribute(REQUEST_ID_ATTRIBUTE, requestId);
        }
        
        // Add to model for view rendering
        model.addAttribute(REQUEST_ID_ATTRIBUTE, requestId);
        
        // Add to logging context
        logger.setContextValue(REQUEST_ID_ATTRIBUTE, requestId);
    }
    
    /**
     * Log incoming request details for monitoring.
     * This method captures important request information for auditing and debugging.
     * 
     * @param request The HTTP servlet request
     */
    @ModelAttribute
    public void logRequestDetails(HttpServletRequest request) {
        // Extract relevant request information
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String queryString = request.getQueryString();
        String clientIp = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        String requestId = (String) request.getAttribute(REQUEST_ID_ATTRIBUTE);
        
        // Add to logging context
        Map<String, String> context = new HashMap<String, String>();
        context.put("method", method);
        context.put("uri", uri);
        context.put("clientIp", clientIp);
        context.put("requestId", requestId != null ? requestId : "");
        
        // Extract path variables if available
        @SuppressWarnings("unchecked")
        Map<String, String> pathVariables = (Map<String, String>) request.getAttribute(
                HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        
        if (pathVariables != null && !pathVariables.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            boolean first = true;
            for (Map.Entry<String, String> entry : pathVariables.entrySet()) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(entry.getKey()).append("=").append(entry.getValue());
                first = false;
            }
            sb.append("}");
            context.put("pathVariables", sb.toString());
        }
        
        // Log the request details
        logger.info(String.format("Request received: %s %s%s from %s", 
                method, uri, 
                queryString != null ? "?" + queryString : "", 
                clientIp), 
                context);
                
        // FIXME: Consider adding request body logging for non-GET requests, 
        // but need to handle sensitive data appropriately
    }
    
    /**
     * Add common headers to all responses.
     * This method enhances responses with additional headers for tracking, caching, etc.
     * 
     * @param response The HTTP servlet response
     */
    @ModelAttribute
    public void enhanceResponseHeaders(HttpServletResponse response, HttpServletRequest request) {
        // Add request ID as a tracking header
        String requestId = (String) request.getAttribute(REQUEST_ID_ATTRIBUTE);
        if (requestId != null) {
            response.addHeader(TRACKING_HEADER, requestId);
        }
        
        // Add security headers
        response.addHeader("X-Content-Type-Options", "nosniff");
        response.addHeader("X-XSS-Protection", "1; mode=block");
        response.addHeader("X-Frame-Options", "DENY");
        
        // TODO: Add more sophisticated security headers based on requirements
        // TODO: Consider adding content security policy headers
        
        // Performance and caching headers are typically set per-endpoint
        // so we don't set them globally here
    }
    
    /**
     * Extract client IP address from request, handling proxy scenarios.
     * 
     * @param request The HTTP servlet request
     * @return The client's IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        String clientIp = forwardedFor != null ? forwardedFor : request.getRemoteAddr();
            
        // If X-Forwarded-For contains multiple IPs, take the first one which is the client IP
        if (clientIp != null && clientIp.contains(",")) {
            clientIp = clientIp.split(",")[0].trim();
        }
        
        return clientIp;
    }
}