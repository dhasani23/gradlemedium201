package com.gradlemedium201.configuration.web;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Configuration properties specific to CORS (Cross-Origin Resource Sharing).
 * This class holds settings used by the WebConfiguration to configure CORS behavior.
 */
@Component
@ConfigurationProperties(prefix = "application.web.cors")
public class CorsProperties {
    
    /**
     * Whether CORS is enabled.
     */
    private boolean enabled = true;
    
    /**
     * List of allowed origins for CORS requests.
     * Default is localhost:8080.
     */
    private List<String> allowedOrigins = new ArrayList<>(Arrays.asList("http://localhost:8080"));
    
    /**
     * List of allowed HTTP methods for CORS requests.
     */
    private String[] allowedMethods = {"GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"};
    
    /**
     * List of allowed HTTP headers for CORS requests.
     */
    private String[] allowedHeaders = {"Origin", "Content-Type", "Accept", "Authorization"};
    
    /**
     * Whether to allow credentials (cookies, authorization headers) in CORS requests.
     */
    private boolean allowCredentials = true;
    
    /**
     * Maximum age in seconds that results can be cached by browsers.
     */
    private long maxAge = 3600;
    
    /**
     * List of exposed headers in CORS requests.
     */
    private String[] exposedHeaders = {"Authorization", "Content-Disposition"};

    // Getters and setters

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getAllowedOrigins() {
        return allowedOrigins;
    }

    public void setAllowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    public String[] getAllowedMethods() {
        return allowedMethods;
    }

    public void setAllowedMethods(String[] allowedMethods) {
        this.allowedMethods = allowedMethods;
    }

    public String[] getAllowedHeaders() {
        return allowedHeaders;
    }

    public void setAllowedHeaders(String[] allowedHeaders) {
        this.allowedHeaders = allowedHeaders;
    }

    public boolean isAllowCredentials() {
        return allowCredentials;
    }

    public void setAllowCredentials(boolean allowCredentials) {
        this.allowCredentials = allowCredentials;
    }

    public long getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(long maxAge) {
        this.maxAge = maxAge;
    }

    public String[] getExposedHeaders() {
        return exposedHeaders;
    }

    public void setExposedHeaders(String[] exposedHeaders) {
        this.exposedHeaders = exposedHeaders;
    }
}