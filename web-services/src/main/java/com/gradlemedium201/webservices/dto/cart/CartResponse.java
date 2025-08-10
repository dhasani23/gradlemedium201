package com.gradlemedium201.webservices.dto.cart;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Response DTO for shopping cart with items and total calculation.
 * Contains cart information including cart items, totals, and last updated timestamp.
 */
public class CartResponse {
    
    private Long id;
    private Long customerId;
    private List<CartItemResponse> items;
    private int totalItems;
    private BigDecimal totalAmount;
    private LocalDateTime lastUpdated;
    
    /**
     * Default constructor.
     */
    public CartResponse() {
        this.items = new ArrayList<>();
        this.totalAmount = BigDecimal.ZERO;
        this.totalItems = 0;
    }
    
    /**
     * Parameterized constructor to create cart response with essential fields.
     * 
     * @param id cart unique identifier
     * @param customerId customer ID who owns the cart
     */
    public CartResponse(Long id, Long customerId) {
        this();
        this.id = id;
        this.customerId = customerId;
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Checks if the cart is empty (contains no items).
     * 
     * @return true if cart has no items, false otherwise
     */
    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }
    
    /**
     * Calculates total cart amount by summing up all item totals.
     * 
     * @return the total cart amount
     */
    public BigDecimal calculateTotal() {
        if (isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal total = BigDecimal.ZERO;
        for (CartItemResponse item : items) {
            total = total.add(item.getItemTotal());
        }
        
        // Update the total amount field
        this.totalAmount = total;
        return total;
    }
    
    /**
     * Get cart unique identifier.
     * 
     * @return the cart ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set cart unique identifier.
     * 
     * @param id the cart ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get customer ID who owns the cart.
     * 
     * @return the customer ID
     */
    public Long getCustomerId() {
        return customerId;
    }
    
    /**
     * Set customer ID who owns the cart.
     * 
     * @param customerId the customer ID to set
     */
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    /**
     * Get list of cart items.
     * 
     * @return the list of cart items
     */
    public List<CartItemResponse> getItems() {
        return items;
    }
    
    /**
     * Set list of cart items.
     * 
     * @param items the list of cart items to set
     */
    public void setItems(List<CartItemResponse> items) {
        this.items = items;
        this.totalItems = items != null ? countTotalItems() : 0;
        this.totalAmount = calculateTotal();
    }
    
    /**
     * Get total number of items in cart.
     * 
     * @return the total number of items
     */
    public int getTotalItems() {
        return totalItems;
    }
    
    /**
     * Set total number of items in cart.
     * 
     * @param totalItems the total number of items to set
     */
    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }
    
    /**
     * Get total cart amount.
     * 
     * @return the total cart amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * Set total cart amount.
     * 
     * @param totalAmount the total cart amount to set
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    /**
     * Get last cart update timestamp.
     * 
     * @return the last updated timestamp
     */
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    /**
     * Set last cart update timestamp.
     * 
     * @param lastUpdated the last updated timestamp to set
     */
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    /**
     * Helper method to count the total number of individual items in the cart.
     * 
     * @return the sum of all item quantities
     */
    private int countTotalItems() {
        if (isEmpty()) {
            return 0;
        }
        
        int count = 0;
        for (CartItemResponse item : items) {
            count += item.getQuantity();
        }
        return count;
    }
    
    @Override
    public String toString() {
        return "CartResponse{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", items=" + (items != null ? items.size() : 0) +
                ", totalItems=" + totalItems +
                ", totalAmount=" + totalAmount +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
    
    // TODO: Add support for applying discount coupons to the cart
    
    // FIXME: The calculateTotal method doesn't handle discounts or promotions yet
}