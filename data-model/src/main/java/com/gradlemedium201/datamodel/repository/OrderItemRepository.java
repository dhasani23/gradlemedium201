package com.gradlemedium201.datamodel.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gradlemedium201.datamodel.entity.OrderItem;
import com.gradlemedium201.datamodel.entity.Product;

/**
 * Spring Data JPA repository interface for OrderItem entity operations with order association queries.
 * 
 * This repository provides methods to find, filter, and aggregate order items based on various criteria
 * such as order ID and product associations.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    /**
     * Finds all order items associated with a specific order.
     * 
     * @param orderId the ID of the order
     * @return list of order items for the specified order
     */
    List<OrderItem> findByOrderId(Long orderId);
    
    /**
     * Finds all order items for a specific product.
     * This can be used to track product sales and popularity.
     * 
     * @param product the product entity to search for
     * @return list of order items containing the specified product
     */
    List<OrderItem> findByProduct(Product product);
    
    /**
     * Counts the number of order items for a specific product.
     * This is useful for measuring how many times a product has been ordered.
     * 
     * @param product the product entity to count for
     * @return the count of order items for the specified product
     */
    long countByProduct(Product product);
    
    /**
     * Sums the total quantity ordered for a specific product across all orders.
     * This helps in analyzing product demand and sales volume.
     * 
     * @param product the product entity to sum quantities for
     * @return the total quantity ordered for the specified product
     */
    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi WHERE oi.product = :product")
    Integer sumQuantityByProduct(@Param("product") Product product);
    
    /**
     * Finds all order items where the quantity exceeds the specified value.
     * Useful for identifying bulk orders.
     * 
     * @param quantity the minimum quantity threshold
     * @return list of order items with quantity greater than the specified value
     */
    List<OrderItem> findByQuantityGreaterThan(Integer quantity);
    
    /**
     * Finds order items with unit price greater than the specified value.
     * Helps in analyzing high-value order items.
     * 
     * @param minPrice the minimum unit price
     * @return list of order items with unit price greater than the specified value
     */
    @Query("SELECT oi FROM OrderItem oi WHERE oi.unitPrice > :minPrice")
    List<OrderItem> findByUnitPriceGreaterThan(@Param("minPrice") java.math.BigDecimal minPrice);
    
    /**
     * Finds order items with a discount applied.
     * Helps in tracking promotional effectiveness.
     * 
     * @return list of discounted order items
     */
    @Query("SELECT oi FROM OrderItem oi WHERE oi.discount > 0")
    List<OrderItem> findDiscountedItems();
    
    /**
     * Calculates the total value of all order items for a specific product.
     * This aggregates the total sales value for a product.
     * 
     * @param product the product to calculate total value for
     * @return the total value of sales for the specified product
     */
    @Query("SELECT SUM(oi.totalPrice) FROM OrderItem oi WHERE oi.product = :product")
    java.math.BigDecimal calculateTotalValueByProduct(@Param("product") Product product);
    
    // TODO: Add method to find order items by product category
    
    // FIXME: Consider performance optimization for high volume queries
}