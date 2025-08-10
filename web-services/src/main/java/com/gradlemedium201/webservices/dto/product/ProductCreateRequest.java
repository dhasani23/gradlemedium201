package com.gradlemedium201.webservices.dto.product;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Request DTO for creating new products with validation.
 * This class represents the data structure required for product creation
 * and includes validation constraints to ensure data integrity.
 */
public class ProductCreateRequest {

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @NotNull(message = "Product price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;

    @NotBlank(message = "Product category is required")
    private String category;

    @Min(value = 0, message = "Stock quantity cannot be negative")
    private int stockQuantity;

    private String imageUrl;

    /**
     * Default constructor
     */
    public ProductCreateRequest() {
        // Default constructor required for JSON deserialization
    }

    /**
     * Parameterized constructor for creating a product request with all fields
     * 
     * @param name Product name
     * @param description Product description
     * @param price Product price
     * @param category Product category
     * @param stockQuantity Initial stock quantity
     * @param imageUrl Product image URL
     */
    public ProductCreateRequest(String name, String description, BigDecimal price, 
            String category, int stockQuantity, String imageUrl) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.imageUrl = imageUrl;
    }

    /**
     * Get product name
     * 
     * @return the product name
     */
    public String getName() {
        return name;
    }

    /**
     * Set product name
     * 
     * @param name the product name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get product description
     * 
     * @return the product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set product description
     * 
     * @param description the product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get product price
     * 
     * @return the product price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Set product price
     * 
     * @param price the product price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Get product category
     * 
     * @return the product category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Set product category
     * 
     * @param category the product category to set
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Get initial stock quantity
     * 
     * @return the stock quantity
     */
    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Set initial stock quantity
     * 
     * @param stockQuantity the stock quantity to set
     */
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /**
     * Get product image URL
     * 
     * @return the image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Set product image URL
     * 
     * @param imageUrl the image URL to set
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Validates the product data beyond the standard validation annotations.
     * 
     * @return true if additional validation passes, false otherwise
     */
    public boolean validateProductData() {
        // TODO: Add custom validation logic for product data
        // For example, validate category against a predefined list of valid categories
        
        // FIXME: Implement proper image URL validation for security purposes
        
        return true;
    }
    
    @Override
    public String toString() {
        return "ProductCreateRequest [name=" + name + ", description=" + (description != null ? description.substring(0, 
                Math.min(description.length(), 20)) + "..." : "null") + 
                ", price=" + price + ", category=" + category + 
                ", stockQuantity=" + stockQuantity + ", imageUrl=" + imageUrl + "]";
    }
}