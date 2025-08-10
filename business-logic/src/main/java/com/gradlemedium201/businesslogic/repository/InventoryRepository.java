package com.gradlemedium201.businesslogic.repository;

import com.gradlemedium201.datamodel.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for inventory data access operations with stock level queries.
 *
 * This repository provides operations to query inventory items based on stock levels
 * and product information. It extends JpaRepository to inherit standard CRUD operations
 * and adds custom methods for inventory management needs.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    
    /**
     * Find inventory by product ID.
     * 
     * @param productId The ID of the product to find inventory for
     * @return Optional containing the inventory record for the specified product, or empty if not found
     */
    @Query("SELECT i FROM Inventory i WHERE i.product.id = :productId")
    Optional<Inventory> findByProductId(@Param("productId") Long productId);
    
    /**
     * Find items with stock below specified threshold.
     * This is useful for identifying products that need to be restocked soon.
     * 
     * @param threshold The minimum acceptable stock level
     * @return A list of inventory items with stock below the threshold
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand <= :threshold ORDER BY i.quantityOnHand ASC")
    List<Inventory> findLowStockItems(@Param("threshold") int threshold);
    
    /**
     * Find items that are out of stock (quantity on hand is zero).
     * 
     * @return A list of inventory items that are currently out of stock
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand = 0")
    List<Inventory> findOutOfStockItems();
    
    /**
     * Update stock quantity for a product.
     * 
     * @param productId The ID of the product to update
     * @param quantity The new stock quantity
     */
    @Modifying
    @Transactional
    @Query("UPDATE Inventory i SET i.quantityOnHand = :quantity, i.updatedDate = CURRENT_TIMESTAMP WHERE i.product.id = :productId")
    void updateStockQuantity(@Param("productId") Long productId, @Param("quantity") int quantity);
    
    /**
     * Find items where available quantity (quantityOnHand - reservedQuantity) is below the reorder level.
     * This helps identify products that need to be reordered based on business rules.
     * 
     * @return A list of inventory items that need to be reordered
     */
    @Query("SELECT i FROM Inventory i WHERE (i.quantityOnHand - i.reservedQuantity) < i.reorderLevel ORDER BY i.reorderLevel DESC")
    List<Inventory> findItemsNeedingReorder();
    
    /**
     * Find items with excessive inventory (above maximum desired quantity).
     * 
     * @return A list of inventory items with stock levels above their maximum quantities
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand > i.maxQuantity")
    List<Inventory> findExcessiveStockItems();
    
    // TODO: Add method to track inventory changes over time for analytics
    
    // TODO: Add method to find items with no movement in the last X days
    
    // FIXME: updateStockQuantity method doesn't handle negative quantities properly
    
    // FIXME: Need to implement optimistic locking for concurrent inventory updates
}