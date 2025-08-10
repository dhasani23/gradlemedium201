package com.gradlemedium201.businesslogic.enums;

/**
 * Enum representing the various states an order can be in throughout its lifecycle.
 * Used for tracking order progress from creation to completion.
 */
public enum OrderStatus {
    /**
     * Order has been created but not yet processed
     */
    PENDING,
    
    /**
     * Order has been confirmed and payment has been verified
     */
    CONFIRMED,
    
    /**
     * Order is being processed and prepared for shipping
     */
    PROCESSING,
    
    /**
     * Order has been shipped to the customer
     */
    SHIPPED,
    
    /**
     * Order has been delivered to the customer
     */
    DELIVERED,
    
    /**
     * Order has been cancelled
     */
    CANCELLED,
    
    /**
     * Order has been returned by the customer
     */
    RETURNED
}