package com.gradlemedium201.webservices.config;

import com.gradlemedium201.webservices.interceptor.ApiVersionInterceptor;
import com.gradlemedium201.webservices.interceptor.LoggingInterceptor;
import com.gradlemedium201.webservices.interceptor.RateLimitingInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

/**
 * Web configuration for REST services including interceptors, message converters, and CORS configuration.
 * This class sets up the web layer of the application with appropriate configurations for REST API handling.
 */
@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

    private final LoggingInterceptor loggingInterceptor;
    private final RateLimitingInterceptor rateLimitingInterceptor;
    private final ApiVersionInterceptor apiVersionInterceptor;

    /**
     * Constructor injection of required interceptors.
     * 
     * @param loggingInterceptor Request/response logging interceptor
     * @param rateLimitingInterceptor Rate limiting interceptor
     * @param apiVersionInterceptor API versioning interceptor
     */
    @Autowired
    public WebConfig(LoggingInterceptor loggingInterceptor, 
                     RateLimitingInterceptor rateLimitingInterceptor,
                     ApiVersionInterceptor apiVersionInterceptor) {
        this.loggingInterceptor = loggingInterceptor;
        this.rateLimitingInterceptor = rateLimitingInterceptor;
        this.apiVersionInterceptor = apiVersionInterceptor;
    }

    /**
     * Register web interceptors with the interceptor registry.
     * Configures the order of interceptor execution and path patterns.
     * 
     * @param registry the interceptor registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Add logging interceptor for all requests
        registry.addInterceptor(loggingInterceptor)
                .addPathPatterns("/**");
        
        // Add rate limiting interceptor for all requests except static resources
        // FIXME: Consider exempting internal or monitoring endpoints from rate limiting
        registry.addInterceptor(rateLimitingInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/health/**", "/api/metrics/**");
        
        // Add API version interceptor for all API requests
        registry.addInterceptor(apiVersionInterceptor)
                .addPathPatterns("/api/**");
                
        // TODO: Add additional interceptors for authentication verification and metrics collection
    }

    /**
     * Configure CORS mappings to allow cross-origin requests.
     * Sets allowed origins, methods, headers, and other CORS configurations.
     * 
     * @param registry the CORS registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000", "https://gradlemedium201.com")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Origin", "Content-Type", "Accept", "Authorization")
                .exposedHeaders("X-Request-ID", "X-Rate-Limit-Remaining")
                .allowCredentials(true)
                .maxAge(3600); // 1 hour max age
        
        // TODO: Update CORS configuration for production with appropriate domain restrictions
    }

    /**
     * Configure HTTP message converters for handling request/response conversion.
     * Sets up JSON converters with appropriate media types and configurations.
     * 
     * @param converters the list of HTTP message converters
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Create Jackson converter for JSON processing
        MappingJackson2HttpMessageConverter jacksonConverter = new MappingJackson2HttpMessageConverter();
        
        // Configure supported media types
        jacksonConverter.setSupportedMediaTypes(Arrays.asList(
                MediaType.APPLICATION_JSON,
                new MediaType("application", "vnd.gradlemedium201.v1+json"),
                new MediaType("application", "vnd.gradlemedium201.v2+json")
        ));
        
        // Add the Jackson converter
        converters.add(jacksonConverter);
        
        // TODO: Add XML converter if XML support is required in the future
    }
    
    /**
     * Additional custom configuration method to set up content negotiation.
     * This helps with handling different content types and formats.
     * 
     * @return ContentNegotiationManager to handle content type negotiation
     */
    @Bean
    public org.springframework.web.accept.ContentNegotiationManager contentNegotiationManager() {
        org.springframework.web.accept.ContentNegotiationManagerFactoryBean factoryBean = 
            new org.springframework.web.accept.ContentNegotiationManagerFactoryBean();
        
        // Set default content type to JSON
        factoryBean.setDefaultContentType(MediaType.APPLICATION_JSON);
        
        // FIXME: Content negotiation strategy might need refinement for complex accept headers
        return factoryBean.getObject();
    }
}