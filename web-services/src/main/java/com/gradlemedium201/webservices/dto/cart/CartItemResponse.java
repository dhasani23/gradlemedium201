package com.gradlemedium201.webservices.dto.cart;

import java.math.BigDecimal;

/**
 * Response DTO for cart items in the shopping cart.
 * Contains detailed information about each product in the cart along with quantity and calculated totals.
 */
public class CartItemResponse {
    
    private Long id;
    private Long productId;
    private String productName;
    private String productImageUrl;
    private BigDecimal unitPrice;
    private int quantity;
    private BigDecimal itemTotal;
    
    /**
     * Default constructor.
     */
    public CartItemResponse() {
        this.unitPrice = BigDecimal.ZERO;
        this.quantity = 0;
        this.itemTotal = BigDecimal.ZERO;
    }
    
    /**
     * Parameterized constructor to create cart item response with essential fields.
     * 
     * @param id the cart item ID
     * @param productId the product ID
     * @param productName the product name
     * @param unitPrice the unit price of the product
     * @param quantity the quantity of the product in cart
     */
    public CartItemResponse(Long id, Long productId, String productName, BigDecimal unitPrice, int quantity) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.itemTotal = calculateItemTotal();
    }
    
    /**
     * Calculate the total price for this cart item (unitPrice * quantity).
     * 
     * @return the calculated item total price
     */
    public BigDecimal calculateItemTotal() {
        if (unitPrice == null || quantity <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = unitPrice.multiply(new BigDecimal(quantity));
        this.itemTotal = total;
        return total;
    }
    
    /**
     * Get the cart item ID.
     * 
     * @return the cart item ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set the cart item ID.
     * 
     * @param id the cart item ID to set
     */
    public void setId(Long id) {
        this.id = id;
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
     * Get the product name.
     * 
     * @return the product name
     */
    public String getProductName() {
        return productName;
    }
    
    /**
     * Set the product name.
     * 
     * @param productName the product name to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    /**
     * Get the product image URL.
     * 
     * @return the product image URL
     */
    public String getProductImageUrl() {
        return productImageUrl;
    }
    
    /**
     * Set the product image URL.
     * 
     * @param productImageUrl the product image URL to set
     */
    public void setProductImageUrl(String productImageUrl) {
        this.productImageUrl = productImageUrl;
    }
    
    /**
     * Get the unit price.
     * 
     * @return the unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    /**
     * Set the unit price and recalculate the item total.
     * 
     * @param unitPrice the unit price to set
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        this.itemTotal = calculateItemTotal();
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
     * Set the quantity and recalculate the item total.
     * 
     * @param quantity the quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.itemTotal = calculateItemTotal();
    }
    
    /**
     * Get the item total.
     * 
     * @return the item total
     */
    public BigDecimal getItemTotal() {
        return itemTotal;
    }
    
    /**
     * Set the item total directly (rarely used as this is usually calculated).
     * 
     * @param itemTotal the item total to set
     */
    public void setItemTotal(BigDecimal itemTotal) {
        this.itemTotal = itemTotal;
    }
    
    @Override
    public String toString() {
        return "CartItemResponse{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", unitPrice=" + unitPrice +
                ", quantity=" + quantity +
                ", itemTotal=" + itemTotal +
                '}';
    }
    
    // TODO: Add support for product options and variants
    
    // FIXME: Need to handle inventory validation when adding items to cart
}