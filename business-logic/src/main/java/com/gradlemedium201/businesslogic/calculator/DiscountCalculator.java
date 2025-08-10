package com.gradlemedium201.businesslogic.calculator;

import com.gradlemedium201.datamodel.entity.Cart;
import com.gradlemedium201.datamodel.entity.CartItem;
import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Product;
import com.gradlemedium201.businesslogic.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Month;

/**
 * Calculator class for discount calculations including promotional discounts,
 * customer loyalty discounts, and bulk discounts.
 * 
 * This class calculates various types of discounts that can be applied to products and orders
 * in the e-commerce system. It supports promotional code discounts, loyalty tier-based
 * discounts, seasonal discounts, and volume-based (bulk) discounts.
 */
@Component
public class DiscountCalculator {

    /**
     * Service for promotion management
     */
    private final PromotionService promotionService;

    // Constants for discount calculations
    private static final BigDecimal LOYALTY_BRONZE_DISCOUNT = new BigDecimal("0.02"); // 2% discount
    private static final BigDecimal LOYALTY_SILVER_DISCOUNT = new BigDecimal("0.05"); // 5% discount
    private static final BigDecimal LOYALTY_GOLD_DISCOUNT = new BigDecimal("0.10"); // 10% discount
    private static final BigDecimal LOYALTY_PLATINUM_DISCOUNT = new BigDecimal("0.15"); // 15% discount
    
    private static final int BULK_THRESHOLD_SMALL = 5;  // Small bulk threshold
    private static final int BULK_THRESHOLD_MEDIUM = 10;  // Medium bulk threshold
    private static final int BULK_THRESHOLD_LARGE = 20;  // Large bulk threshold
    
    private static final BigDecimal BULK_DISCOUNT_SMALL = new BigDecimal("0.03"); // 3% discount
    private static final BigDecimal BULK_DISCOUNT_MEDIUM = new BigDecimal("0.05"); // 5% discount
    private static final BigDecimal BULK_DISCOUNT_LARGE = new BigDecimal("0.10"); // 10% discount
    
    private static final BigDecimal SEASONAL_DISCOUNT = new BigDecimal("0.08"); // 8% seasonal discount

    /**
     * Constructor for dependency injection
     * 
     * @param promotionService Service for promotion management
     */
    @Autowired
    public DiscountCalculator(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    /**
     * Calculate total discount for customer and cart.
     * This method combines all applicable discounts and applies them to the order amount.
     * 
     * @param amount The original amount before discounts
     * @param customer The customer making the purchase
     * @param cart The shopping cart containing items
     * @return The total discount amount to apply
     */
    public BigDecimal calculateDiscount(BigDecimal amount, Customer customer, Cart cart) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        // Calculate loyalty discount based on customer tier
        BigDecimal loyaltyDiscount = calculateLoyaltyDiscount(amount, customer);
        
        // Calculate bulk discount for each item in cart and sum them
        BigDecimal bulkDiscount = BigDecimal.ZERO;
        if (cart != null && cart.getCartItems() != null) {
            for (CartItem cartItem : cart.getCartItems()) {
                BigDecimal itemDiscount = calculateBulkDiscount(
                        cartItem.getQuantity(), 
                        cartItem.getProduct().getPrice());
                bulkDiscount = bulkDiscount.add(itemDiscount);
            }
        }
        
        // Apply promotional code if available in the cart
        BigDecimal promoDiscount = BigDecimal.ZERO;
        if (cart != null && cart.getPromoCode() != null && !cart.getPromoCode().isEmpty()) {
            promoDiscount = applyPromotionCode(amount, cart.getPromoCode());
        }
        
        // Apply seasonal discounts for eligible products
        BigDecimal seasonalDiscount = BigDecimal.ZERO;
        if (cart != null && cart.getCartItems() != null) {
            for (CartItem cartItem : cart.getCartItems()) {
                BigDecimal itemDiscount = calculateSeasonalDiscount(
                        cartItem.getProduct().getPrice().multiply(new BigDecimal(cartItem.getQuantity())),
                        cartItem.getProduct());
                seasonalDiscount = seasonalDiscount.add(itemDiscount);
            }
        }
        
        // Combine all discounts
        BigDecimal totalDiscount = loyaltyDiscount.add(bulkDiscount).add(promoDiscount).add(seasonalDiscount);
        
        // Ensure discount doesn't exceed original amount
        if (totalDiscount.compareTo(amount) > 0) {
            totalDiscount = amount;
        }
        
        return totalDiscount.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate loyalty discount based on customer tier.
     * Customers are categorized into loyalty tiers (bronze, silver, gold, platinum)
     * and each tier qualifies for a specific discount percentage.
     * 
     * @param amount The amount to apply the discount to
     * @param customer The customer whose loyalty tier determines the discount
     * @return The loyalty discount amount
     */
    public BigDecimal calculateLoyaltyDiscount(BigDecimal amount, Customer customer) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || customer == null) {
            return BigDecimal.ZERO;
        }
        
        // Determine loyalty tier and apply corresponding discount
        String loyaltyTier = determineCustomerLoyaltyTier(customer);
        BigDecimal discountRate;
        
