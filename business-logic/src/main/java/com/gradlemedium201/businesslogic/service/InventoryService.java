package com.gradlemedium201.businesslogic.service;

import com.gradlemedium201.businesslogic.monitor.StockMonitor;
import com.gradlemedium201.businesslogic.processor.NotificationProcessor;
import com.gradlemedium201.businesslogic.repository.InventoryRepository;
import com.gradlemedium201.datamodel.entity.Inventory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Service class for inventory management including stock tracking, inventory updates,
 * low stock alerts, and inventory reporting.
 * 
 * Handles inventory operations such as updating stock levels, reserving inventory for orders,
 * checking availability, and generating alerts for low stock conditions.
 */
@Service
public class InventoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    
    private final InventoryRepository inventoryRepository;
    private final StockMonitor stockMonitor;
    private final NotificationProcessor notificationProcessor;
    
    /**
     * Constructor for dependency injection
     * 
     * @param inventoryRepository Repository for inventory data access operations
     * @param stockMonitor Monitor for stock level tracking
     * @param notificationProcessor Processor for inventory notifications
     */
    @Autowired
    public InventoryService(InventoryRepository inventoryRepository, 
                           StockMonitor stockMonitor,
                           NotificationProcessor notificationProcessor) {
        this.inventoryRepository = inventoryRepository;
        this.stockMonitor = stockMonitor;
        this.notificationProcessor = notificationProcessor;
    }
    
    /**
     * Update product stock quantity
     * 
     * @param productId The product identifier
     * @param quantity The quantity to add (positive) or remove (negative)
     * @throws NoSuchElementException if the product inventory doesn't exist
     */
    @Transactional
    public void updateStock(Long productId, int quantity) {
        logger.debug("Updating stock for product ID {} with quantity change {}", productId, quantity);
        
        Inventory inventory = getInventoryForProduct(productId);
        
        // Calculate new stock level
        int currentStock = inventory.getQuantityAvailable();
        int newStock = currentStock + quantity;
        
        // Validate the new stock level
        if (newStock < 0) {
            logger.warn("Attempted to set negative stock level for product {}: {}", productId, newStock);
            throw new IllegalArgumentException("Stock level cannot be negative");
        }
        
        // Update stock level
        inventory.setQuantityAvailable(newStock);
        inventoryRepository.save(inventory);
        
        // Check if stock level is below threshold
        if (stockMonitor.isLowStock(inventory)) {
            generateLowStockAlert(productId);
        }
        
        logger.info("Stock updated for product {}: {} -> {}", productId, currentStock, newStock);
    }
    
    /**
     * Reserve stock for order processing
     * 
     * @param productId The product identifier
     * @param quantity The quantity to reserve
     * @return true if reservation was successful, false if insufficient stock
     * @throws NoSuchElementException if the product inventory doesn't exist
     */
    @Transactional
    public boolean reserveStock(Long productId, int quantity) {
        logger.debug("Attempting to reserve {} units for product {}", quantity, productId);
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Reservation quantity must be positive");
        }
        
        Inventory inventory = getInventoryForProduct(productId);
        
        // Check if there is enough available stock
        int availableStock = inventory.getQuantityAvailable();
        int reservedStock = inventory.getQuantityReserved();
        
        if (availableStock < quantity) {
            logger.warn("Insufficient stock for product {}: requested={}, available={}", 
                    productId, quantity, availableStock);
            return false;
        }
        
        // Update stock levels
        inventory.setQuantityAvailable(availableStock - quantity);
        inventory.setQuantityReserved(reservedStock + quantity);
        inventoryRepository.save(inventory);
        
        logger.info("Reserved {} units for product {}. Available: {}, Reserved: {}", 
                quantity, productId, availableStock - quantity, reservedStock + quantity);
        return true;
    }
    
    /**
     * Release previously reserved stock
     * 
     * @param productId The product identifier
     * @param quantity The quantity to release from reservation
     * @throws NoSuchElementException if the product inventory doesn't exist
     * @throws IllegalArgumentException if trying to release more than reserved
     */
    @Transactional
    public void releaseReservedStock(Long productId, int quantity) {
        logger.debug("Releasing {} units of reserved stock for product {}", quantity, productId);
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Release quantity must be positive");
        }
        
        Inventory inventory = getInventoryForProduct(productId);
        
        int availableStock = inventory.getQuantityAvailable();
        int reservedStock = inventory.getQuantityReserved();
        
        // Validate the release request
        if (reservedStock < quantity) {
            logger.error("Cannot release more stock than reserved for product {}: requested={}, reserved={}", 
                    productId, quantity, reservedStock);
            throw new IllegalArgumentException("Cannot release more stock than reserved");
        }
        
        // Update stock levels
        inventory.setQuantityAvailable(availableStock + quantity);
        inventory.setQuantityReserved(reservedStock - quantity);
        inventoryRepository.save(inventory);
        
        logger.info("Released {} units for product {}. Available: {}, Reserved: {}", 
                quantity, productId, availableStock + quantity, reservedStock - quantity);
    }
    
    /**
     * Check if sufficient stock is available
     * 
     * @param productId The product identifier
     * @param requiredQuantity The quantity required
     * @return true if sufficient stock is available, false otherwise
     */
    public boolean checkStockAvailability(Long productId, int requiredQuantity) {
        logger.debug("Checking stock availability for product {} with required quantity {}", productId, requiredQuantity);
        
        if (requiredQuantity <= 0) {
            logger.warn("Invalid required quantity: {}", requiredQuantity);
            throw new IllegalArgumentException("Required quantity must be positive");
        }
        
        Optional<Inventory> inventoryOpt = inventoryRepository.findByProductId(productId);
        
        if (!inventoryOpt.isPresent()) {
            logger.warn("No inventory record found for product ID {}", productId);
            return false;
        }
        
        Inventory inventory = inventoryOpt.get();
        int availableStock = inventory.getQuantityAvailable();
        
        boolean isAvailable = availableStock >= requiredQuantity;
        logger.debug("Stock availability check for product {}: required={}, available={}, result={}", 
                productId, requiredQuantity, availableStock, isAvailable);
                
        return isAvailable;
    }
    
    /**
     * Generate low stock alert notification
     * 
     * @param productId The product identifier
     */
    public void generateLowStockAlert(Long productId) {
        logger.info("Generating low stock alert for product {}", productId);
        
        Inventory inventory = getInventoryForProduct(productId);
        
        try {
            // FIXME: Need to implement proper alert priority calculation based on product category and demand
            String alertMessage = String.format("Low stock alert for product %d - Current level: %d", 
                    productId, inventory.getQuantityAvailable());
                    
            // TODO: Add support for different notification channels based on alert priority
            notificationProcessor.sendInventoryAlert(inventory, alertMessage);
            
            logger.debug("Low stock alert sent for product {}", productId);
        } catch (Exception e) {
            logger.error("Failed to send low stock alert for product {}: {}", productId, e.getMessage(), e);
            // Continue execution despite notification failure
        }
    }
    
    /**
     * Helper method to get inventory record for a product
     * 
     * @param productId The product identifier
     * @return The inventory record
     * @throws NoSuchElementException if the product inventory doesn't exist
     */
    /**
     * Get all inventory items in the system
     * 
     * @return List of all inventory items
     */
    public java.util.List<Inventory> getAllInventory() {
        logger.debug("Fetching all inventory records");
        return inventoryRepository.findAll();
    }
    
    /**
     * Get inventory by product ID
     * 
     * @param productId The product identifier
     * @return The inventory for the specified product
     * @throws NoSuchElementException if the product inventory doesn't exist
     */
    public Inventory getInventoryByProductId(Long productId) {
        logger.debug("Fetching inventory for product ID {}", productId);
        return getInventoryForProduct(productId);
    }
    
    /**
     * Allocate inventory for an order
     * 
     * @param order The order to allocate inventory for
     * @return true if allocation was successful, false otherwise
     */
    @Transactional
    public boolean allocateInventoryForOrder(com.gradlemedium201.datamodel.entity.Order order) {
        if (order == null || order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            logger.warn("Cannot allocate inventory for empty order");
            return false;
        }
        
        logger.info("Allocating inventory for order ID: {}", order.getId());
        
        boolean allAllocated = true;
        
        // Try to reserve inventory for all items
        for (com.gradlemedium201.datamodel.entity.OrderItem item : order.getOrderItems()) {
            Long productId = item.getProduct().getId();
            int quantity = item.getQuantity();
            
            try {
                boolean reserved = reserveStock(productId, quantity);
                if (!reserved) {
                    logger.warn("Failed to reserve {} units of product {} for order {}", 
                            quantity, productId, order.getId());
                    allAllocated = false;
                    break;
                }
            } catch (Exception e) {
                logger.error("Error reserving inventory for product {}: {}", 
                        productId, e.getMessage(), e);
                allAllocated = false;
                break;
            }
        }
        
        // If any allocation failed, release all reservations
        if (!allAllocated) {
            releaseAllocatedInventory(order);
        }
        
        return allAllocated;
    }
    
    /**
     * Release inventory allocated for an order
     * 
     * @param order The order to release inventory for
     */
    @Transactional
    public void releaseAllocatedInventory(com.gradlemedium201.datamodel.entity.Order order) {
        if (order == null || order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            logger.warn("No inventory to release for empty order");
            return;
        }
        
        logger.info("Releasing allocated inventory for order ID: {}", order.getId());
        
        // Release inventory for all items in the order
        for (com.gradlemedium201.datamodel.entity.OrderItem item : order.getOrderItems()) {
            try {
                releaseReservedStock(item.getProduct().getId(), item.getQuantity());
            } catch (Exception e) {
                logger.error("Error releasing inventory for product {}: {}", 
                        item.getProduct().getId(), e.getMessage(), e);
                // Continue with other items even if one fails
            }
        }
    }
    /**
     * Find inventory items with stock levels below the specified threshold
     * 
     * @param threshold The threshold below which to find items
     * @return List of inventory items with stock below the threshold
     */
    public java.util.List<Inventory> findLowStockItems(int threshold) {
        logger.debug("Finding inventory items with stock below threshold: {}", threshold);
        return inventoryRepository.findLowStockItems(threshold);
    }
    
    /**
     * Find inventory items that are completely out of stock
     * 
     * @return List of inventory items with zero stock
     */
    public java.util.List<Inventory> findOutOfStockItems() {
        logger.debug("Finding inventory items that are out of stock");
        return inventoryRepository.findOutOfStockItems();
    }
    
    /**
     * Confirm inventory consumption for an order that has been fulfilled.
     * This moves inventory from "reserved" to "consumed" state.
     * 
     * @param order The order that has been fulfilled
     */
    @Transactional
    public void confirmInventoryConsumption(com.gradlemedium201.datamodel.entity.Order order) {
        if (order == null || order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            logger.warn("Cannot confirm inventory consumption for empty order");
            return;
        }
        
        logger.info("Confirming inventory consumption for order ID: {}", order.getId());
        
        // Process each order item
        for (com.gradlemedium201.datamodel.entity.OrderItem item : order.getOrderItems()) {
            Long productId = item.getProduct().getId();
            int quantity = item.getQuantity();
            
            try {
                Inventory inventory = getInventoryForProduct(productId);
                
                // Reduce reserved quantity (inventory was already removed from available during reservation)
                int reservedStock = inventory.getQuantityReserved();
                
                if (reservedStock < quantity) {
                    logger.warn("Reserved stock less than consumption amount for product {}: reserved={}, consumption={}",
                            productId, reservedStock, quantity);
                    // Continue processing but log the inconsistency
                }
                
                // Update reserved quantity (capped at 0)
                inventory.setQuantityReserved(Math.max(0, reservedStock - quantity));
                
                // Record the consumption in inventory history
                // In a real system, we might also track this in a separate table
                inventoryRepository.save(inventory);
                
                logger.info("Confirmed consumption of {} units for product {}", quantity, productId);
            } catch (Exception e) {
                logger.error("Error confirming inventory consumption for product {}: {}",
                        productId, e.getMessage(), e);
                // Continue with other items even if one fails
            }
        }
    }
    
    private Inventory getInventoryForProduct(Long productId) {
        Optional<Inventory> inventoryOpt = inventoryRepository.findByProductId(productId);
        
        if (!inventoryOpt.isPresent()) {
            logger.error("No inventory record found for product ID {}", productId);
            throw new NoSuchElementException("Inventory not found for product: " + productId);
        }
        
        return inventoryOpt.get();
    }
}