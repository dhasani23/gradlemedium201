package com.gradlemedium201.datamodel.repository;

import com.gradlemedium201.datamodel.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository interface for Category entity operations with hierarchical queries.
 * Provides methods for retrieving categories based on hierarchical relationships, 
 * active status, and name searching capabilities.
 *
 * @see com.gradlemedium201.datamodel.entity.Category
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * Finds all root categories (categories that have no parent).
     * These categories represent the top level of the category hierarchy.
     *
     * @return list of root categories
     */
    List<Category> findByParentCategoryIsNull();
    
    /**
     * Finds all child categories of a specific parent category.
     * This method allows for traversing down the category hierarchy.
     *
     * @param parentCategory the parent category for which to find children
     * @return list of child categories belonging to the specified parent
     */
    List<Category> findByParentCategory(Category parentCategory);
    
    /**
     * Finds all categories that are marked as active.
     * Inactive categories are typically hidden from end-users in the application.
     *
     * @return list of active categories
     */
    List<Category> findByActiveTrue();
    
    /**
     * Finds categories that contain the specified text in their name, case insensitive.
     * This method is useful for implementing search functionality.
     *
     * @param name the text to search for in category names
     * @return list of categories whose names contain the specified text
     */
    List<Category> findByNameContainingIgnoreCase(String name);
    
    /**
     * Finds all active categories ordered by their sort order.
     * This method is typically used for displaying categories in a specific sequence.
     * 
     * @return list of active categories ordered by sortOrder field (ascending)
     */
    List<Category> findByActiveTrueOrderBySortOrder();
    
    // TODO: Add method to find categories by multiple criteria including name, active status and parent
    
    // FIXME: Consider adding a method to find all categories in a specific branch of the hierarchy
}