package com.gradlemedium201.businesslogic.calculator;

import com.gradlemedium201.datamodel.entity.Cart;
import com.gradlemedium201.datamodel.entity.CartItem;
import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.businesslogic.service.TaxService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.ArrayList;
import java.util.logging.Logger;

/**
 * Calculator class for price calculations including tax calculations, discounts, 
 * shipping costs, and total order amounts.
 * 
 * This class handles all monetary calculations related to orders and cart totals.
 */
@Component
public class PriceCalculator {

    private static final Logger logger = Logger.getLogger(PriceCalculator.class.getName());
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    
    private final TaxService taxService;
    private final DiscountCalculator discountCalculator;
    private final ShippingCalculator shippingCalculator;

    /**
     * Constructor with required dependencies
     * 
     * @param taxService Service for tax calculations
     * @param discountCalculator Calculator for discount calculations
     * @param shippingCalculator Calculator for shipping cost calculations
     */
    @Autowired
    public PriceCalculator(TaxService taxService, 
                          DiscountCalculator discountCalculator, 
                          ShippingCalculator shippingCalculator) {
        this.taxService = taxService;
        this.discountCalculator = discountCalculator;
        this.shippingCalculator = shippingCalculator;
    }
    
    /**
     * Calculate total cart amount including taxes and discounts
     * 
     * @param cart Shopping cart containing items
     * @return Total cart amount with taxes and discounts applied
     */
    public BigDecimal calculateCartTotal(Cart cart) {
        if (cart == null || cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        // Calculate subtotal
        BigDecimal subtotal = calculateSubtotal(cart.getCartItems());
        
        // Apply customer-specific discounts
        BigDecimal discountedAmount = discountCalculator.calculateDiscount(
            subtotal, cart.getCustomer(), cart);
        BigDecimal afterDiscount = subtotal.subtract(discountedAmount);
        
        // Calculate tax based on customer location and items
        BigDecimal taxAmount = BigDecimal.ZERO;
        for (CartItem item : cart.getCartItems()) {
            taxAmount = taxAmount.add(
                taxService.calculateTax(item.getProduct(), cart.getCustomer(), item.getSubtotal())
            );
        }
        
        // Return total including tax
        return afterDiscount.add(taxAmount).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate total order amount including all costs
     * 
     * @param order Order to calculate total for
     * @return Total order amount including taxes, discounts, and shipping
     */
    public BigDecimal calculateOrderTotal(Order order) {
        if (order == null || order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        // If total is already calculated, return it
        if (order.getTotalAmount() != null) {
            return order.getTotalAmount();
        }
        
        // Convert order items to format suitable for subtotal calculation
        // TODO: Refactor to use a common item interface for both cart and order items
        List<CartItem> cartItems = convertOrderItemsToCartItems(order.getOrderItems());
        
        // Calculate subtotal
        BigDecimal subtotal = calculateSubtotal(cartItems);
        
        // Calculate tax amount
        BigDecimal taxAmount;
        if (order.getTax() != null) {
            taxAmount = order.getTax();
        } else {
            taxService.calculateTax(order);  // This updates the order's tax field
            taxAmount = order.getTax() != null ? order.getTax() : BigDecimal.ZERO;
        }
            
        // Calculate shipping cost
        BigDecimal shippingCost = order.getShippingCost() != null ? 
            order.getShippingCost() : 
            shippingCalculator.calculateShippingCost(order, order.getShippingMethod());
            
        // Calculate total with shipping
        return calculateTotalWithShipping(subtotal.add(taxAmount), shippingCost);
    }
    
    /**
     * Calculate subtotal before taxes and discounts
     * 
     * @param items List of cart items
     * @return Subtotal amount
     */
    public BigDecimal calculateSubtotal(List<CartItem> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : items) {
            // Calculate line item total: price * quantity
            BigDecimal itemTotal = item.getProduct().getPrice()
                .multiply(new BigDecimal(item.getQuantity()));
            subtotal = subtotal.add(itemTotal);
        }
        
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate total including shipping cost
     * 
     * @param subtotal Subtotal amount (after tax)
     * @param shippingCost Shipping cost
     * @return Total with shipping
     */
    public BigDecimal calculateTotalWithShipping(BigDecimal subtotal, BigDecimal shippingCost) {
        if (subtotal == null) {
            subtotal = BigDecimal.ZERO;
        }
        
        if (shippingCost == null) {
            shippingCost = BigDecimal.ZERO;
        }
        
        return subtotal.add(shippingCost).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Apply promotional discount to amount
     * 
     * @param amount Amount to apply discount to
     * @param promotionCode Promotion code to apply
     * @return Amount after discount is applied
     */
    public BigDecimal applyPromotionalDiscount(BigDecimal amount, String promotionCode) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || 
            promotionCode == null || promotionCode.trim().isEmpty()) {
            return amount != null ? amount : BigDecimal.ZERO;
        }
        
        try {
            BigDecimal discountedAmount = discountCalculator.applyPromotionCode(amount, promotionCode);
            return amount.subtract(discountedAmount).setScale(2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            // Log error but continue with original amount if promotion application fails
            logger.warning("Failed to apply promotion code " + promotionCode + ": " + e.getMessage());
            return amount;
        }
    }
    
    /**
     * Helper method to convert Order items to Cart items for calculation
     * 
     * @param orderItems List of order items
     * @return List of cart items
     */
    private List<CartItem> convertOrderItemsToCartItems(List<com.gradlemedium201.datamodel.entity.OrderItem> orderItems) {
        // FIXME: Implement proper conversion from OrderItem to CartItem
        // This is a temporary solution until we refactor item interfaces
        List<CartItem> cartItems = new ArrayList<>();
        
        // For now just return an empty list, actual implementation would convert
        // OrderItems to CartItems for calculation
        logger.warning("OrderItem to CartItem conversion not yet implemented");
        return cartItems;
    }
}