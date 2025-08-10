package com.gradlemedium201.datamodel.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cart entity representing a shopping cart.
 */
@Entity
public class Cart {
    
    @Id
    @GeneratedValue
    private Long id;
    
    @ManyToOne
    private Customer customer;
    
    private LocalDateTime createdDate;
    private LocalDateTime lastUpdatedDate;
    private String sessionId;
    private BigDecimal totalAmount;
    private String promoCode;
    
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();
    
    public Cart() {
        // Default constructor
    }
    
    public Cart(Customer customer) {
        this.customer = customer;
        this.createdDate = LocalDateTime.now();
        this.lastUpdatedDate = LocalDateTime.now();
        this.totalAmount = BigDecimal.ZERO;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
    
    public LocalDateTime getLastUpdatedDate() {
        return lastUpdatedDate;
    }
    
    public void setLastUpdatedDate(LocalDateTime lastUpdatedDate) {
        this.lastUpdatedDate = lastUpdatedDate;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public List<CartItem> getCartItems() {
        return cartItems;
    }
    
    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }
    
    public String getPromoCode() {
        return promoCode;
    }
    
    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }
    
    /**
     * Add a cart item to this cart
     * 
     * @param item the cart item to add
     */
    public void addCartItem(CartItem item) {
        cartItems.add(item);
        item.setCart(this);
    }
    
    /**
     * Remove a cart item from this cart
     * 
     * @param item the cart item to remove
     */
    public void removeCartItem(CartItem item) {
        cartItems.remove(item);
        item.setCart(null);
    }
    
    /**
     * Find a cart item by product ID
     * 
     * @param productId the product ID
     * @return the cart item or null if not found
     */
    public CartItem findCartItemByProductId(Long productId) {
        if (productId == null) {
            return null;
        }
        
        for (CartItem item : cartItems) {
            if (item.getProduct() != null && productId.equals(item.getProduct().getId())) {
                return item;
            }
        }
        return null;
    }
    
    /**
     * Recalculate all totals for this cart
     */
    public void recalculateTotals() {
        BigDecimal total = BigDecimal.ZERO;
        
        for (CartItem item : cartItems) {
            if (item.getSubtotal() != null) {
                total = total.add(item.getSubtotal());
            }
        }
        
        this.totalAmount = total;
        this.lastUpdatedDate = LocalDateTime.now();
    }
    
    /**
     * Clear all items from the cart
     */
    public void clear() {
        cartItems.clear();
        totalAmount = BigDecimal.ZERO;
        lastUpdatedDate = LocalDateTime.now();
    }
}