package com.gradlemedium201.businesslogic.validator;

import com.gradlemedium201.commonutils.validation.ValidationUtils;
import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.OrderItem;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Validator class for order validation including order item validation, 
 * shipping address validation, and business constraints
 */
@Component
public class OrderValidator {

    private static final Logger logger = LoggerFactory.getLogger(OrderValidator.class);
    
    // Minimum order amount allowed
    private static final BigDecimal MINIMUM_ORDER_AMOUNT = new BigDecimal("10.00");
    
    // Maximum order amount allowed without additional approval
    private static final BigDecimal MAXIMUM_ORDER_AMOUNT = new BigDecimal("10000.00");
    
    // Maximum number of items allowed in a single order
    private static final int MAXIMUM_ORDER_ITEMS = 50;
    
    // Maximum quantity of a single product allowed in an order
    private static final int MAXIMUM_QUANTITY_PER_ITEM = 100;

    private final ValidationUtils validationUtils;

    @Autowired
    public OrderValidator(ValidationUtils validationUtils) {
        this.validationUtils = validationUtils;
    }

    /**
     * Validate complete order data
     * 
     * @param order The order to validate
     * @return true if order passes all validation checks, false otherwise
     */
    public boolean validateOrderData(Order order) {
        logger.debug("Validating order data for order: {}", order.getOrderNumber());
        
        if (order == null) {
            logger.error("Order validation failed: Order is null");
            return false;
        }
        
        // Check order items
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            logger.error("Order validation failed: No items in order {}", order.getOrderNumber());
            return false;
        }
        
        // Validate customer
        if (order.getCustomer() == null || order.getCustomer().getId() == null) {
            logger.error("Order validation failed: No customer associated with order {}", order.getOrderNumber());
            return false;
        }
        
