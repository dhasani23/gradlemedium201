package com.gradlemedium201.datamodel.dto;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Data transfer object for Product entity with pricing validation and category information.
 * This DTO is used for transferring product data between application layers and provides
 * validation for product pricing.
 */
public class ProductDto {
    
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String sku;
    private Long categoryId;
    private String categoryName;
    private String brand;
    private boolean active;

    /**
     * Default constructor for ProductDto.
     */
    public ProductDto() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Parametrized constructor for ProductDto.
     *
     * @param id Product identifier
     * @param name Product name
     * @param description Product description
     * @param price Product price
     * @param sku Product SKU
     * @param categoryId Category identifier
     * @param categoryName Category name
     * @param brand Product brand
     * @param active Product active status
     */
    public ProductDto(Long id, String name, String description, BigDecimal price, String sku, 
                     Long categoryId, String categoryName, String brand, boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.sku = sku;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.brand = brand;
        this.active = active;
    }

    /**
     * Gets product ID.
     *
     * @return the product ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets product ID.
     *
     * @param id the product ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets product name.
     *
     * @return the product name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets product name.
     *
     * @param name the product name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets product description.
     *
     * @return the product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets product description.
     *
     * @param description the product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets product price.
     *
     * @return the product price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Sets product price.
     * Validates that the price is positive.
     *
     * @param price the product price to set
     */
    public void setPrice(BigDecimal price) {
        // Validate price is positive
        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            // FIXME: Consider using a proper validation framework instead of runtime exceptions
            throw new IllegalArgumentException("Product price cannot be negative");
        }
        this.price = price;
    }

    /**
     * Gets product SKU.
     *
     * @return the product SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Sets product SKU.
     *
     * @param sku the product SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Gets category ID.
     *
     * @return the category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets category ID.
     *
     * @param categoryId the category ID to set
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Gets category name.
     *
     * @return the category name
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Sets category name.
     *
     * @param categoryName the category name to set
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Gets product brand.
     *
     * @return the product brand
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Sets product brand.
     *
     * @param brand the product brand to set
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Gets product active status.
     *
     * @return true if the product is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets product active status.
     *
     * @param active the product active status to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductDto that = (ProductDto) o;
        return active == that.active &&
                Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(description, that.description) &&
                Objects.equals(price, that.price) &&
                Objects.equals(sku, that.sku) &&
                Objects.equals(categoryId, that.categoryId) &&
                Objects.equals(categoryName, that.categoryName) &&
                Objects.equals(brand, that.brand);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, price, sku, categoryId, categoryName, brand, active);
    }

    @Override
    public String toString() {
        return "ProductDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + (description != null ? description.substring(0, Math.min(description.length(), 20)) + "..." : null) + '\'' +
                ", price=" + price +
                ", sku='" + sku + '\'' +
                ", categoryId=" + categoryId +
                ", categoryName='" + categoryName + '\'' +
                ", brand='" + brand + '\'' +
                ", active=" + active +
                '}';
    }
    
    /**
     * Validates if the product data is complete and valid.
     *
     * @return true if the product data is valid, false otherwise
     */
    public boolean isValid() {
        // TODO: Implement comprehensive validation logic
        return name != null && !name.isEmpty() && 
               sku != null && !sku.isEmpty() && 
               price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }
}