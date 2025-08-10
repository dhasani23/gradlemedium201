package com.gradlemedium201.businesslogic.monitor;

import com.gradlemedium201.businesslogic.processor.NotificationProcessor;
import com.gradlemedium201.businesslogic.service.InventoryService;
import com.gradlemedium201.datamodel.entity.Inventory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Monitor class for tracking inventory levels, generating low stock alerts,
 * and managing stock thresholds. This class is responsible for periodically
 * checking inventory levels across all products and generating alerts when
 * stock falls below defined thresholds.
 */
@Component
public class StockMonitor {

    private static final Logger logger = LoggerFactory.getLogger(StockMonitor.class);
    
    private final InventoryService inventoryService;
    private final NotificationProcessor notificationProcessor;
    
    @Value("${inventory.lowstock.threshold:5}")
    private int lowStockThreshold;
    
    // Cache of product-specific thresholds
    private final Map<Long, Integer> productThresholds = new HashMap<>();
    
    /**
     * Constructor with dependency injection
     *
     * @param inventoryService Service for inventory operations
     * @param notificationProcessor Processor for notifications
     */
    @Autowired
    public StockMonitor(InventoryService inventoryService, NotificationProcessor notificationProcessor) {
        this.inventoryService = inventoryService;
        this.notificationProcessor = notificationProcessor;
        logger.info("StockMonitor initialized with default low stock threshold of {}", lowStockThreshold);
    }
    
    /**
     * Monitor all product stock levels by checking current inventory
     * against configured thresholds
     */
    @Transactional(readOnly = true)
    public void monitorStockLevels() {
        logger.debug("Starting stock level monitoring cycle");
        
        try {
            List<Inventory> lowStockItems = checkLowStockItems();
            
            if (!lowStockItems.isEmpty()) {
                logger.info("Found {} items with low stock levels", lowStockItems.size());
                
                // Generate alerts for each low stock item
                for (Inventory inventory : lowStockItems) {
                    generateStockAlert(inventory);
                }
            } else {
                logger.debug("No items with low stock found during monitoring cycle");
            }
        } catch (Exception e) {
            logger.error("Error during stock level monitoring: {}", e.getMessage(), e);
            // FIXME: Add recovery mechanism for failed monitoring cycles
        }
    }
    
    /**
     * Check for items with low stock by retrieving all inventory
     * and comparing to thresholds
     *
     * @return List of inventory items with low stock
     */
    @Transactional(readOnly = true)
    public List<Inventory> checkLowStockItems() {
        List<Inventory> allInventory = inventoryService.getAllInventory();
        List<Inventory> lowStockItems = new ArrayList<>();
        
        logger.debug("Checking low stock status for {} inventory items", allInventory.size());
        
        for (Inventory inventory : allInventory) {
            if (isLowStock(inventory)) {
                lowStockItems.add(inventory);
            }
        }
        
        logger.debug("Found {} items with low stock", lowStockItems.size());
        return lowStockItems;
    }
    
    /**
     * Generate stock alert for low inventory by sending notifications
     * to appropriate parties
     *
     * @param inventory The inventory with low stock
     */
    public void generateStockAlert(Inventory inventory) {
        if (inventory == null) {
            logger.warn("Cannot generate alert for null inventory");
            return;
        }
        
        Long productId = inventory.getProduct().getId();
        String productName = inventory.getProduct().getName();
        int currentStock = inventory.getQuantityAvailable();
        int threshold = getThresholdForProduct(productId);
        
        logger.info("Generating stock alert for product {} ({}): Current stock {} below threshold {}", 
                productId, productName, currentStock, threshold);
        
        try {
            // Create alert message
            String alertMessage = String.format(
                "LOW STOCK ALERT: Product %s (ID: %d) has %d units remaining (Threshold: %d)",
                productName, productId, currentStock, threshold
            );
            
            // Get administrators who should receive the alert
            List<String> administrators = getAdministratorEmails();
            
            // Send notification through notification processor
            notificationProcessor.sendLowStockAlert(administrators, inventory.getProduct());
            
            // Record the alert generation in logs
            logger.info("Stock alert generated successfully for product {}", productId);
            
            // TODO: Implement alert history tracking for audit purposes
        } catch (Exception e) {
            logger.error("Failed to generate stock alert for product {}: {}", productId, e.getMessage(), e);
        }
    }
    
    /**
     * Update stock threshold for specific product
     *
     * @param productId The product identifier
     * @param threshold The new threshold value
     */
    public void updateStockThreshold(Long productId, int threshold) {
        if (productId == null || threshold < 0) {
            logger.warn("Invalid threshold update request: productId={}, threshold={}", productId, threshold);
            throw new IllegalArgumentException("Product ID must not be null and threshold must be non-negative");
        }
        
        // Store the product-specific threshold
        productThresholds.put(productId, threshold);
        
        logger.info("Updated stock threshold for product {}: new threshold={}", productId, threshold);
        
        // Check if current stock is already below the new threshold
        try {
            Inventory inventory = inventoryService.getInventoryByProductId(productId);
            if (inventory != null && isLowStock(inventory)) {
                logger.info("Current stock for product {} is already below the new threshold, generating alert", productId);
                generateStockAlert(inventory);
            }
        } catch (Exception e) {
            logger.warn("Could not check current stock level after threshold update: {}", e.getMessage());
            // Continue execution despite this non-critical error
        }
    }
    
    /**
     * Schedule periodic stock level checks using Spring's scheduling capability
     * This will run every hour by default
     */
    @Scheduled(fixedRateString = "${inventory.monitor.interval:3600000}")
    public void scheduleStockCheck() {
        logger.info("Running scheduled stock level check");
        monitorStockLevels();
    }
    
    /**
     * Check if the inventory has low stock by comparing with threshold
     *
     * @param inventory The inventory to check
     * @return true if stock is below threshold, false otherwise
     */
    public boolean isLowStock(Inventory inventory) {
        if (inventory == null) {
            return false;
        }
        
        int availableQuantity = inventory.getQuantityAvailable();
        Long productId = inventory.getProduct().getId();
        int threshold = getThresholdForProduct(productId);
        
        boolean isLow = availableQuantity <= threshold;
        
        if (isLow) {
            logger.debug("Low stock detected for product {}: {} units (threshold: {})",
                    productId, availableQuantity, threshold);
        }
        
        return isLow;
    }
    
    /**
     * Get threshold value for specific product, falling back to default if not defined
     *
     * @param productId The product identifier
     * @return The threshold value
     */
    private int getThresholdForProduct(Long productId) {
        // Return product-specific threshold if defined, otherwise use default
        return productThresholds.getOrDefault(productId, lowStockThreshold);
    }
    
    /**
     * Get list of administrator emails who should receive stock alerts
     *
     * @return List of administrator emails
     */
    private List<String> getAdministratorEmails() {
        // TODO: This should come from a configuration or admin user repository
        List<String> administrators = new ArrayList<>();
        administrators.add("inventory-manager@gradlemedium201.com");
        administrators.add("admin@gradlemedium201.com");
        return administrators;
    }
    
    /**
     * Set the default low stock threshold
     *
     * @param lowStockThreshold The new default threshold
     */
    public void setLowStockThreshold(int lowStockThreshold) {
        if (lowStockThreshold < 0) {
            throw new IllegalArgumentException("Stock threshold cannot be negative");
        }
        this.lowStockThreshold = lowStockThreshold;
        logger.info("Default low stock threshold updated to {}", lowStockThreshold);
    }
    
    /**
     * Get the default low stock threshold
     *
     * @return The default threshold value
     */
    public int getLowStockThreshold() {
        return lowStockThreshold;
    }
}