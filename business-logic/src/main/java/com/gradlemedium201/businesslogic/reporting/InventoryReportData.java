package com.gradlemedium201.businesslogic.reporting;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Data container class for inventory report information.
 */
public class InventoryReportData {
    
    private LocalDate reportDate;
    private Integer totalProducts;
    private Integer lowStockProducts;
    private Integer outOfStockProducts;
    private Double totalInventoryValue;
    private List<InventoryItem> inventoryItems;
    private Map<String, Integer> productsByCategory;
    
    public InventoryReportData() {
        // Default constructor
    }
    
    /**
     * Container class for inventory item information
     */
    public static class InventoryItem {
        private String productId;
        private String productName;
        private String category;
        private Integer currentStock;
        private Integer reorderLevel;
        private Double unitPrice;
        private Double totalValue;
        
        public InventoryItem(String productId, String productName, String category, 
                          Integer currentStock, Integer reorderLevel, 
                          Double unitPrice, Double totalValue) {
            this.productId = productId;
            this.productName = productName;
            this.category = category;
            this.currentStock = currentStock;
            this.reorderLevel = reorderLevel;
            this.unitPrice = unitPrice;
            this.totalValue = totalValue;
        }
        
        // Getters and setters
        public String getProductId() {
            return productId;
        }
        
        public void setProductId(String productId) {
            this.productId = productId;
        }
        
        public String getProductName() {
            return productName;
        }
        
        public void setProductName(String productName) {
            this.productName = productName;
        }
        
        public String getCategory() {
            return category;
        }
        
        public void setCategory(String category) {
            this.category = category;
        }
        
        public Integer getCurrentStock() {
            return currentStock;
        }
        
        public void setCurrentStock(Integer currentStock) {
            this.currentStock = currentStock;
        }
        
        public Integer getReorderLevel() {
            return reorderLevel;
        }
        
        public void setReorderLevel(Integer reorderLevel) {
            this.reorderLevel = reorderLevel;
        }
        
        public Double getUnitPrice() {
            return unitPrice;
        }
        
        public void setUnitPrice(Double unitPrice) {
            this.unitPrice = unitPrice;
        }
        
        public Double getTotalValue() {
            return totalValue;
        }
        
        public void setTotalValue(Double totalValue) {
            this.totalValue = totalValue;
        }
        
        /**
         * Check if inventory item is low on stock
         * @return true if current stock is below reorder level
         */
        public boolean isLowStock() {
            return currentStock <= reorderLevel;
        }
        
        /**
         * Check if inventory item is out of stock
         * @return true if current stock is zero
         */
        public boolean isOutOfStock() {
            return currentStock <= 0;
        }
    }
    
    // Getters and setters
    public LocalDate getReportDate() {
        return reportDate;
    }
    
    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }
    
    public Integer getTotalProducts() {
        return totalProducts;
    }
    
    public void setTotalProducts(Integer totalProducts) {
        this.totalProducts = totalProducts;
    }
    
    public Integer getLowStockProducts() {
        return lowStockProducts;
    }
    
    public void setLowStockProducts(Integer lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }
    
    public Integer getOutOfStockProducts() {
        return outOfStockProducts;
    }
    
    public void setOutOfStockProducts(Integer outOfStockProducts) {
        this.outOfStockProducts = outOfStockProducts;
    }
    
    public Double getTotalInventoryValue() {
        return totalInventoryValue;
    }
    
    public void setTotalInventoryValue(Double totalInventoryValue) {
        this.totalInventoryValue = totalInventoryValue;
    }
    
    public List<InventoryItem> getInventoryItems() {
        return inventoryItems;
    }
    
    public void setInventoryItems(List<InventoryItem> inventoryItems) {
        this.inventoryItems = inventoryItems;
    }
    
    public Map<String, Integer> getProductsByCategory() {
        return productsByCategory;
    }
    
    public void setProductsByCategory(Map<String, Integer> productsByCategory) {
        this.productsByCategory = productsByCategory;
    }
}