        switch (loyaltyTier) {
            case "PLATINUM":
                discountRate = LOYALTY_PLATINUM_DISCOUNT;
                break;
            case "GOLD":
                discountRate = LOYALTY_GOLD_DISCOUNT;
                break;
            case "SILVER":
                discountRate = LOYALTY_SILVER_DISCOUNT;
                break;
            case "BRONZE":
                discountRate = LOYALTY_BRONZE_DISCOUNT;
                break;
            default:
                discountRate = BigDecimal.ZERO;
                break;
        }
        
        return amount.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate bulk discount based on quantity.
     * Larger quantities qualify for higher discount percentages.
     * 
     * @param quantity The quantity of items being purchased
     * @param unitPrice The unit price of the item
     * @return The bulk discount amount
     */
    public BigDecimal calculateBulkDiscount(int quantity, BigDecimal unitPrice) {
        if (quantity <= 0 || unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal totalAmount = unitPrice.multiply(new BigDecimal(quantity));
        BigDecimal discountRate;
        
        // Apply discount rate based on quantity thresholds
        if (quantity >= BULK_THRESHOLD_LARGE) {
            discountRate = BULK_DISCOUNT_LARGE;
        } else if (quantity >= BULK_THRESHOLD_MEDIUM) {
            discountRate = BULK_DISCOUNT_MEDIUM;
        } else if (quantity >= BULK_THRESHOLD_SMALL) {
            discountRate = BULK_DISCOUNT_SMALL;
        } else {
            discountRate = BigDecimal.ZERO;
        }
        
        return totalAmount.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Apply promotion code discount.
     * Uses the PromotionService to validate and calculate the discount
     * for the provided promotion code.
     * 
     * @param amount The amount to apply the discount to
     * @param promotionCode The promotion code to apply
     * @return The promotion discount amount
     */
    public BigDecimal applyPromotionCode(BigDecimal amount, String promotionCode) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || 
            promotionCode == null || promotionCode.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        try {
            // Use promotion service to calculate discount
            BigDecimal discount = promotionService.applyPromotion(promotionCode, amount);
            return discount.setScale(2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            // Log error or handle invalid promotion code
            // FIXME: Implement proper error logging for invalid promotion codes
            return BigDecimal.ZERO;
        }
    }

    /**
     * Calculate seasonal discount for product.
     * Certain products may qualify for seasonal discounts during specific
     * times of the year (e.g., winter clothing in summer).
     * 
     * @param amount The amount to apply the discount to
     * @param product The product to check for seasonal discount eligibility
     * @return The seasonal discount amount
     */
    public BigDecimal calculateSeasonalDiscount(BigDecimal amount, Product product) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || product == null) {
            return BigDecimal.ZERO;
        }
        
        // Determine if product qualifies for seasonal discount
        if (isSeasonalDiscountApplicable(product)) {
            return amount.multiply(SEASONAL_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
        }
        
        return BigDecimal.ZERO;
    }
    
    /**
     * Determine customer loyalty tier based on customer data.
     * This is a helper method to analyze customer purchase history, account age,
     * and other factors to assign a loyalty tier.
     * 
     * @param customer The customer to evaluate
     * @return The loyalty tier as a string (BRONZE, SILVER, GOLD, PLATINUM)
     */
    private String determineCustomerLoyaltyTier(Customer customer) {
        // TODO: Implement more sophisticated loyalty tier determination based on
        // customer purchase history, account age, and other metrics
        
        if (customer == null) {
            return "NONE";
        }
        
        // Simple placeholder logic - in a real system this would check purchase history,
        // account age, and other factors from the customer record
        // This is simplified for demonstration purposes
        
        // For now, base it on customer ID as a placeholder
        Long customerId = customer.getId();
        if (customerId == null) {
            return "NONE";
        }
        
        long idValue = customerId % 4;
        switch ((int) idValue) {
            case 0: return "BRONZE";
            case 1: return "SILVER";
            case 2: return "GOLD";
            case 3: return "PLATINUM";
            default: return "BRONZE";
        }
    }
    
    /**
     * Determine if seasonal discount is applicable to a product.
     * Checks product category and current season to determine eligibility.
     * 
     * @param product The product to evaluate for seasonal discount
     * @return true if seasonal discount should apply, false otherwise
     */
    private boolean isSeasonalDiscountApplicable(Product product) {
        if (product == null || product.getCategory() == null) {
            return false;
        }
        
        // Get current month to determine season
        LocalDateTime now = LocalDateTime.now();
        Month currentMonth = now.getMonth();
        
        // Get product category name
        String categoryName = product.getCategory().getName();
        if (categoryName == null) {
            return false;
        }
        
        // Check if product is seasonal and if it's off-season
        // This is simplified logic - real implementation would be more sophisticated
        
        // Winter products on sale during summer months
        if (categoryName.toLowerCase().contains("winter") &&
            (currentMonth == Month.JUNE || currentMonth == Month.JULY || 
             currentMonth == Month.AUGUST)) {
            return true;
        }
        
        // Summer products on sale during winter months
        if (categoryName.toLowerCase().contains("summer") &&
            (currentMonth == Month.DECEMBER || currentMonth == Month.JANUARY || 
             currentMonth == Month.FEBRUARY)) {
            return true;
        }
        
        // Holiday products on sale after the holiday
        if (categoryName.toLowerCase().contains("holiday") &&
            (currentMonth == Month.JANUARY || currentMonth == Month.FEBRUARY)) {
            return true;
        }
        
        return false;
    }
}