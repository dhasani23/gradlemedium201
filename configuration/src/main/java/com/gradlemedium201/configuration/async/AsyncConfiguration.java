package com.gradlemedium201.configuration.async;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.aop.interceptor.SimpleAsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.core.task.TaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration class for asynchronous processing.
 * Manages thread pools and async execution settings for the application.
 *
 * @author gradlemedium201
 */
@Configuration
@EnableAsync
public class AsyncConfiguration implements AsyncConfigurer {

    private static final Logger logger = LoggerFactory.getLogger(AsyncConfiguration.class);

    /**
     * Core number of threads in the thread pool.
     * This represents the minimum number of threads kept alive even when idle.
     */
    @Value("${async.core-pool-size:5}")
    private int corePoolSize;

    /**
     * Maximum number of threads allowed in the pool.
     * New threads are created up to this limit when the queue fills up.
     */
    @Value("${async.max-pool-size:50}")
    private int maxPoolSize;

    /**
     * Capacity of the queue before new threads are created beyond the core pool size.
     */
    @Value("${async.queue-capacity:100}")
    private int queueCapacity;

    /**
     * Creates and configures an asynchronous task executor.
     *
     * @return Configured TaskExecutor for handling asynchronous tasks
     */
    @Bean(name = "taskExecutor")
    public TaskExecutor taskExecutor() {
        logger.debug("Creating Async Task Executor with corePoolSize={}, maxPoolSize={}, queueCapacity={}",
                corePoolSize, maxPoolSize, queueCapacity);

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("GradleMedium201-Async-");
        
        // Reject policy: caller runs - good for graceful degradation
        executor.setRejectedExecutionHandler((r, e) -> {
            logger.warn("Task rejected from async executor, running in the caller's thread");
            if (!e.isShutdown()) {
                r.run();
            }
        });
        
        // Initialize the executor
        executor.initialize();
        
        return executor;
    }

    /**
     * Override the default async executor with our custom configured one.
     *
     * @return The custom executor for async methods
     */
    @Override
    public Executor getAsyncExecutor() {
        return taskExecutor();
    }

    /**
     * Creates an exception handler for async tasks that logs uncaught exceptions.
     *
     * @return AsyncUncaughtExceptionHandler for handling exceptions in async methods
     */
    @Bean
    public AsyncUncaughtExceptionHandler asyncUncaughtExceptionHandler() {
        return new SimpleAsyncUncaughtExceptionHandler();
    }

    /**
     * Override the default exception handler.
     *
     * @return The uncaught exception handler for async methods
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return asyncUncaughtExceptionHandler();
    }

    /**
     * Configures additional async support features.
     * This can be used to set up additional async configurations or integrations.
     * 
     * TODO: Enhance this method to configure task scheduling and timeouts
     */
    public void configureAsyncSupport() {
        logger.info("Configuring additional async support features");
        
        // FIXME: Implement thread monitoring and management for async tasks
    }
}