package com.gradlemedium201.datamodel.enums;

/**
 * Enum representing different payment methods supported by the application.
 * Used by payment processing components to determine appropriate payment gateways
 * and processing workflows.
 */
public enum PaymentMethod {
    CREDIT_CARD("Credit Card"),
    DEBIT_CARD("Debit Card"),
    PAYPAL("PayPal"),
    GOOGLE_PAY("Google Pay"),
    APPLE_PAY("Apple Pay"),
    BANK_TRANSFER("Bank Transfer"),
    CASH_ON_DELIVERY("Cash on Delivery");
    
    private final String displayName;
    
    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }
    
    /**
     * Gets the display name for the payment method
     * 
     * @return The display name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Finds payment method by display name (case-insensitive)
     * 
     * @param displayName The display name to search for
     * @return The matching PaymentMethod or null if not found
     */
    public static PaymentMethod findByDisplayName(String displayName) {
        if (displayName == null) {
            return null;
        }
        
        for (PaymentMethod method : values()) {
            if (method.getDisplayName().equalsIgnoreCase(displayName)) {
                return method;
            }
        }
        return null;
    }
    
    /**
     * Checks if the payment method is digital/electronic
     * 
     * @return true if payment method is digital, false otherwise
     */
    public boolean isDigitalPayment() {
        return this == PAYPAL || this == GOOGLE_PAY || this == APPLE_PAY;
    }
    
    /**
     * Checks if the payment method is card-based
     * 
     * @return true if payment method is card-based, false otherwise
     */
    public boolean isCardPayment() {
        return this == CREDIT_CARD || this == DEBIT_CARD;
    }
}