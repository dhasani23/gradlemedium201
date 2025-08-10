package com.gradlemedium201.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration for CORS, interceptors, and web-specific settings.
 * Handles cross-origin resource sharing, interceptor configuration, and message converter setup.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Performance monitoring component for tracking request metrics and timings
     */
    private final PerformanceMonitor performanceMonitor;
    
    /**
     * Constructor to inject dependencies
     * 
     * @param performanceMonitor The performance monitoring component
     */
    @Autowired
    public WebConfig(PerformanceMonitor performanceMonitor) {
        this.performanceMonitor = performanceMonitor;
    }
    
    /**
     * Configures CORS mappings for web endpoints.
     * Allows cross-origin requests from specified origins with controlled methods and headers.
     * 
     * @param registry The CORS registry to configure
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Configure CORS for all API endpoints
        registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:3000", "https://gradlemedium201.com")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("Origin", "Content-Type", "Accept", "Authorization")
            .allowCredentials(true)
            .maxAge(3600); // 1 hour
        
        // Additional mappings for specific endpoints if needed
        registry.addMapping("/public/**")
            .allowedOrigins("*")
            .allowedMethods("GET")
            .allowedHeaders("*")
            .maxAge(1800); // 30 minutes
    }
    
    /**
     * Adds custom interceptors to the web configuration.
     * Registers interceptors for logging, performance monitoring, and authentication.
     * 
     * @param registry The interceptor registry to configure
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Add performance monitoring interceptor
        registry.addInterceptor(new PerformanceInterceptor(performanceMonitor))
            .addPathPatterns("/api/**")
            .excludePathPatterns("/api/health/**", "/api/metrics/**");
        
        // Add logging interceptor for all requests
        registry.addInterceptor(new LoggingInterceptor())
            .addPathPatterns("/**");
        
        // Add authentication interceptor for secured endpoints
        registry.addInterceptor(new AuthenticationInterceptor())
            .addPathPatterns("/api/secure/**");
            
        // TODO: Add additional interceptors for specific business requirements
    }
    
    /**
     * Configures HTTP message converters.
     * Customizes the message conversion process for handling different content types.
     * 
     * @param converters The list of HTTP message converters to configure
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Let the default converters be added first
        WebMvcConfigurer.super.configureMessageConverters(converters);
        
        // Add custom JSON converter with specific settings
        // FIXME: Current JSON converter has performance issues with large payloads
        converters.add(new CustomJsonConverter());
        
        // Add custom XML converter if needed
        converters.add(new CustomXmlConverter());
        
        // Configure additional converters for specific media types
        // TODO: Add support for CSV and PDF content types
    }
    
    /**
     * Custom JSON converter class for specific JSON formatting needs
     */
    private static class CustomJsonConverter implements HttpMessageConverter<Object> {
        // Implementation details omitted for brevity
        // This would normally contain a complete implementation of HttpMessageConverter
        
        // TODO: Implement required methods for a functional HttpMessageConverter
    }
    
    /**
     * Custom XML converter class for handling XML content
     */
    private static class CustomXmlConverter implements HttpMessageConverter<Object> {
        // Implementation details omitted for brevity
        // This would normally contain a complete implementation of HttpMessageConverter
        
        // TODO: Implement required methods for a functional HttpMessageConverter
    }
    
    /**
     * Performance monitoring interceptor to track request execution time
     */
    private static class PerformanceInterceptor implements org.springframework.web.servlet.HandlerInterceptor {
        
        private final PerformanceMonitor performanceMonitor;
        
        public PerformanceInterceptor(PerformanceMonitor performanceMonitor) {
            this.performanceMonitor = performanceMonitor;
        }
        
        @Override
        public boolean preHandle(javax.servlet.http.HttpServletRequest request, 
                                javax.servlet.http.HttpServletResponse response, 
                                Object handler) {
            request.setAttribute("startTime", System.currentTimeMillis());
            return true;
        }
        
        @Override
        public void afterCompletion(javax.servlet.http.HttpServletRequest request, 
                                   javax.servlet.http.HttpServletResponse response, 
                                   Object handler, Exception ex) {
            long startTime = (Long) request.getAttribute("startTime");
            long executionTime = System.currentTimeMillis() - startTime;
            
            performanceMonitor.recordRequestTime(request.getRequestURI(), executionTime);
            
            if (executionTime > 1000) {
                // Log slow requests
                // TODO: Implement proper logging for slow requests
            }
        }
    }
    
    /**
     * Logging interceptor for request/response logging
     */
    private static class LoggingInterceptor implements org.springframework.web.servlet.HandlerInterceptor {
        // Implementation details omitted for brevity
    }
    
    /**
     * Authentication interceptor for secured endpoints
     */
    private static class AuthenticationInterceptor implements org.springframework.web.servlet.HandlerInterceptor {
        // Implementation details omitted for brevity
    }
}