package com.gradlemedium201.businesslogic.repository;

import com.gradlemedium201.datamodel.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository interface for product data access operations with custom queries for catalog management.
 * 
 * This repository provides operations to find products by various criteria such as
 * category, price range, active status, and name search. It extends JpaRepository
 * to inherit standard CRUD operations.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    /**
     * Find products by category ID.
     * 
     * @param categoryId The ID of the category to search for
     * @return A list of products belonging to the specified category
     */
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId")
    List<Product> findByCategory(@Param("categoryId") Long categoryId);
    
    /**
     * Find products within a specified price range.
     * 
     * @param minPrice The minimum price (inclusive)
     * @param maxPrice The maximum price (inclusive)
     * @return A list of products with prices within the specified range
     */
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice ORDER BY p.price ASC")
    List<Product> findByPriceRange(
            @Param("minPrice") BigDecimal minPrice, 
            @Param("maxPrice") BigDecimal maxPrice);
    
    /**
     * Find all active products.
     * 
     * @return A list of all products with active status set to true
     */
    @Query("SELECT p FROM Product p WHERE p.active = true")
    List<Product> findActiveProducts();
    
    /**
     * Search products by name containing specific text (case-insensitive).
     * 
     * @param name The text to search for in product names
     * @return A list of products with names containing the specified text
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Product> searchByNameContaining(@Param("name") String name);
    
    // TODO: Add method to find featured products for homepage display
    
    // TODO: Add method to find products by multiple category IDs for advanced filtering
    
    // TODO: Add method to find recently added products for "New Arrivals" section
    
    // FIXME: Price range query needs performance optimization for large catalogs
}