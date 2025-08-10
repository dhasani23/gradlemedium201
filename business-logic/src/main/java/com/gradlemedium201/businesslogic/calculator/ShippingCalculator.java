package com.gradlemedium201.businesslogic.calculator;

import com.gradlemedium201.businesslogic.model.ShippingMethod;
import com.gradlemedium201.businesslogic.repository.ShippingRateRepository;
import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculator class for shipping cost calculations based on weight, distance, shipping method, and delivery options.
 * Implements various algorithms to calculate shipping costs using data from the ShippingRateRepository.
 */
@Component
public class ShippingCalculator {

    private static final Logger logger = LoggerFactory.getLogger(ShippingCalculator.class);
    
    // Constants for shipping calculations
    private static final BigDecimal DEFAULT_BASE_RATE = new BigDecimal("10.00");
    private static final BigDecimal MIN_SHIPPING_COST = new BigDecimal("5.99");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("100.00");
    private static final BigDecimal INTERNATIONAL_SURCHARGE = new BigDecimal("15.00");
    private static final int DEFAULT_SCALE = 2;

    private final ShippingRateRepository shippingRateRepository;

    /**
     * Constructor with dependency injection for ShippingRateRepository.
     *
     * @param shippingRateRepository Repository for shipping rate data
     */
    @Autowired
    public ShippingCalculator(ShippingRateRepository shippingRateRepository) {
        this.shippingRateRepository = shippingRateRepository;
    }

    /**
     * Calculate shipping cost for an order based on the selected shipping method.
     * This is the main entry point for shipping calculations.
     *
     * @param order The order for which shipping is being calculated
     * @param shippingMethod The selected shipping method
     * @return The calculated shipping cost
     */
    public BigDecimal calculateShippingCost(Order order, ShippingMethod shippingMethod) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (shippingMethod == null) {
            throw new IllegalArgumentException("Shipping method cannot be null");
        }
        
        logger.debug("Calculating shipping cost for order ID {} with method {}", 
                order.getId(), shippingMethod);
        
        // Extract delivery details from the order
        double totalWeight = calculateTotalWeight(order);
        String originZip = getOriginZipCode(order);
        String destinationZip = order.getShippingAddress().getZipCode();
        
        // Calculate base shipping cost by weight and distance or by zone
        BigDecimal baseShippingCost;
        if (isInternationalShipping(originZip, destinationZip)) {
            // For international shipping, use zone-based calculation
            baseShippingCost = calculateByZone(originZip, destinationZip);
            // Add international surcharge
            baseShippingCost = baseShippingCost.add(INTERNATIONAL_SURCHARGE);
        } else {
            // For domestic shipping, estimate distance and use weight-based calculation
            double estimatedDistance = estimateDistance(originZip, destinationZip);
            baseShippingCost = calculateByWeight(totalWeight, estimatedDistance);
        }
        
        // Apply shipping method rate factor
        BigDecimal adjustedCost = baseShippingCost
                .multiply(BigDecimal.valueOf(shippingMethod.getRateFactor()))
                .setScale(DEFAULT_SCALE, RoundingMode.HALF_UP);
        
        // Apply express shipping surcharge if applicable
        if (shippingMethod == ShippingMethod.EXPRESS || 
            shippingMethod == ShippingMethod.OVERNIGHT) {
            adjustedCost = calculateExpressShipping(adjustedCost);
        }
        
        // Ensure minimum shipping cost
        if (adjustedCost.compareTo(MIN_SHIPPING_COST) < 0 && 
            shippingMethod != ShippingMethod.LOCAL_PICKUP) {
            adjustedCost = MIN_SHIPPING_COST;
        }
        
        // Check for free shipping eligibility
        if (isFreeShippingEligible(order.getTotalAmount(), order.getCustomer()) && 
            shippingMethod != ShippingMethod.EXPRESS && 
            shippingMethod != ShippingMethod.OVERNIGHT && 
            shippingMethod != ShippingMethod.INTERNATIONAL) {
            logger.info("Order qualifies for free shipping");
            return BigDecimal.ZERO;
        }
        
