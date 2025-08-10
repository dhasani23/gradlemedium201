package com.gradlemedium201.businesslogic.model.report;

/**
 * Summary of inventory data for an individual product.
 * Includes current stock levels, reserved quantities, and reorder status.
 */
public class InventoryItemSummary {
    private Long productId;
    private String productName;
    private String productSku;
    private int quantityOnHand;
    private int reservedQuantity;
    private int availableQuantity;
    private int reorderLevel;
    private boolean reorderNeeded;
    
    // Getters and setters
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public String getProductSku() {
        return productSku;
    }
    
    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }
    
    public int getQuantityOnHand() {
        return quantityOnHand;
    }
    
    public void setQuantityOnHand(int quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }
    
    public int getReservedQuantity() {
        return reservedQuantity;
    }
    
    public void setReservedQuantity(int reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }
    
    public int getAvailableQuantity() {
        return availableQuantity;
    }
    
    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }
    
    public int getReorderLevel() {
        return reorderLevel;
    }
    
    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }
    
    public boolean isReorderNeeded() {
        return reorderNeeded;
    }
    
    public void setReorderNeeded(boolean reorderNeeded) {
        this.reorderNeeded = reorderNeeded;
    }
    
    @Override
    public String toString() {
        return "InventoryItemSummary{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", productSku='" + productSku + '\'' +
                ", quantityOnHand=" + quantityOnHand +
                ", availableQuantity=" + availableQuantity +
                ", reorderNeeded=" + reorderNeeded +
                '}';
    }
}