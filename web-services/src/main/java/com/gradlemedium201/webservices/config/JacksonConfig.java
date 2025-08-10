package com.gradlemedium201.webservices.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import java.text.SimpleDateFormat;

/**
 * Jackson JSON serialization/deserialization configuration for REST APIs.
 * This configuration class customizes the behavior of Jackson for properly handling
 * JSON serialization and deserialization in the web-services module.
 */
@Configuration
public class JacksonConfig {

    /**
     * Default date format for JSON serialization.
     * ISO 8601 format is used as the default for consistency across the application.
     */
    private final String dateFormat = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";

    /**
     * Configure ObjectMapper bean for JSON processing.
     * This bean will be used throughout the application for consistent JSON handling.
     *
     * @return A configured ObjectMapper instance
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = Jackson2ObjectMapperBuilder.json().build();
        
        // Configure serialization and deserialization features
        configureSerializationFeatures(mapper);
        configureDeserializationFeatures(mapper);
        
        // Register additional Jackson modules
        registerModules(mapper);
        
        // Configure date formatting
        mapper.setDateFormat(new SimpleDateFormat(dateFormat));
        
        return mapper;
    }
    
    /**
     * Configure JSON serialization features.
     * These settings control how Java objects are converted to JSON.
     *
     * @param mapper The ObjectMapper to configure
     */
    public void configureSerializationFeatures(ObjectMapper mapper) {
        // Don't include null values in JSON output
        mapper.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
        
        // Don't fail on empty beans
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        
        // Write dates as strings instead of timestamps
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        
        // Pretty print JSON output in development environments
        // TODO: Make this configurable based on active profile
        mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
        
        // FIXME: Properly handle Java 8 Optional types in serialization
    }
    
    /**
     * Configure JSON deserialization features.
     * These settings control how JSON is converted back to Java objects.
     *
     * @param mapper The ObjectMapper to configure
     */
    public void configureDeserializationFeatures(ObjectMapper mapper) {
        // Be lenient with unknown properties in JSON
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        // Handle single value as array when needed
        mapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
        
        // Allow empty strings to be accepted for numeric types
        mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
        
        // FIXME: Add custom deserializers for legacy date formats for backward compatibility
    }
    
    /**
     * Register Jackson modules for specialized types.
     * These modules help handle specific Java types like Java 8 date/time classes.
     *
     * @param mapper The ObjectMapper to configure
     */
    public void registerModules(ObjectMapper mapper) {
        // Register module for Java 8 date/time types (java.time.*)
        mapper.registerModule(new JavaTimeModule());
        
        // TODO: Consider adding other modules like Joda-Time module if needed
        // TODO: Add custom module for application-specific serialization/deserialization
    }
}