        // Validate all aspects of the order
        return validateOrderItems(new java.util.ArrayList<>(order.getOrderItems())) &&
               validateShippingAddress(order.getShippingAddress()) &&
               validateOrderAmount(order.getTotalAmount()) &&
               validateCustomerEligibility(order.getCustomer().getId());
    }

    /**
     * Validate order items and quantities
     * 
     * @param orderItems List of order items to validate
     * @return true if items pass validation checks, false otherwise
     */
    public boolean validateOrderItems(List<OrderItem> orderItems) {
        logger.debug("Validating {} order items", orderItems != null ? orderItems.size() : "null");
        
        if (orderItems == null || orderItems.isEmpty()) {
            logger.error("Order item validation failed: No items provided");
            return false;
        }
        
        if (orderItems.size() > MAXIMUM_ORDER_ITEMS) {
            logger.error("Order item validation failed: Too many items ({} > {})", 
                    orderItems.size(), MAXIMUM_ORDER_ITEMS);
            return false;
        }
        
        // Check each individual order item
        for (OrderItem item : orderItems) {
            if (item == null) {
                logger.error("Order item validation failed: Contains null item");
                return false;
            }
            
            if (item.getProduct() == null || item.getProduct().getId() == null) {
                logger.error("Order item validation failed: Invalid product reference");
                return false;
            }
            
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                logger.error("Order item validation failed: Invalid quantity for product {}", 
                        item.getProduct().getId());
                return false;
            }
            
            if (item.getQuantity() > MAXIMUM_QUANTITY_PER_ITEM) {
                logger.error("Order item validation failed: Quantity exceeds maximum allowed ({} > {}) for product {}", 
                        item.getQuantity(), MAXIMUM_QUANTITY_PER_ITEM, item.getProduct().getId());
                return false;
            }
            
            // Check that unit price is not zero or negative
            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                logger.error("Order item validation failed: Invalid unit price for product {}", 
                        item.getProduct().getId());
                return false;
            }
            
            // Verify total price calculation
            BigDecimal calculatedTotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            if (item.getTotalPrice() == null || 
                    item.getTotalPrice().compareTo(calculatedTotal) != 0) {
                logger.error("Order item validation failed: Total price mismatch for product {}", 
                        item.getProduct().getId());
                return false;
            }
        }
        
        // Check for duplicate products in order items
        // FIXME: This implementation might be inefficient for very large orders
        boolean hasDuplicates = orderItems.stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .count() < orderItems.size();
        
        if (hasDuplicates) {
            logger.warn("Order item validation warning: Order contains duplicate products");
            // This is just a warning, not failing validation
        }
        
        return true;
    }

    /**
     * Validate address object
     * 
     * @param address The address to validate
     * @return true if address is valid, false otherwise
     */
    public boolean validateShippingAddress(com.gradlemedium201.datamodel.entity.Address address) {
        logger.debug("Validating address object");
        
        if (address == null) {
            logger.error("Address validation failed: Address is null");
            return false;
        }
        
        // Check required fields
        if (address.getStreet() == null || address.getStreet().trim().isEmpty()) {
            logger.error("Address validation failed: Street is empty");
            return false;
        }
        
        if (address.getCity() == null || address.getCity().trim().isEmpty()) {
            logger.error("Address validation failed: City is empty");
            return false;
        }
        
        if (address.getState() == null || address.getState().trim().isEmpty()) {
            logger.error("Address validation failed: State is empty");
            return false;
        }
        
        if (address.getZipCode() == null || address.getZipCode().trim().isEmpty()) {
            logger.error("Address validation failed: Zip code is empty");
            return false;
        }
        
        // Check for required address components like street number
        boolean hasStreetNumber = address.getStreet().matches(".*\\d+.*");
        if (!hasStreetNumber) {
            logger.warn("Address validation warning: Address may not include a street number");
        }
        
        return true;
    }
    
    /**
     * Validate shipping address object
     * 
     * @param address The shipping address to validate
     * @return true if address is valid, false otherwise
     */
    public boolean validateShippingAddress(com.gradlemedium201.datamodel.entity.ShippingAddress address) {
        logger.debug("Validating shipping address object");
        
        if (address == null) {
            logger.error("Shipping address validation failed: Address is null");
            return false;
        }
        
        // Check required fields
        if (address.getStreetAddress1() == null || address.getStreetAddress1().trim().isEmpty()) {
            logger.error("Shipping address validation failed: Street address is empty");
            return false;
        }
        
        if (address.getCity() == null || address.getCity().trim().isEmpty()) {
            logger.error("Shipping address validation failed: City is empty");
            return false;
        }
        
        if (address.getState() == null || address.getState().trim().isEmpty()) {
            logger.error("Shipping address validation failed: State is empty");
            return false;
        }
        
        if (address.getZipCode() == null || address.getZipCode().trim().isEmpty()) {
            logger.error("Shipping address validation failed: Zip code is empty");
            return false;
        }
        
        if (address.getCountry() == null || address.getCountry().trim().isEmpty()) {
            logger.error("Shipping address validation failed: Country is empty");
            return false;
        }
        
        // Check for required address components like street number
        boolean hasStreetNumber = address.getStreetAddress1().matches(".*\\d+.*");
        if (!hasStreetNumber) {
            logger.warn("Shipping address validation warning: Address may not include a street number");
        }
        
        return true;
    }

    /**
     * Validate order total amount
     * 
     * @param amount The order amount to validate
     * @return true if amount is valid, false otherwise
     */
    public boolean validateOrderAmount(BigDecimal amount) {
        logger.debug("Validating order amount: {}", amount);
        
        if (amount == null) {
            logger.error("Order amount validation failed: Amount is null");
            return false;
        }
        
        // Order amount must be positive
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("Order amount validation failed: Amount must be positive");
            return false;
        }
        
        // Check minimum order amount
        if (amount.compareTo(MINIMUM_ORDER_AMOUNT) < 0) {
            logger.error("Order amount validation failed: Amount below minimum ({} < {})",
                    amount, MINIMUM_ORDER_AMOUNT);
            return false;
        }
        
        // Check maximum order amount without additional approval
        if (amount.compareTo(MAXIMUM_ORDER_AMOUNT) > 0) {
            // This is just a warning - large orders may need additional approval
            logger.warn("Order amount validation warning: Amount exceeds standard limit ({}), may need approval", 
                    amount);
            // We don't fail validation here, but flag for further review
        }
        
        return true;
    }

    /**
     * Validate customer eligibility for ordering
     * 
     * @param customerId The ID of the customer to validate
     * @return true if customer is eligible to place orders, false otherwise
     */
    public boolean validateCustomerEligibility(Long customerId) {
        logger.debug("Validating customer eligibility for ID: {}", customerId);
        
        if (customerId == null) {
            logger.error("Customer eligibility validation failed: Customer ID is null");
            return false;
        }
        
        // Check if customer exists and is active
        // Note: In a real implementation, this would query a repository
        // For simplicity here, we just check ID validity
        if (customerId <= 0) {
            logger.error("Customer eligibility validation failed: Invalid customer ID: {}", customerId);
            return false;
        }
        
        // TODO: Implement check against customer repository to verify active status
        
        // TODO: Check customer payment history/status
        
        // TODO: Check for any blocks on customer account
        
        return true;
    }
}