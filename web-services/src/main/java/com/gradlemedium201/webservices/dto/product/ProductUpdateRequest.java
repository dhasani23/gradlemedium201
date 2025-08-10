package com.gradlemedium201.webservices.dto.product;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;

/**
 * Request DTO for updating existing product information.
 * This class represents the data structure required for product updates
 * with fields that can be modified in an existing product.
 */
public class ProductUpdateRequest {

    private String name;
    private String description;
    
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;
    
    private String category;
    
    @Min(value = 0, message = "Stock quantity cannot be negative")
    private int stockQuantity;
    
    private String imageUrl;

    /**
     * Default constructor
     */
    public ProductUpdateRequest() {
        // Default constructor required for JSON deserialization
    }

    /**
     * Parameterized constructor for creating a product update request with all fields
     * 
     * @param name Updated product name
     * @param description Updated product description
     * @param price Updated product price
     * @param category Updated product category
     * @param stockQuantity Updated stock quantity
     * @param imageUrl Updated product image URL
     */
    public ProductUpdateRequest(String name, String description, BigDecimal price, 
            String category, int stockQuantity, String imageUrl) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.imageUrl = imageUrl;
    }

    /**
     * Get updated product name
     * 
     * @return the updated product name
     */
    public String getName() {
        return name;
    }

    /**
     * Set updated product name
     * 
     * @param name the updated product name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get updated product description
     * 
     * @return the updated product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set updated product description
     * 
     * @param description the updated product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get updated product price
     * 
     * @return the updated product price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Set updated product price
     * 
     * @param price the updated product price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Get updated product category
     * 
     * @return the updated product category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Set updated product category
     * 
     * @param category the updated product category to set
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Get updated stock quantity
     * 
     * @return the updated stock quantity
     */
    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Set updated stock quantity
     * 
     * @param stockQuantity the updated stock quantity to set
     */
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /**
     * Get updated product image URL
     * 
     * @return the updated image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Set updated product image URL
     * 
     * @param imageUrl the updated image URL to set
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    /**
     * Validates that at least one field has been provided for update.
     * 
     * @return true if at least one field is non-null, false otherwise
     */
    public boolean hasUpdateFields() {
        return name != null || description != null || price != null || 
                category != null || stockQuantity > 0 || imageUrl != null;
    }

    /**
     * Validates the update data beyond the standard validation annotations.
     * 
     * @return true if additional validation passes, false otherwise
     */
    public boolean validateUpdateData() {
        // TODO: Add custom validation logic for product updates
        // For example, validate that certain fields aren't changed in specific circumstances
        
        // FIXME: Implement proper partial update logic to handle null values
        // which should indicate "no change" rather than "set to null"
        
        return hasUpdateFields();
    }
    
    @Override
    public String toString() {
        return "ProductUpdateRequest [name=" + name + ", description=" + (description != null ? description.substring(0, 
                Math.min(description.length(), 20)) + "..." : "null") + 
                ", price=" + price + ", category=" + category + 
                ", stockQuantity=" + stockQuantity + ", imageUrl=" + imageUrl + "]";
    }
}