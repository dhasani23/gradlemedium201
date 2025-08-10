package com.gradlemedium201.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Utility class for common application-wide operations.
 * This class provides methods for date/time operations, ID generation,
 * and JSON serialization/deserialization.
 * 
 * @since 1.0
 */
public final class ApplicationUtils {
    
    /**
     * Object mapper for JSON operations.
     * Configured with JavaTimeModule for proper serialization of Java 8 date/time types.
     */
    private static final ObjectMapper objectMapper;
    
    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    }
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ApplicationUtils() {
        throw new UnsupportedOperationException("Utility class should not be instantiated");
    }
    
    /**
     * Returns the current timestamp.
     * 
     * @return LocalDateTime representing the current timestamp
     */
    public static LocalDateTime getCurrentTimestamp() {
        return LocalDateTime.now();
    }
    
    /**
     * Formats a date time with the given pattern.
     * 
     * @param dateTime the LocalDateTime to format
     * @param pattern the pattern to use for formatting (e.g., "yyyy-MM-dd HH:mm:ss")
     * @return the formatted date time as a string
     * @throws IllegalArgumentException if pattern is invalid
     */
    public static String formatDateTime(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) {
            return null;
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            return dateTime.format(formatter);
        } catch (IllegalArgumentException e) {
            // TODO: Consider logging the error
            throw new IllegalArgumentException("Invalid date format pattern: " + pattern, e);
        }
    }
    
    /**
     * Generates a unique identifier using UUID.
     * 
     * @return a unique string identifier
     */
    public static String generateUniqueId() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Converts an object to JSON string.
     * 
     * @param object the object to convert to JSON
     * @return JSON string representation of the object
     * @throws RuntimeException if conversion fails
     */
    public static String convertToJson(Object object) {
        if (object == null) {
            return null;
        }
        
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            // FIXME: Handle specific exceptions and provide better error messages
            throw new RuntimeException("Failed to convert object to JSON", e);
        }
    }
    
    /**
     * Parses a JSON string to an object of the specified class.
     * 
     * @param <T> the type of the target object
     * @param json the JSON string to parse
     * @param targetClass the class of the target object
     * @return the parsed object, or null if the JSON string is null or empty
     * @throws RuntimeException if parsing fails
     */
    @SuppressWarnings("unchecked")
    public static <T> T parseJsonToObject(String json, Class<?> targetClass) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        
        try {
            return (T) objectMapper.readValue(json, targetClass);
        } catch (Exception e) {
            // TODO: Add logging with detailed information about the failure
            throw new RuntimeException("Failed to parse JSON to object of type " + 
                    targetClass.getSimpleName(), e);
        }
    }
}