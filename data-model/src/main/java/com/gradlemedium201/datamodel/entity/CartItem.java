package com.gradlemedium201.datamodel.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * CartItem entity representing items in a shopping cart.
 */
@Entity
public class CartItem {
    
    @Id
    @GeneratedValue
    private Long id;
    
    @ManyToOne
    private Cart cart;
    
    @ManyToOne
    private Product product;
    
    private Integer quantity;
    private BigDecimal subtotal;
    private BigDecimal unitPrice;
    
    public CartItem() {
        // Default constructor
    }
    
    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        
        if (product != null && product.getPrice() != null) {
            this.unitPrice = product.getPrice();
            this.subtotal = calculateSubtotal();
        }
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Cart getCart() {
        return cart;
    }
    
    public void setCart(Cart cart) {
        this.cart = cart;
    }
    
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    /**
     * Calculate the subtotal based on unit price and quantity
     * 
     * @return the calculated subtotal
     */
    public BigDecimal calculateSubtotal() {
        if (this.unitPrice == null || this.quantity == null || this.quantity <= 0) {
            return BigDecimal.ZERO;
        }
        
        return this.unitPrice.multiply(BigDecimal.valueOf(this.quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }
}