        logger.debug("Final shipping cost: {}", adjustedCost);
        return adjustedCost;
    }
    
    /**
     * Calculate shipping cost for an order based on the shipping method name.
     *
     * @param order The order for which shipping is being calculated
     * @param shippingMethodName The name of the shipping method
     * @return The calculated shipping cost
     */
    public BigDecimal calculateShippingCost(Order order, String shippingMethodName) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (shippingMethodName == null) {
            throw new IllegalArgumentException("Shipping method cannot be null");
        }
        
        // Convert string shipping method to enum
        try {
            ShippingMethod shippingMethod = ShippingMethod.valueOf(shippingMethodName);
            return calculateShippingCost(order, shippingMethod);
        } catch (IllegalArgumentException e) {
            logger.warn("Unknown shipping method: {}, using STANDARD instead", shippingMethodName);
            return calculateShippingCost(order, ShippingMethod.STANDARD);
        }
    }

    /**
     * Calculate shipping cost based on package weight and shipping distance.
     * Uses a formula that factors in both weight and distance for domestic shipping.
     *
     * @param weight Weight of the package in kilograms
     * @param distance Shipping distance in kilometers
     * @return The calculated base shipping cost
     */
    public BigDecimal calculateByWeight(double weight, double distance) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be positive");
        }
        if (distance <= 0) {
            throw new IllegalArgumentException("Distance must be positive");
        }
        
        try {
            // First try to get rate from repository
            BigDecimal rate = shippingRateRepository.findRateByWeightAndDistance(weight, distance);
            if (rate != null) {
                return rate;
            }
        } catch (Exception e) {
            logger.warn("Failed to retrieve rate from repository, using fallback calculation", e);
        }
        
        // Fallback calculation if repository access fails
        // Formula: base rate + (weight factor * weight) + (distance factor * distance / 100)
        BigDecimal weightFactor = new BigDecimal(Math.min(weight, 20) * 1.2);
        BigDecimal distanceFactor = new BigDecimal(distance).multiply(new BigDecimal("0.008"));
        
        return DEFAULT_BASE_RATE
                .add(weightFactor)
                .add(distanceFactor)
                .setScale(DEFAULT_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Calculate shipping cost based on shipping zones determined by zip codes.
     * This method is primarily used for international shipping or when exact
     * distance calculation isn't feasible.
     *
     * @param originZip Origin zip code
     * @param destinationZip Destination zip code
     * @return The calculated shipping cost
     */
    public BigDecimal calculateByZone(String originZip, String destinationZip) {
        if (originZip == null || originZip.trim().isEmpty()) {
            throw new IllegalArgumentException("Origin zip code cannot be null or empty");
        }
        if (destinationZip == null || destinationZip.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination zip code cannot be null or empty");
        }
        
        try {
            // Try to get zone-based rate from repository
            BigDecimal zoneRate = shippingRateRepository.findRateByZipCodes(originZip, destinationZip);
            if (zoneRate != null) {
                return zoneRate;
            }
        } catch (Exception e) {
            logger.warn("Failed to retrieve zone rate from repository, using fallback calculation", e);
        }
        
        // Fallback calculation using first digits of zip codes to estimate zone difference
        // This is a simplification; real implementations would use actual zone tables
        int originPrefix = Integer.parseInt(originZip.substring(0, Math.min(3, originZip.length())));
        int destPrefix = Integer.parseInt(destinationZip.substring(0, Math.min(3, destinationZip.length())));
        int zoneDifference = Math.abs(originPrefix - destPrefix);
        
        // Base zone rate calculation
        BigDecimal zoneRate = new BigDecimal("15.00")
                .add(new BigDecimal(zoneDifference).multiply(new BigDecimal("0.75")))
                .setScale(DEFAULT_SCALE, RoundingMode.HALF_UP);
        
        return zoneRate;
    }

    /**
     * Calculate express shipping surcharge based on the base shipping cost.
     * Applies additional fees for expedited delivery services.
     *
     * @param baseShippingCost The base cost of shipping
     * @return The calculated express shipping cost with surcharge
     */
    public BigDecimal calculateExpressShipping(BigDecimal baseShippingCost) {
        if (baseShippingCost == null) {
            throw new IllegalArgumentException("Base shipping cost cannot be null");
        }
        
        try {
            // Try to get express surcharge from repository
            BigDecimal surcharge = shippingRateRepository.findExpressShippingSurcharge(baseShippingCost);
            if (surcharge != null) {
                return baseShippingCost.add(surcharge);
            }
        } catch (Exception e) {
            logger.warn("Failed to retrieve express surcharge from repository, using fallback calculation", e);
        }
        
        // Fallback surcharge calculation: 
        // 1. Fixed fee component
        // 2. Percentage component based on base cost
        BigDecimal fixedSurcharge = new BigDecimal("12.50");
        BigDecimal percentageSurcharge = baseShippingCost.multiply(new BigDecimal("0.30"));
        
        return baseShippingCost
                .add(fixedSurcharge)
                .add(percentageSurcharge)
                .setScale(DEFAULT_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Check if the order is eligible for free shipping based on order amount and customer status.
     * Considers order total and customer loyalty tier for determining eligibility.
     *
     * @param orderAmount Total amount of the order
     * @param customer Customer who placed the order
     * @return True if the order qualifies for free shipping, false otherwise
     */
    public boolean isFreeShippingEligible(BigDecimal orderAmount, Customer customer) {
        if (orderAmount == null) {
            return false;
        }
        
        BigDecimal threshold;
        
        // If customer is null (guest checkout), use default threshold
        if (customer == null) {
            threshold = FREE_SHIPPING_THRESHOLD;
        } else {
            // Get customer-specific threshold based on their loyalty tier
            try {
                String customerTier = customer.getLoyaltyTier();
                threshold = shippingRateRepository.findFreeShippingThreshold(customerTier);
                if (threshold == null) {
                    // Use default if no customer-specific threshold found
                    threshold = FREE_SHIPPING_THRESHOLD;
                }
            } catch (Exception e) {
                logger.warn("Failed to retrieve customer threshold, using default", e);
                threshold = FREE_SHIPPING_THRESHOLD;
            }
            
            // VIP customers always get free shipping
            if ("VIP".equals(customer.getLoyaltyTier())) {
                return true;
            }
        }
        
        // Check if the order amount meets the threshold
        return orderAmount.compareTo(threshold) >= 0;
    }

    // ---------- Helper methods ----------
    
    /**
     * Calculate the total weight of all items in an order.
     * 
     * @param order The order containing items
     * @return Total weight in kilograms
     */
    private double calculateTotalWeight(Order order) {
        // TODO: Implement actual weight calculation using product weights from items
        // For now, estimate based on item count
        return order.getOrderItems().size() * 0.5; // Assume 0.5kg per item as default
    }
    
    /**
     * Get origin zip code for shipping, typically from warehouse or store location.
     * 
     * @param order The order being processed
     * @return Origin zip code
     */
    private String getOriginZipCode(Order order) {
        // TODO: Implement logic to determine shipping origin based on inventory location
        // For now, return default warehouse zip code
        return "10001"; // Default warehouse location
    }
    
    /**
     * Estimate shipping distance based on origin and destination zip codes.
     * 
     * @param originZip Origin zip code
     * @param destinationZip Destination zip code
     * @return Estimated distance in kilometers
     */
    private double estimateDistance(String originZip, String destinationZip) {
        // FIXME: This is a very crude distance estimation
        // Should integrate with a distance calculation service
        try {
            int origin = Integer.parseInt(originZip.substring(0, Math.min(3, originZip.length())));
            int destination = Integer.parseInt(destinationZip.substring(0, Math.min(3, destinationZip.length())));
            return Math.abs(origin - destination) * 12.5; // Rough estimate
        } catch (NumberFormatException e) {
            logger.error("Failed to parse zip codes for distance calculation", e);
            return 500.0; // Default distance assumption
        }
    }
    
    /**
     * Determine if shipping is international based on zip codes.
     * 
     * @param originZip Origin zip code
     * @param destinationZip Destination zip code
     * @return True if shipping is international
     */
    private boolean isInternationalShipping(String originZip, String destinationZip) {
        // FIXME: Implement proper country code detection from zip formats
        // This is a placeholder implementation
        if (originZip.length() != destinationZip.length()) {
            return true; // Different zip formats suggest international shipping
        }
        // Check for common US/Canada zip code patterns
        boolean originIsNorthAmerican = originZip.matches("\\d{5}(-\\d{4})?|[A-Z]\\d[A-Z]\\s?\\d[A-Z]\\d");
        boolean destIsNorthAmerican = destinationZip.matches("\\d{5}(-\\d{4})?|[A-Z]\\d[A-Z]\\s?\\d[A-Z]\\d");
        
        return originIsNorthAmerican != destIsNorthAmerican;
    }
}