package com.gradlemedium201.businesslogic.model.report;

import java.time.LocalDate;
import java.util.List;

/**
 * Report containing current inventory status data.
 * Includes inventory levels, low stock alerts, and reorder recommendations.
 */
public class InventoryReport {
    private LocalDate generationDate;
    private List<InventoryItemSummary> inventoryItems;
    private int totalProducts;
    private long totalItemsCount;
    private long lowStockItemsCount;
    
    // Getters and setters
    public LocalDate getGenerationDate() {
        return generationDate;
    }
    
    public void setGenerationDate(LocalDate generationDate) {
        this.generationDate = generationDate;
    }
    
    public List<InventoryItemSummary> getInventoryItems() {
        return inventoryItems;
    }
    
    public void setInventoryItems(List<InventoryItemSummary> inventoryItems) {
        this.inventoryItems = inventoryItems;
    }
    
    public int getTotalProducts() {
        return totalProducts;
    }
    
    public void setTotalProducts(int totalProducts) {
        this.totalProducts = totalProducts;
    }
    
    public long getTotalItemsCount() {
        return totalItemsCount;
    }
    
    public void setTotalItemsCount(long totalItemsCount) {
        this.totalItemsCount = totalItemsCount;
    }
    
    public long getLowStockItemsCount() {
        return lowStockItemsCount;
    }
    
    public void setLowStockItemsCount(long lowStockItemsCount) {
        this.lowStockItemsCount = lowStockItemsCount;
    }
    
    /**
     * Calculate percentage of items that are low in stock
     * @return percentage value
     */
    public double getLowStockPercentage() {
        if (totalProducts == 0) {
            return 0.0;
        }
        return ((double) lowStockItemsCount / totalProducts) * 100.0;
    }
    
    @Override
    public String toString() {
        return "InventoryReport{" +
                "generationDate=" + generationDate +
                ", totalProducts=" + totalProducts +
                ", totalItemsCount=" + totalItemsCount +
                ", lowStockItemsCount=" + lowStockItemsCount +
                ", lowStockPercentage=" + getLowStockPercentage() + "%" +
                '}';
    }
}