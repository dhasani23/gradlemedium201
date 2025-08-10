package com.gradlemedium201.datamodel.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.gradlemedium201.datamodel.entity.Inventory;
import com.gradlemedium201.datamodel.entity.Product;

/**
 * Spring Data JPA repository interface for Inventory entity operations with stock level monitoring.
 * Provides methods to query inventory based on stock levels, product status, and reorder thresholds.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    /**
     * Finds inventory record for a specific product.
     * 
     * @param product the product to find inventory for
     * @return Optional containing inventory if found, empty otherwise
     */
    Optional<Inventory> findByProduct(Product product);
    
    /**
     * Finds inventory record for a specific product ID.
     * 
     * @param productId the ID of the product to find inventory for
     * @return Optional containing inventory if found, empty otherwise
     */
    @Query("SELECT i FROM Inventory i WHERE i.product.id = :productId")
    Optional<Inventory> findByProductId(Long productId);
    
    /**
     * Finds inventory with stock levels less than or equal to the specified quantity.
     * Useful for identifying products with low inventory.
     * 
     * @param quantity the threshold quantity
     * @return list of inventory items with stock levels below or at threshold
     */
    List<Inventory> findByQuantityOnHandLessThanEqual(Integer quantity);
    
    /**
     * Finds inventory records where the quantity on hand is less than or equal to
     * their respective reorder levels, indicating items that need to be reordered.
     * 
     * @return list of inventory items needing reorder
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand <= i.reorderLevel")
    List<Inventory> findByQuantityOnHandLessThanReorderLevel();
    
    /**
     * Finds inventory records for products that are currently active.
     * Useful for showing only available products in stock reports.
     * 
     * @return list of inventory items for active products
     */
    @Query("SELECT i FROM Inventory i WHERE i.product.active = true")
    List<Inventory> findByProductActiveTrue();
    
    /**
     * Finds inventory records where the available quantity (quantity on hand minus reserved)
     * is below the specified threshold.
     * 
     * @param threshold the available quantity threshold
     * @return list of inventory items with available quantity below threshold
     */
    @Query("SELECT i FROM Inventory i WHERE (i.quantityOnHand - i.reservedQuantity) <= :threshold")
    List<Inventory> findByAvailableQuantityLessThanEqual(Integer threshold);
    
    /**
     * Finds inventory records for products in a specific category.
     * 
     * @param categoryId the category ID
     * @return list of inventory items for products in the category
     */
    @Query("SELECT i FROM Inventory i WHERE i.product.category.id = :categoryId")
    List<Inventory> findByProductCategoryId(Long categoryId);
    
    /**
     * Finds inventory records that have been updated since the specified date.
     * Useful for inventory change auditing and synchronization with external systems.
     * 
     * TODO: Implement date parameter handling for inventory updates tracking
     */
    
    /**
     * FIXME: Add method for automatic inventory adjustment based on sales orders
     * This should coordinate with order processing to ensure inventory is correctly
     * adjusted when orders are placed, canceled, or returned.
     */
}