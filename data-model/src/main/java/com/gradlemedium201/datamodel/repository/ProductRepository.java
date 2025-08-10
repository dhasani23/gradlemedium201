package com.gradlemedium201.datamodel.repository;

import com.gradlemedium201.datamodel.entity.Category;
import com.gradlemedium201.datamodel.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository interface for Product entity operations with search and filtering capabilities.
 * Provides methods to query products by various attributes including category, name, price range, and status.
 * 
 * @author gradlemedium201
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    /**
     * Finds all products belonging to a specific category.
     * 
     * @param category The category to filter products by
     * @return A list of products in the specified category
     */
    List<Product> findByCategory(Category category);
    
    /**
     * Finds products whose names contain the specified text, case insensitive.
     * Useful for implementing product search functionality.
     * 
     * @param name The search text to find in product names
     * @return A list of products matching the search criteria
     */
    List<Product> findByNameContainingIgnoreCase(String name);
    
    /**
     * Finds products with prices within the specified range (inclusive).
     * 
     * @param minPrice The minimum price threshold
     * @param maxPrice The maximum price threshold
     * @return A list of products within the price range
     */
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Finds all products that are currently active in the system.
     * 
     * @return A list of active products
     */
    List<Product> findByActiveTrue();
    
    /**
     * Finds all products marked as featured for promotional purposes.
     * Featured products may be displayed prominently in the UI.
     * 
     * @return A list of featured products
     */
    List<Product> findByFeaturedTrue();
    
    /**
     * Finds a specific product by its unique SKU (Stock Keeping Unit) identifier.
     * 
     * @param sku The product SKU to search for
     * @return An Optional containing the product if found, or empty if not found
     * 
     * TODO: Consider adding an index on the SKU column for improved performance
     */
    Optional<Product> findBySku(String sku);
    
    // FIXME: Add method to query products by brand once the brand search feature is implemented
}