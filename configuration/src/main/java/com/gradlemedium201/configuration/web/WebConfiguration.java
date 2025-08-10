package com.gradlemedium201.configuration.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

/**
 * Web configuration class for MVC settings, CORS, and web-related configurations.
 * Implements WebMvcConfigurer to customize the default Spring MVC configuration.
 * 
 * This class handles:
 * - CORS (Cross-Origin Resource Sharing) configuration
 * - Static resource handlers configuration
 * - HTTP message converters configuration
 */
@Configuration
public class WebConfiguration implements WebMvcConfigurer {

    /**
     * CORS configuration properties
     */
    private final CorsProperties corsProperties;
    
    /**
     * List of allowed origins for CORS
     */
    private final List<String> allowedOrigins;

    /**
     * Constructs a new WebConfiguration with the specified CORS properties.
     * 
     * @param corsProperties the CORS configuration properties
     */
    @Autowired
    public WebConfiguration(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
        this.allowedOrigins = corsProperties.getAllowedOrigins();
    }

    /**
     * Configures Cross-Origin Resource Sharing (CORS) mappings.
     * This enables controlled access to resources from different domains.
     * 
     * @param registry the CORS registry to configure
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Only configure CORS if it's enabled
        if (!corsProperties.isEnabled()) {
            return;
        }

        registry.addMapping("/**")
            .allowedOrigins(allowedOrigins.toArray(new String[0]))
            .allowedMethods(corsProperties.getAllowedMethods())
            .allowedHeaders(corsProperties.getAllowedHeaders())
            .allowCredentials(corsProperties.isAllowCredentials())
            .exposedHeaders(corsProperties.getExposedHeaders())
            .maxAge(corsProperties.getMaxAge());
            
        // TODO: Add environment-specific CORS configurations
        // FIXME: Consider security implications of wildcard origins if present
    }

    /**
     * Configures static resource handlers.
     * This method sets up mappings between URL paths and locations
     * where static resources like images, CSS, and JavaScript files are stored.
     * 
     * @param registry the resource handler registry to configure
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Configure static resource handlers
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(3600); // Cache for one hour
        
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/assets/")
                .setCachePeriod(86400); // Cache for one day
                
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/")
                .setCachePeriod(86400); // Cache for one day
                
        // Documentation resources
        registry.addResourceHandler("/docs/**")
                .addResourceLocations("classpath:/docs/")
                .setCachePeriod(0); // No caching for documentation
                
        // TODO: Add favicon handler
        // TODO: Consider adding versioned resource handling for better cache control
    }

    /**
     * Configures HTTP message converters used for serializing and deserializing
     * objects to and from HTTP message bodies.
     * 
     * @param converters list of converters to be customized
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Add custom JSON converter with specific media types
        MappingJackson2HttpMessageConverter jsonConverter = new MappingJackson2HttpMessageConverter();
        List<MediaType> mediaTypes = new ArrayList<>();
        mediaTypes.add(MediaType.APPLICATION_JSON);
        mediaTypes.add(new MediaType("application", "*+json"));
        mediaTypes.add(new MediaType("application", "json;charset=UTF-8"));
        jsonConverter.setSupportedMediaTypes(mediaTypes);
        
        // Add the converter first to give it higher priority
        converters.add(0, jsonConverter);
        
        // FIXME: Add proper error handling for JSON parsing errors
        // TODO: Consider adding XML message converter if needed
    }
    
    // Additional configuration beans could be added here
    
    /**
     * Creates a bean for content negotiation configuration.
     * 
     * @return WebMvcConfigurer for content negotiation
     */
    @Bean
    public WebMvcConfigurer contentNegotiationConfigurer() {
        return new WebMvcConfigurer() {
            // Default implementation - can be extended as needed
        };
    }
}