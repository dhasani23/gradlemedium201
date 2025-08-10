package com.gradlemedium201.webservices.util;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Utility class for generating unique request IDs for tracking requests through the system.
 * These IDs are useful for correlating logs across different components and for debugging.
 */
@Component
public class RequestIdGenerator {
    
    private static final String PREFIX = "REQ-";
    private final AtomicLong counter = new AtomicLong(0);
    
    /**
     * Generates a unique request ID based on a counter combined with a timestamp.
     * This provides a more readable alternative to pure UUIDs for request tracking.
     *
     * @return A unique request ID string
     */
    public String generateRequestId() {
        return PREFIX + System.currentTimeMillis() + "-" + counter.incrementAndGet();
    }
    
    /**
     * Generates a UUID-based request ID.
     * This provides a universally unique identifier for cases where that is required.
     *
     * @return A UUID-based request ID string
     */
    public String generateUuidRequestId() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Generates a custom format request ID with the provided prefix.
     * 
     * @param prefix Custom prefix to use instead of the default
     * @return A unique request ID string with custom prefix
     */
    public String generateRequestId(String prefix) {
        return prefix + System.currentTimeMillis() + "-" + counter.incrementAndGet();
    }
}