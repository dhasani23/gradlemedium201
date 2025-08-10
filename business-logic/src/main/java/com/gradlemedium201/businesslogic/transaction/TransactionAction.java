package com.gradlemedium201.businesslogic.transaction;

/**
 * Functional interface for executing actions within a transaction context.
 * Used by TransactionManager to handle transaction boundaries.
 *
 * @param <T> The return type of the action
 */
@FunctionalInterface
public interface TransactionAction<T> {
    
    /**
     * Executes the transaction action.
     *
     * @return the result of the action
     * @throws Exception if an error occurs during execution
     */
    T execute() throws Exception;
}