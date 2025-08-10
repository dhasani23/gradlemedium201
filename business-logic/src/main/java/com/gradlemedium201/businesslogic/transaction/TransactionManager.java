package com.gradlemedium201.businesslogic.transaction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/**
 * Transaction manager for handling complex business transactions with rollback capabilities 
 * and transaction coordination.
 * 
 * This class provides abstraction over Spring's transaction management capabilities and adds
 * additional features like retry mechanisms and proper exception handling.
 */
@Component
public class TransactionManager {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionManager.class);
    
    private final PlatformTransactionManager platformTransactionManager;
    
    /**
     * Constructor with dependency injection for the platform transaction manager.
     *
     * @param platformTransactionManager The Spring platform transaction manager
     */
    @Autowired
    public TransactionManager(PlatformTransactionManager platformTransactionManager) {
        this.platformTransactionManager = platformTransactionManager;
    }
    
    /**
     * Executes the given action within a transaction context.
     * If the action completes successfully, the transaction is committed.
     * If an exception occurs, the transaction is rolled back.
     *
     * @param <T> The return type of the action
     * @param action The action to execute within the transaction context
     * @return The result of the action execution
     * @throws Exception if an error occurs during execution
     */
    public <T> T executeInTransaction(TransactionAction<T> action) throws Exception {
        TransactionStatus status = beginTransaction();
        try {
            T result = action.execute();
            commitTransaction(status);
            return result;
        } catch (Exception e) {
            logger.error("Transaction execution failed. Rolling back.", e);
            rollbackTransaction(status);
            throw e;
        }
    }
    
    /**
     * Begins a new transaction and returns its status.
     *
     * @return The status of the newly created transaction
     */
    public TransactionStatus beginTransaction() {
        DefaultTransactionDefinition definition = new DefaultTransactionDefinition();
        definition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        
        TransactionStatus status = platformTransactionManager.getTransaction(definition);
        logger.debug("Transaction started: {}", status);
        return status;
    }
    
    /**
     * Commits the given transaction.
     *
     * @param status The transaction status to commit
     */
    public void commitTransaction(TransactionStatus status) {
        if (status != null && !status.isCompleted()) {
            platformTransactionManager.commit(status);
            logger.debug("Transaction committed: {}", status);
        } else {
            logger.warn("Attempted to commit an already completed transaction");
        }
    }
    
    /**
     * Rolls back the given transaction.
     *
     * @param status The transaction status to rollback
     */
    public void rollbackTransaction(TransactionStatus status) {
        if (status != null && !status.isCompleted()) {
            platformTransactionManager.rollback(status);
            logger.debug("Transaction rolled back: {}", status);
        } else {
            logger.warn("Attempted to roll back an already completed transaction");
        }
    }
    
    /**
     * Executes the given action within a transaction context with retry capabilities.
     * If the action fails, it will be retried up to maxRetries times.
     *
     * @param <T> The return type of the action
     * @param action The action to execute within the transaction context
     * @param maxRetries The maximum number of retry attempts
     * @return The result of the action execution
     * @throws Exception if the action fails after all retry attempts
     */
    public <T> T executeWithRetry(TransactionAction<T> action, int maxRetries) throws Exception {
        Exception lastException = null;
        
        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                // If this isn't the first attempt, log retry information
                if (attempt > 0) {
                    logger.info("Retry attempt {} of {}", attempt, maxRetries);
                    
                    // Add a small delay before retry to avoid rapid consecutive failures
                    // Exponential backoff: increase wait time with each retry
                    long waitTimeMs = (long) Math.pow(2, attempt) * 100;
                    Thread.sleep(waitTimeMs);
                }
                
                // Execute the action within a transaction
                return executeInTransaction(action);
            } catch (Exception e) {
                lastException = e;
                
                // Check if this is a retryable exception
                if (isRetryableException(e)) {
                    logger.warn("Retryable exception occurred during transaction execution (attempt {}): {}", 
                            attempt + 1, e.getMessage());
                } else {
                    logger.error("Non-retryable exception occurred. Aborting retry attempts.", e);
                    throw e;
                }
            }
        }
        
        // If we've exhausted all retry attempts and still failed, throw the last exception
        logger.error("Transaction failed after {} retry attempts", maxRetries);
        throw lastException;
    }
    
    /**
     * Determines if an exception is retryable.
     * This method can be customized to identify specific exceptions that should trigger retries.
     *
     * @param e The exception to check
     * @return true if the exception is retryable, false otherwise
     */
    private boolean isRetryableException(Exception e) {
        // TODO: Implement more sophisticated detection of retryable exceptions
        // Examples might include certain types of deadlocks, timeouts, or temporary network issues
        
        // FIXME: Current implementation is very basic and should be enhanced with specific exception types
        
        // For now, consider most runtime exceptions as potentially retryable
        // but not checked exceptions which often indicate programming errors
        return e instanceof RuntimeException &&
               !(e instanceof IllegalArgumentException) &&
               !(e instanceof IllegalStateException);
    }
}