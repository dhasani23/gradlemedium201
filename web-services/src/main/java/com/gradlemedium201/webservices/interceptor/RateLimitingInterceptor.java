package com.gradlemedium201.webservices.interceptor;

import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * RateLimitingInterceptor
 *
 * Rate limiting interceptor to prevent API abuse and ensure fair usage
 * of the web services. Tracks request frequency per client IP address
 * or API key and blocks excessive requests to prevent service degradation.
 *
 * @author gradlemedium201
 * @version 1.0
 */
public class RateLimitingInterceptor implements HandlerInterceptor {

    /**
     * Maximum requests allowed per minute per client
     * Default is 60 requests per minute (1 request per second on average)
     */
    private int requestLimitPerMinute = 60;

    /**
     * Map to track request timestamps per client IP or API key
     * Key: Client identifier (IP address or API key)
     * Value: List of timestamps of requests made by this client
     */
    private final Map<String, List<Long>> requestTracker = new ConcurrentHashMap<>();

    /**
     * Logger for rate limiting events
     */
    private final Logger logger = Logger.getLogger(RateLimitingInterceptor.class.getName());

    /**
     * Time window in milliseconds (1 minute = 60000 ms)
     */
    private static final long TIME_WINDOW_MS = 60000;

    /**
     * Default constructor
     */
    public RateLimitingInterceptor() {
        // Use default rate limit
    }

    /**
     * Constructor with custom rate limit
     *
     * @param requestLimitPerMinute Maximum requests allowed per minute per client
     */
    public RateLimitingInterceptor(int requestLimitPerMinute) {
        if (requestLimitPerMinute <= 0) {
            throw new IllegalArgumentException("Request limit per minute must be positive");
        }
        this.requestLimitPerMinute = requestLimitPerMinute;
    }

    /**
     * Check rate limit before processing request
     * Implements pre-handle method of HandlerInterceptor
     *
     * @param request The HTTP request
     * @param response The HTTP response
     * @param handler The handler for the request
     * @return boolean True if the request should proceed, false if rate limited
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String clientId = getClientIdentifier(request);
        
        // Check if the client has exceeded the rate limit
        if (isRateLimitExceeded(clientId)) {
            // Client has exceeded rate limit, return 429 Too Many Requests
            logger.warning("Rate limit exceeded for client: " + clientId);
            response.setStatus(429); // 429 is the status code for Too Many Requests
            response.setHeader("X-Rate-Limit-Limit", String.valueOf(requestLimitPerMinute));
            response.setHeader("X-Rate-Limit-Reset", String.valueOf(getResetTimeInSeconds()));
            
            try {
                response.getWriter().write("Rate limit exceeded. Please try again later.");
                response.getWriter().flush();
            } catch (Exception e) {
                logger.severe("Error writing rate limit response: " + e.getMessage());
            }
            
            return false;
        }
        
        // Update the request count for this client
        updateRequestCount(clientId);
        
        // Add rate limit headers to response
        response.setHeader("X-Rate-Limit-Limit", String.valueOf(requestLimitPerMinute));
        response.setHeader("X-Rate-Limit-Remaining", 
            String.valueOf(Math.max(0, requestLimitPerMinute - getCurrentRequestCount(clientId))));
        
        return true;
    }
    
    /**
     * Check if client has exceeded rate limit
     *
     * @param clientId The client identifier (IP or API key)
     * @return boolean True if rate limit exceeded, false otherwise
     */
    public boolean isRateLimitExceeded(String clientId) {
        if (!requestTracker.containsKey(clientId)) {
            return false;
        }
        
        List<Long> requestTimestamps = requestTracker.get(clientId);
        long currentTime = Instant.now().toEpochMilli();
        
        // Clean up old request timestamps outside the time window
        List<Long> recentRequests = requestTimestamps.stream()
            .filter(timestamp -> currentTime - timestamp < TIME_WINDOW_MS)
            .collect(Collectors.toList());
        
        // Store the filtered list back
        requestTracker.put(clientId, recentRequests);
        
        // Check if the number of recent requests exceeds the limit
        return recentRequests.size() >= requestLimitPerMinute;
    }

    /**
     * Update request count for client
     * Adds current timestamp to the client's request history
     *
     * @param clientId The client identifier (IP or API key)
     */
    public void updateRequestCount(String clientId) {
        long currentTime = Instant.now().toEpochMilli();
        
        requestTracker.computeIfAbsent(clientId, k -> new ArrayList<>()).add(currentTime);
        
        // Periodically clean up the request tracker map to prevent memory leaks
        // This is a simple implementation. In production, consider a more robust solution.
        if (currentTime % 100 == 0) { // Occasionally clean up (not on every request)
            cleanupRequestTracker();
        }
    }

    /**
     * Extract client identifier from request
     * Uses API key from header if present, otherwise uses IP address
     *
     * @param request The HTTP request
     * @return String The client identifier
     */
    public String getClientIdentifier(HttpServletRequest request) {
        // First try to get API key from header (if your API uses keys)
        String apiKey = request.getHeader("X-API-Key");
        if (apiKey != null && !apiKey.isEmpty()) {
            return "api:" + apiKey;
        }
        
        // Fall back to client IP address
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty()) {
            clientIp = request.getRemoteAddr();
        }
        
        return "ip:" + clientIp;
    }

    /**
     * Get current request count for a client within the time window
     *
     * @param clientId The client identifier
     * @return int The number of requests in the current time window
     */
    private int getCurrentRequestCount(String clientId) {
        if (!requestTracker.containsKey(clientId)) {
            return 0;
        }
        
        long currentTime = Instant.now().toEpochMilli();
        return (int) requestTracker.get(clientId).stream()
            .filter(timestamp -> currentTime - timestamp < TIME_WINDOW_MS)
            .count();
    }
    
    /**
     * Get reset time in seconds
     * 
     * @return long Seconds until rate limit resets
     */
    private long getResetTimeInSeconds() {
        // Rate limit resets after the time window passes
        return TIME_WINDOW_MS / 1000;
    }
    
    /**
     * Clean up old entries in the request tracker to prevent memory leaks
     */
    private void cleanupRequestTracker() {
        long currentTime = Instant.now().toEpochMilli();
        long cutoffTime = currentTime - TIME_WINDOW_MS;
        
        // For each client, remove timestamps older than the cutoff
        requestTracker.entrySet().forEach(entry -> {
            List<Long> filteredTimestamps = entry.getValue().stream()
                .filter(timestamp -> timestamp >= cutoffTime)
                .collect(Collectors.toList());
            
            if (filteredTimestamps.isEmpty()) {
                requestTracker.remove(entry.getKey());
            } else {
                entry.setValue(filteredTimestamps);
            }
        });
        
        logger.fine("Cleaned up request tracker. Current size: " + requestTracker.size());
    }
    
    /**
     * Set the request limit per minute
     *
     * @param requestLimitPerMinute Maximum requests allowed per minute per client
     */
    public void setRequestLimitPerMinute(int requestLimitPerMinute) {
        if (requestLimitPerMinute <= 0) {
            throw new IllegalArgumentException("Request limit per minute must be positive");
        }
        this.requestLimitPerMinute = requestLimitPerMinute;
    }
    
    /**
     * Get the current request limit per minute
     *
     * @return int The current request limit per minute
     */
    public int getRequestLimitPerMinute() {
        return requestLimitPerMinute;
    }
}