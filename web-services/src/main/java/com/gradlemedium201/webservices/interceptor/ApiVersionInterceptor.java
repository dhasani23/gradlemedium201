package com.gradlemedium201.webservices.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ApiVersionInterceptor
 * 
 * API versioning interceptor to handle different API versions. This interceptor extracts
 * the API version from the request (either from headers, URL path, or query parameters),
 * validates it against supported versions, and makes it available to controllers through
 * request attributes.
 *
 * @author gradlemedium201
 * @version 1.0
 */
@Component
public class ApiVersionInterceptor implements HandlerInterceptor {

    private static final String API_VERSION_ATTRIBUTE = "apiVersion";
    private static final String API_VERSION_HEADER = "X-API-Version";
    private static final String ACCEPT_HEADER = "Accept";
    private static final String CONTENT_TYPE_HEADER = "Content-Type";
    
    // Pattern to extract version from URL path like /v1/products
    private static final Pattern URL_VERSION_PATTERN = Pattern.compile("/v(\\d+)/");
    
    // Pattern to extract version from Accept/Content-Type headers like application/vnd.gradlemedium201.v1+json
    private static final Pattern MEDIA_TYPE_VERSION_PATTERN = 
            Pattern.compile("application/vnd\\.gradlemedium201\\.v(\\d+)\\+json");
    
    private final String defaultApiVersion;
    private final Set<String> supportedVersions;
    private final Logger logger;

    /**
     * Constructor with dependency injection
     * 
     * @param defaultApiVersion Default API version from configuration
     * @param supportedVersionsString Comma-separated list of supported API versions
     */
    public ApiVersionInterceptor(
            @Value("${api.versioning.default-version:1}") String defaultApiVersion,
            @Value("${api.versioning.supported-versions:1,2}") String supportedVersionsString) {
        
        this.defaultApiVersion = defaultApiVersion;
        this.supportedVersions = parseSupportedVersions(supportedVersionsString);
        this.logger = LoggerFactory.getLogger(ApiVersionInterceptor.class);
        
        logger.info("API Version Interceptor initialized with default version: {} and supported versions: {}", 
                defaultApiVersion, supportedVersions);
    }

    /**
     * Parse comma-separated supported versions into a Set
     * 
     * @param supportedVersionsString Comma-separated list of supported versions
     * @return Set of supported versions
     */
    private Set<String> parseSupportedVersions(String supportedVersionsString) {
        Set<String> versions = new HashSet<>();
        
        if (supportedVersionsString != null && !supportedVersionsString.isEmpty()) {
            String[] versionArray = supportedVersionsString.split(",");
            for (String version : versionArray) {
                versions.add(version.trim());
            }
        }
        
        // Always ensure the default version is included
        versions.add(defaultApiVersion);
        return Collections.unmodifiableSet(versions);
    }

    /**
     * Pre-handle method that extracts and validates API version from the request.
     * Executes before the actual handler method.
     *
     * @param request The HTTP request
     * @param response The HTTP response
     * @param handler The handler for the request
     * @return boolean True if the execution chain should proceed
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String apiVersion = extractApiVersion(request);
        
        if (!isVersionSupported(apiVersion)) {
            logger.warn("Unsupported API version requested: {}. Defaulting to: {}", apiVersion, defaultApiVersion);
            apiVersion = defaultApiVersion;
            
            // Optionally add a warning header to inform client about version fallback
            response.addHeader("X-API-Version-Warning", 
                "Requested API version is not supported. Using default version: " + defaultApiVersion);
        }
        
        // Set the API version in request context
        setApiVersionInContext(request, apiVersion);
        
        logger.debug("Using API version: {} for request: {}", apiVersion, request.getRequestURI());
        return true;
    }

    /**
     * Extract API version from the request using multiple strategies:
     * 1. Custom header X-API-Version
     * 2. URL path segment (/v1/...)
     * 3. Accept header with versioned media type
     * 4. Content-Type header with versioned media type
     * 5. Query parameter (version=...)
     * 6. Default version as fallback
     *
     * @param request The HTTP request
     * @return String The extracted API version
     */
    public String extractApiVersion(HttpServletRequest request) {
        // Strategy 1: Try explicit header
        String version = request.getHeader(API_VERSION_HEADER);
        if (version != null && !version.isEmpty()) {
            logger.debug("Version extracted from header: {}", version);
            return version;
        }
        
        // Strategy 2: Try URL path pattern /v1/...
        String requestURI = request.getRequestURI();
        Matcher urlMatcher = URL_VERSION_PATTERN.matcher(requestURI);
        if (urlMatcher.find()) {
            version = urlMatcher.group(1);
            logger.debug("Version extracted from URL path: {}", version);
            return version;
        }
        
        // Strategy 3: Try Accept header with media type versioning
        String acceptHeader = request.getHeader(ACCEPT_HEADER);
        if (acceptHeader != null && !acceptHeader.isEmpty()) {
            version = extractVersionFromMediaType(acceptHeader);
            if (version != null) {
                logger.debug("Version extracted from Accept header: {}", version);
                return version;
            }
        }
        
        // Strategy 4: Try Content-Type header with media type versioning
        String contentTypeHeader = request.getHeader(CONTENT_TYPE_HEADER);
        if (contentTypeHeader != null && !contentTypeHeader.isEmpty()) {
            version = extractVersionFromMediaType(contentTypeHeader);
            if (version != null) {
                logger.debug("Version extracted from Content-Type header: {}", version);
                return version;
            }
        }
        
        // Strategy 5: Try query parameter
        String queryVersion = request.getParameter("version");
        if (queryVersion != null && !queryVersion.isEmpty()) {
            logger.debug("Version extracted from query parameter: {}", queryVersion);
            return queryVersion;
        }
        
        // Strategy 6: Default version as fallback
        logger.debug("No version found in request, using default: {}", defaultApiVersion);
        return defaultApiVersion;
    }
    
    /**
     * Extract version from media type string (Accept or Content-Type headers)
     *
     * @param mediaTypeString The media type string to parse
     * @return String The extracted version or null if not found
     */
    private String extractVersionFromMediaType(String mediaTypeString) {
        Matcher matcher = MEDIA_TYPE_VERSION_PATTERN.matcher(mediaTypeString);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * Check if the API version is supported
     *
     * @param version API version to check
     * @return boolean True if the version is supported
     */
    public boolean isVersionSupported(String version) {
        return supportedVersions.contains(version);
    }

    /**
     * Set API version in request context for controllers to access
     *
     * @param request The HTTP request
     * @param version API version to set
     */
    public void setApiVersionInContext(HttpServletRequest request, String version) {
        request.setAttribute(API_VERSION_ATTRIBUTE, version);
    }
    
    /**
     * Get the set of supported API versions
     *
     * @return Set of supported API versions
     */
    public Set<String> getSupportedVersions() {
        return supportedVersions;
    }
    
    /**
     * Get the default API version
     *
     * @return Default API version
     */
    public String getDefaultApiVersion() {
        return defaultApiVersion;
    }
    
    /**
     * Static utility method to get current API version from request
     *
     * @param request The HTTP request
     * @return Current API version or null if not set
     */
    public static String getCurrentApiVersion(HttpServletRequest request) {
        return (String) request.getAttribute(API_VERSION_ATTRIBUTE);
    }
}