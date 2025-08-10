package com.gradlemedium201.webservices.dto.cart;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;

/**
 * Request DTO for adding or updating items in the shopping cart.
 * Contains product identifier and quantity information with appropriate validation.
 */
public class CartItemRequest {
    
    @NotNull(message = "Product ID cannot be null")
    private Long productId;
    
    @NotNull(message = "Quantity cannot be null")
    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;
    
    /**
     * Default constructor for deserialization support.
     */
    public CartItemRequest() {
        // Default constructor required for JSON deserialization
    }
    
    /**
     * Parameterized constructor to create cart item request with all fields.
     * 
     * @param productId the ID of the product to add to cart
     * @param quantity the quantity of the product
     */
    public CartItemRequest(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
    
    /**
     * Get the product ID.
     * 
     * @return the product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Set the product ID.
     * 
     * @param productId the product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    /**
     * Get the quantity.
     * 
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }
    
    /**
     * Set the quantity.
     * 
     * @param quantity the quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    @Override
    public String toString() {
        return "CartItemRequest{" +
                "productId=" + productId +
                ", quantity=" + quantity +
                '}';
    }
    
    // TODO: Consider adding validation method to verify product existence before processing
    
    // FIXME: Primitive int type for quantity may cause issues with JSON deserialization if null value is received
}