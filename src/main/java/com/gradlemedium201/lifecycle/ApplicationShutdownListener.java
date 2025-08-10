package com.gradlemedium201.lifecycle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Listener for application shutdown events to perform cleanup tasks.
 * This component listens for Spring context closed events and performs
 * necessary cleanup operations to ensure resources are properly released
 * before the application terminates.
 */
@Component
public class ApplicationShutdownListener implements ApplicationListener<ContextClosedEvent> {
    
    /**
     * Logger for shutdown events
     */
    private final Logger logger = LoggerFactory.getLogger(ApplicationShutdownListener.class);
    
    /**
     * List of cleanup tasks to execute during shutdown
     */
    private final List<Runnable> cleanupTasks = new ArrayList<>();
    
    /**
     * Initializes the shutdown listener with default cleanup tasks.
     */
    public ApplicationShutdownListener() {
        // Add some default cleanup tasks
        cleanupTasks.add(() -> logger.info("Performing database connection cleanup"));
        cleanupTasks.add(() -> {
            logger.info("Flushing cached data");
            try {
                // Simulate some work
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Cache flush interrupted", e);
            }
        });
        cleanupTasks.add(() -> logger.info("Releasing external resources"));
        
        logger.info("Application shutdown listener initialized with {} cleanup tasks", cleanupTasks.size());
    }
    
    /**
     * Handles application shutdown events by executing cleanup tasks.
     * This method is triggered when a ContextClosedEvent is published,
     * indicating that the Spring application context is being closed.
     *
     * @param event The Spring application event (must be ContextClosedEvent)
     */
    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        logger.info("Received application shutdown event: {}", event.getClass().getSimpleName());
        
        // Perform cleanup tasks with default timeout
        performCleanupTasks();
        
        // Perform graceful shutdown with 10 seconds timeout
        gracefulShutdown(10);
        
        logger.info("Application shutdown sequence completed");
    }
    
    /**
     * Performs necessary cleanup tasks on shutdown.
     * This method executes all registered cleanup tasks sequentially.
     */
    public void performCleanupTasks() {
        logger.info("Starting cleanup tasks execution - {} tasks to process", cleanupTasks.size());
        
        int completedTasks = 0;
        for (Runnable task : cleanupTasks) {
            try {
                logger.debug("Executing cleanup task {}/{}", completedTasks + 1, cleanupTasks.size());
                task.run();
                completedTasks++;
            } catch (Exception e) {
                logger.error("Error executing cleanup task: {}", e.getMessage(), e);
                // Continue with other tasks even if one fails
            }
        }
        
        logger.info("Completed {}/{} cleanup tasks", completedTasks, cleanupTasks.size());
        
        // FIXME: Add mechanism to verify all resources are properly released
        // TODO: Add metrics collection for shutdown process
    }
    
    /**
     * Performs graceful shutdown with a specified timeout.
     * This method executes cleanup tasks in parallel with a timeout to ensure
     * the application doesn't hang during shutdown.
     *
     * @param timeoutSeconds Maximum time in seconds to wait for cleanup tasks
     */
    public void gracefulShutdown(int timeoutSeconds) {
        logger.info("Starting graceful shutdown with {} seconds timeout", timeoutSeconds);
        
        ExecutorService executorService = Executors.newFixedThreadPool(Math.min(cleanupTasks.size(), 4));
        
        try {
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            
            // Submit all cleanup tasks to be executed in parallel
            for (Runnable task : cleanupTasks) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        task.run();
                    } catch (Exception e) {
                        logger.error("Error in parallel cleanup task: {}", e.getMessage(), e);
                    }
                }, executorService);
                
                futures.add(future);
            }
            
            // Wait for all tasks to complete or timeout
            CompletableFuture<Void> allTasks = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0]));
            
            try {
                allTasks.get(timeoutSeconds, TimeUnit.SECONDS);
                logger.info("All parallel cleanup tasks completed successfully");
            } catch (Exception e) {
                logger.warn("Graceful shutdown timed out after {} seconds: {}", 
                        timeoutSeconds, e.getMessage());
                // TODO: Consider logging which specific tasks didn't complete
            }
        } finally {
            // Shutdown the executor service
            shutdownExecutor(executorService, timeoutSeconds);
        }
        
        logger.info("Graceful shutdown process completed");
    }
    
    /**
     * Helper method to shutdown an executor service with timeout
     * 
     * @param executor The executor service to shutdown
     * @param timeoutSeconds Timeout in seconds
     */
    private void shutdownExecutor(ExecutorService executor, int timeoutSeconds) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(timeoutSeconds, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                if (!executor.awaitTermination(timeoutSeconds, TimeUnit.SECONDS)) {
                    logger.error("Executor service did not terminate");
                }
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            logger.error("Shutdown interrupted", e);
        }
    }
    
    /**
     * Adds a cleanup task to be executed during shutdown
     * 
     * @param task The task to add
     */
    public void addCleanupTask(Runnable task) {
        if (task != null) {
            cleanupTasks.add(task);
            logger.debug("Added cleanup task, total tasks: {}", cleanupTasks.size());
        }
    }
}