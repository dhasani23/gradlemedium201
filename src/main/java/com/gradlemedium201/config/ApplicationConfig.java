package com.gradlemedium201.config;

import com.gradlemedium201.configuration.properties.ApplicationProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * Global application configuration class for managing beans and application-wide settings.
 * This class centralizes the configuration of common beans used throughout the application.
 */
@Configuration
public class ApplicationConfig {

    /**
     * Injected application properties containing global configuration values
     */
    private final ApplicationProperties applicationProperties;

    /**
     * Constructor for dependency injection
     *
     * @param applicationProperties The application properties
     */
    @Autowired
    public ApplicationConfig(ApplicationProperties applicationProperties) {
        this.applicationProperties = applicationProperties;
    }

    /**
     * Creates and configures Jackson ObjectMapper bean for JSON serialization/deserialization.
     * 
     * @return configured ObjectMapper instance
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // Configure ObjectMapper for handling Java 8 date/time types
        mapper.registerModule(new JavaTimeModule());
        
        // Disable serializing dates as timestamps (use ISO-8601 format instead)
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // Configure to fail on unknown properties if in debug mode
        if (applicationProperties != null && applicationProperties.isDebug()) {
            // FIXME: This might be too strict for production - consider making this configurable
            // mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
        }
        
        return mapper;
    }

    /**
     * Creates thread pool task executor for asynchronous operations.
     * 
     * @return configured TaskExecutor
     */
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // Configure thread pool size based on available processors
        int processors = Runtime.getRuntime().availableProcessors();
        executor.setCorePoolSize(processors);
        executor.setMaxPoolSize(processors * 2);
        executor.setQueueCapacity(50);
        
        executor.setThreadNamePrefix("app-async-");
        
        // Configure rejection policy to caller runs - ensures tasks are executed
        // even if the queue is full by running them in the calling thread
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // TODO: Add metrics to monitor thread pool usage
        
        executor.initialize();
        return executor;
    }

    /**
     * Creates message source for internationalization support.
     * 
     * @return configured MessageSource
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        
        // Set base names for message properties files
        messageSource.setBasenames(
            "classpath:i18n/messages",
            "classpath:i18n/validation"
        );
        
        // Set default encoding to UTF-8
        messageSource.setDefaultEncoding("UTF-8");
        
        // Cache messages for 60 seconds to balance between performance and refresh ability
        // TODO: Make cache duration configurable via properties
        messageSource.setCacheSeconds(60);
        
        // Use code as message if no message is found (useful for development)
        messageSource.setUseCodeAsDefaultMessage(true);
        
        return messageSource;
    }
}