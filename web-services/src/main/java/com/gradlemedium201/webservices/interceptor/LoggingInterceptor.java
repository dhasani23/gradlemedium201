package com.gradlemedium201.webservices.interceptor;

import com.gradlemedium201.commonutils.logging.Logger;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Enumeration;
import java.util.UUID;

/**
 * LoggingInterceptor
 *
 * An HTTP request/response logging interceptor for audit and debugging purposes.
 * Logs incoming requests and their responses for traceability and monitoring.
 * Can be configured to include headers and payload information.
 *
 * @author gradlemedium201
 * @version 1.0
 */
public class LoggingInterceptor implements HandlerInterceptor {

    private final Logger logger;
    private boolean includeHeaders;
    private boolean includePayload;

    // Request attribute to store the request ID for correlation
    private static final String REQUEST_ID_ATTRIBUTE = "requestId";
    // Request attribute to store the start time
    private static final String START_TIME_ATTRIBUTE = "startTime";

    /**
     * Constructor with Logger
     *
     * @param logger The logger instance to use for HTTP logging
     */
    public LoggingInterceptor(Logger logger) {
        this(logger, true, false);
    }

    /**
     * Constructor with all parameters
     *
     * @param logger The logger instance to use for HTTP logging
     * @param includeHeaders Flag to include headers in logging
     * @param includePayload Flag to include request/response payload in logging
     */
    public LoggingInterceptor(Logger logger, boolean includeHeaders, boolean includePayload) {
        this.logger = logger;
        this.includeHeaders = includeHeaders;
        this.includePayload = includePayload;
    }

    /**
     * Pre-handle method that logs incoming HTTP request details.
     * Executes before the actual handler method.
     *
     * @param request The HTTP request
     * @param response The HTTP response
     * @param handler The handler for the request
     * @return boolean True if the execution chain should proceed
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Generate unique ID for request tracking
        String requestId = UUID.randomUUID().toString();
        request.setAttribute(REQUEST_ID_ATTRIBUTE, requestId);
        request.setAttribute(START_TIME_ATTRIBUTE, System.currentTimeMillis());

        // Log basic request information
        StringBuilder logMessage = new StringBuilder();
        logMessage.append(String.format("[%s] Request: %s %s", 
            requestId, 
            request.getMethod(), 
            request.getRequestURI()));

        // Add query string if present
        if (request.getQueryString() != null) {
            logMessage.append("?").append(request.getQueryString());
        }

        // Add client info
        logMessage.append(String.format(" from %s", request.getRemoteAddr()));
        
        // Log headers if configured
        if (includeHeaders) {
            logMessage.append("\nHeaders: {");
            Enumeration<String> headerNames = request.getHeaderNames();
            boolean first = true;
            while (headerNames.hasMoreElements()) {
                if (!first) {
                    logMessage.append(", ");
                }
                first = false;
                
                String headerName = headerNames.nextElement();
                // Skip sensitive headers
                if (shouldLogHeader(headerName)) {
                    logMessage.append(String.format("%s: %s", 
                        headerName, 
                        request.getHeader(headerName)));
                } else {
                    logMessage.append(String.format("%s: [REDACTED]", headerName));
                }
            }
            logMessage.append("}");
        }
        
        // TODO: Add payload logging if configured and request has a body
        if (includePayload) {
            // FIXME: Implement request body logging without consuming the input stream
            // This requires special handling to ensure the request body can still be read by the controller
        }
        
        logger.info(logMessage.toString());
        return true;
    }

    /**
     * Post-handle method that logs HTTP response details.
     * Executes after the handler method but before the view is rendered.
     *
     * @param request The HTTP request
     * @param response The HTTP response
     * @param handler The handler for the request
     * @param modelAndView The model and view
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, 
                          Object handler, ModelAndView modelAndView) {
        String requestId = (String) request.getAttribute(REQUEST_ID_ATTRIBUTE);
        
        // Log basic response information
        StringBuilder logMessage = new StringBuilder();
        logMessage.append(String.format("[%s] Response: status=%d", 
            requestId, 
            response.getStatus()));
        
        // Log headers if configured
        if (includeHeaders) {
            logMessage.append("\nResponse Headers: {");
            boolean first = true;
            for (String headerName : response.getHeaderNames()) {
                if (!first) {
                    logMessage.append(", ");
                }
                first = false;
                
                // Skip sensitive headers
                if (shouldLogHeader(headerName)) {
                    logMessage.append(String.format("%s: %s", 
                        headerName, 
                        response.getHeader(headerName)));
                } else {
                    logMessage.append(String.format("%s: [REDACTED]", headerName));
                }
            }
            logMessage.append("}");
        }

        // TODO: Add response body logging if configured
        if (includePayload) {
            // FIXME: Implement response body logging
            // This requires a custom response wrapper to capture the response body
        }

        logger.info(logMessage.toString());
    }

    /**
     * After-completion method that logs request completion and any exceptions.
     * Executes after the complete request has been processed.
     *
     * @param request The HTTP request
     * @param response The HTTP response
     * @param handler The handler for the request
     * @param ex Any exception thrown during processing
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                               Object handler, Exception ex) {
        String requestId = (String) request.getAttribute(REQUEST_ID_ATTRIBUTE);
        Long startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
        long duration = System.currentTimeMillis() - startTime;
        
        StringBuilder logMessage = new StringBuilder();
        logMessage.append(String.format("[%s] Request completed in %d ms", requestId, duration));
        
        // Log exception details if present
        if (ex != null) {
            logMessage.append(String.format("\nException: %s - %s", 
                ex.getClass().getName(), 
                ex.getMessage()));
            logger.error(logMessage.toString(), ex);
        } else {
            logger.info(logMessage.toString());
        }
    }
    
    /**
     * Checks if a header should be logged or redacted due to sensitivity
     * 
     * @param headerName Name of the header to check
     * @return boolean True if the header should be logged
     */
    private boolean shouldLogHeader(String headerName) {
        String headerLower = headerName.toLowerCase();
        
        // List of sensitive headers that should be redacted
        return !(headerLower.contains("authorization") || 
               headerLower.contains("cookie") || 
               headerLower.contains("token") || 
               headerLower.contains("password") || 
               headerLower.contains("secret"));
    }
    
    /**
     * Sets whether headers should be included in logs
     * 
     * @param includeHeaders Flag to include headers in logging
     */
    public void setIncludeHeaders(boolean includeHeaders) {
        this.includeHeaders = includeHeaders;
    }
    
    /**
     * Sets whether request/response payload should be included in logs
     * 
     * @param includePayload Flag to include request/response payload in logging
     */
    public void setIncludePayload(boolean includePayload) {
        this.includePayload = includePayload;
    }
}