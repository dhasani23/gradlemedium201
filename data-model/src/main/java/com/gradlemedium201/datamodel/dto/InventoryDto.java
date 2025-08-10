package com.gradlemedium201.datamodel.dto;

import java.util.Objects;

/**
 * Data transfer object for Inventory entity with stock level information and product details.
 * This DTO is used for transferring inventory data between application layers and provides
 * methods for stock level calculations and reorder determination.
 */
public class InventoryDto {
    
    private Long id;
    private ProductDto productDto;
    private Integer quantityOnHand;
    private Integer reservedQuantity;
    private Integer availableQuantity;
    private Integer reorderLevel;
    private boolean reorderNeeded;
    
    /**
     * Default constructor for InventoryDto.
     */
    public InventoryDto() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Parametrized constructor for InventoryDto.
     *
     * @param id Inventory identifier
     * @param productDto Product information
     * @param quantityOnHand Current stock quantity
     * @param reservedQuantity Reserved quantity
     * @param reorderLevel Reorder level
     */
    public InventoryDto(Long id, ProductDto productDto, Integer quantityOnHand,
                        Integer reservedQuantity, Integer reorderLevel) {
        this.id = id;
        this.productDto = productDto;
        this.quantityOnHand = quantityOnHand;
        this.reservedQuantity = reservedQuantity;
        this.reorderLevel = reorderLevel;
        
        // Calculate derived fields
        calculateAvailableQuantity();
        determineReorderNeeded();
    }
    
    /**
     * Gets inventory ID.
     *
     * @return the inventory ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets inventory ID.
     *
     * @param id the inventory ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets product information.
     *
     * @return the product information
     */
    public ProductDto getProductDto() {
        return productDto;
    }
    
    /**
     * Sets product information.
     *
     * @param productDto the product information to set
     */
    public void setProductDto(ProductDto productDto) {
        this.productDto = productDto;
    }
    
    /**
     * Gets current stock quantity.
     *
     * @return the current stock quantity
     */
    public Integer getQuantityOnHand() {
        return quantityOnHand;
    }
    
    /**
     * Sets current stock quantity.
     *
     * @param quantityOnHand the current stock quantity to set
     */
    public void setQuantityOnHand(Integer quantityOnHand) {
        if (quantityOnHand != null && quantityOnHand < 0) {
            // FIXME: Consider using a proper validation framework instead of runtime exceptions
            throw new IllegalArgumentException("Quantity on hand cannot be negative");
        }
        this.quantityOnHand = quantityOnHand;
        calculateAvailableQuantity();
        determineReorderNeeded();
    }
    
    /**
     * Gets reserved quantity.
     *
     * @return the reserved quantity
     */
    public Integer getReservedQuantity() {
        return reservedQuantity;
    }
    
    /**
     * Sets reserved quantity.
     *
     * @param reservedQuantity the reserved quantity to set
     */
    public void setReservedQuantity(Integer reservedQuantity) {
        if (reservedQuantity != null && reservedQuantity < 0) {
            throw new IllegalArgumentException("Reserved quantity cannot be negative");
        }
        this.reservedQuantity = reservedQuantity;
        calculateAvailableQuantity();
        determineReorderNeeded();
    }
    
    /**
     * Gets available quantity.
     *
     * @return the available quantity
     */
    public Integer getAvailableQuantity() {
        return availableQuantity;
    }
    
    /**
     * Gets reorder level.
     *
     * @return the reorder level
     */
    public Integer getReorderLevel() {
        return reorderLevel;
    }
    
    /**
     * Sets reorder level.
     *
     * @param reorderLevel the reorder level to set
     */
    public void setReorderLevel(Integer reorderLevel) {
        if (reorderLevel != null && reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative");
        }
        this.reorderLevel = reorderLevel;
        determineReorderNeeded();
    }
    
    /**
     * Checks if reorder is needed.
     *
     * @return true if reorder is needed, false otherwise
     */
    public boolean isReorderNeeded() {
        return reorderNeeded;
    }
    
    /**
     * Calculates the available quantity based on quantity on hand and reserved quantity.
     * Available quantity is the difference between quantity on hand and reserved quantity.
     */
    private void calculateAvailableQuantity() {
        if (quantityOnHand == null || reservedQuantity == null) {
            // If any required value is null, we can't calculate
            this.availableQuantity = null;
            return;
        }
        
        this.availableQuantity = Math.max(0, quantityOnHand - reservedQuantity);
    }
    
    /**
     * Determines whether a reorder is needed based on available quantity and reorder level.
     * Reorder is needed if available quantity is less than or equal to reorder level.
     */
    private void determineReorderNeeded() {
        if (availableQuantity == null || reorderLevel == null) {
            // Default to false if we can't determine
            this.reorderNeeded = false;
            return;
        }
        
        this.reorderNeeded = availableQuantity <= reorderLevel;
    }
    
    /**
     * Validates if the inventory data is complete and valid.
     *
     * @return true if the inventory data is valid, false otherwise
     */
    public boolean isValid() {
        // TODO: Implement comprehensive validation logic for inventory data
        return id != null && 
               productDto != null && 
               quantityOnHand != null && quantityOnHand >= 0 &&
               reservedQuantity != null && reservedQuantity >= 0 &&
               reorderLevel != null && reorderLevel >= 0;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryDto that = (InventoryDto) o;
        return reorderNeeded == that.reorderNeeded &&
                Objects.equals(id, that.id) &&
                Objects.equals(productDto, that.productDto) &&
                Objects.equals(quantityOnHand, that.quantityOnHand) &&
                Objects.equals(reservedQuantity, that.reservedQuantity) &&
                Objects.equals(availableQuantity, that.availableQuantity) &&
                Objects.equals(reorderLevel, that.reorderLevel);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, productDto, quantityOnHand, reservedQuantity, 
                           availableQuantity, reorderLevel, reorderNeeded);
    }
    
    @Override
    public String toString() {
        return "InventoryDto{" +
                "id=" + id +
                ", product=" + (productDto != null ? productDto.getName() + " (ID: " + productDto.getId() + ")" : null) +
                ", quantityOnHand=" + quantityOnHand +
                ", reservedQuantity=" + reservedQuantity +
                ", availableQuantity=" + availableQuantity +
                ", reorderLevel=" + reorderLevel +
                ", reorderNeeded=" + reorderNeeded +
                '}';
    }
}