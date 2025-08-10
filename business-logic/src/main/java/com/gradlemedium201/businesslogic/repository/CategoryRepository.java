package com.gradlemedium201.businesslogic.repository;

import com.gradlemedium201.datamodel.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for category data access operations with hierarchical category queries.
 * Provides methods for navigating and retrieving category hierarchies, searching by names,
 * and filtering active categories.
 * 
 * @see com.gradlemedium201.datamodel.entity.Category
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Finds all categories that have the specified category as their parent.
     * Used for retrieving subcategories within a hierarchical category structure.
     * 
     * @param parentId The ID of the parent category
     * @return List of child categories
     */
    List<Category> findByParentCategoryId(Long parentId);
    
    /**
     * Finds all top-level categories (categories with no parent).
     * These categories form the root of the category hierarchy.
     * 
     * @return List of top-level categories
     */
    @Query("SELECT c FROM Category c WHERE c.parentCategory IS NULL")
    List<Category> findTopLevelCategories();
    
    /**
     * Searches for categories whose names contain the specified text.
     * Case-insensitive search is performed using LIKE operator.
     * 
     * @param name The text to search for in category names
     * @return List of matching categories
     */
    List<Category> findByNameContaining(String name);
    
    /**
     * Finds all active categories.
     * Active categories are those with the 'active' flag set to true.
     * 
     * @return List of active categories
     */
    @Query("SELECT c FROM Category c WHERE c.active = true")
    List<Category> findActiveCategories();
    
    /**
     * Finds all categories that have the specified category as their parent.
     * Used for retrieving direct child categories.
     * 
     * @param parent The parent category entity
     * @return List of child categories
     */
    List<Category> findByParentCategory(Category parent);
    
    /**
     * Finds all top-level categories (categories with no parent).
     * Alternative method using method naming convention instead of @Query.
     * 
     * @return List of categories with null parent
     */
    List<Category> findByParentCategoryIsNull();
    
    /**
     * Searches for categories whose names contain the specified text, case insensitive.
     * 
     * @param name The text to search for in category names
     * @return List of matching categories
     */
    List<Category> findByNameContainingIgnoreCase(String name);
    // TODO: Add method for retrieving entire category hierarchy as a tree structure
    
    /**
     * Finds all descendant categories (direct and indirect children) of a given category.
     * Uses a recursive query to traverse the entire hierarchy below the specified category.
     *
     * @param parentId The ID of the parent category
     * @return List of all descendant categories
     */
    @Query(value = "WITH RECURSIVE category_tree AS (" +
                  " SELECT * FROM categories WHERE id = :parentId" +
                  " UNION ALL" +
                  " SELECT c.* FROM categories c" +
                  " JOIN category_tree ct ON c.parent_category_id = ct.id" +
                  ")" +
                  "SELECT * FROM category_tree WHERE id != :parentId", 
           nativeQuery = true)
    List<Category> findAllDescendants(@Param("parentId") Long parentId);
    
    /**
     * Counts the number of direct child categories for a given parent category.
     * 
     * @param parentId The ID of the parent category
     * @return The count of direct child categories
     */
    long countByParentCategoryId(Long parentId);
    
    /**
     * Finds all active categories under a specific parent category.
     * Combines parent filtering with active status filtering.
     * 
     * @param parentId The ID of the parent category
     * @return List of active child categories
     */
    @Query("SELECT c FROM Category c WHERE c.parentCategory.id = :parentId AND c.active = true")
    List<Category> findActiveChildCategories(@Param("parentId") Long parentId);
}