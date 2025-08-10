package com.gradlemedium201.webservices.dto.product;

import java.math.BigDecimal;

/**
 * Response DTO for product information including pricing and availability.
 * This class represents the product data that is returned to clients through API responses.
 */
public class ProductResponse {

    /**
     * Product unique identifier
     */
    private Long id;
    
    /**
     * Product name
     */
    private String name;
    
    /**
     * Product description
     */
    private String description;
    
    /**
     * Product price
     */
    private BigDecimal price;
    
    /**
     * Product category
     */
    private String category;
    
    /**
     * Available stock quantity
     */
    private int stockQuantity;
    
    /**
     * Product image URL
     */
    private String imageUrl;
    
    /**
     * Product active status
     */
    private boolean isActive;
    
    /**
     * Default constructor
     */
    public ProductResponse() {
        // Default constructor
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param id Product unique identifier
     * @param name Product name
     * @param description Product description
     * @param price Product price
     * @param category Product category
     * @param stockQuantity Available stock quantity
     * @param imageUrl Product image URL
     * @param isActive Product active status
     */
    public ProductResponse(Long id, String name, String description, BigDecimal price, 
                          String category, int stockQuantity, String imageUrl, boolean isActive) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.imageUrl = imageUrl;
        this.isActive = isActive;
    }

    /**
     * Check if product is in stock
     * 
     * @return true if product has stock quantity greater than 0, false otherwise
     */
    public boolean isInStock() {
        // FIXME: Consider adding business rules for minimum threshold instead of just > 0
        return stockQuantity > 0;
    }

    /**
     * Get product ID
     * 
     * @return product ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set product ID
     * 
     * @param id product ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get product name
     * 
     * @return product name
     */
    public String getName() {
        return name;
    }

    /**
     * Set product name
     * 
     * @param name product name
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get product description
     * 
     * @return product description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Set product description
     * 
     * @param description product description
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Get product price
     * 
     * @return product price
     */
    public BigDecimal getPrice() {
        return price;
    }
    
    /**
     * Set product price
     * 
     * @param price product price
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    /**
     * Get product category
     * 
     * @return product category
     */
    public String getCategory() {
        return category;
    }
    
    /**
     * Set product category
     * 
     * @param category product category
     */
    public void setCategory(String category) {
        this.category = category;
    }
    
    /**
     * Get available stock quantity
     * 
     * @return stock quantity
     */
    public int getStockQuantity() {
        return stockQuantity;
    }
    
    /**
     * Set available stock quantity
     * 
     * @param stockQuantity stock quantity
     */
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
    
    /**
     * Get product image URL
     * 
     * @return image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }
    
    /**
     * Set product image URL
     * 
     * @param imageUrl image URL
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    /**
     * Check if product is active
     * 
     * @return true if product is active, false otherwise
     */
    public boolean isActive() {
        return isActive;
    }
    
    /**
     * Set product active status
     * 
     * @param isActive product active status
     */
    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }
    
    /**
     * Returns a string representation of this ProductResponse object
     * 
     * @return string representation of this ProductResponse
     */
    @Override
    public String toString() {
        return "ProductResponse{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + (description != null ? description.substring(0, Math.min(description.length(), 20)) + "..." : null) + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", stockQuantity=" + stockQuantity +
                ", imageUrl='" + imageUrl + '\'' +
                ", isActive=" + isActive +
                '}';
    }
    
    /**
     * Calculate discount price based on percentage
     * 
     * TODO: Implement discount calculation logic
     * 
     * @param discountPercentage percentage to discount
     * @return discounted price
     */
    public BigDecimal calculateDiscountedPrice(double discountPercentage) {
        // Placeholder for future implementation
        if (price == null) {
            return BigDecimal.ZERO;
        }
        
        if (discountPercentage <= 0 || discountPercentage >= 100) {
            return price;
        }
        
        // TODO: Implement proper discount calculation with rounding rules
        return price;
    }
}