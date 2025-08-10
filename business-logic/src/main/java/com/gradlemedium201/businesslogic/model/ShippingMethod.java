package com.gradlemedium201.businesslogic.model;

/**
 * Enumeration representing different shipping methods available for order fulfillment.
 * Each method has different rates, delivery timeframes, and service levels.
 */
public enum ShippingMethod {
    
    STANDARD("Standard Shipping", 1.0),
    EXPRESS("Express Shipping", 1.75),
    OVERNIGHT("Overnight Shipping", 2.5),
    TWO_DAY("Two-Day Shipping", 1.5),
    INTERNATIONAL("International Shipping", 3.0),
    ECONOMY("Economy Shipping", 0.8),
    LOCAL_PICKUP("Local Pickup", 0.0),
    FREIGHT("Freight Shipping", 2.0);

    private final String displayName;
    private final double rateFactor;

    /**
     * Constructor for ShippingMethod enum.
     * 
     * @param displayName User-friendly display name for the shipping method
     * @param rateFactor Multiplier applied to base shipping rates
     */
    ShippingMethod(String displayName, double rateFactor) {
        this.displayName = displayName;
        this.rateFactor = rateFactor;
    }

    /**
     * Get the display name of the shipping method.
     * 
     * @return User-friendly name for display purposes
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Get the rate factor for this shipping method.
     * Rate factor is used to multiply base shipping costs to determine 
     * the final shipping cost for this method.
     * 
     * @return The rate factor multiplier
     */
    public double getRateFactor() {
        return rateFactor;
    }
}