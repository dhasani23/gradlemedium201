package com.gradlemedium201.businesslogic.service;

import com.gradlemedium201.businesslogic.repository.CategoryRepository;
import com.gradlemedium201.datamodel.entity.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for product category management including category hierarchy, 
 * category assignment, and category filtering.
 * 
 * This class provides business logic for managing product categories within the e-commerce platform.
 */
@Service
public class CategoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);
    
    private final CategoryRepository categoryRepository;
    
    /**
     * Constructor for dependency injection
     * 
     * @param categoryRepository Repository for category data
     */
    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }
    
    /**
     * Creates a new product category.
     * 
     * @param categoryData The category data to create
     * @return The created category with its generated ID
     */
    @Transactional
    public Category createCategory(Category categoryData) {
        logger.info("Creating new category: {}", categoryData.getName());
        
        // Validate the parent category if provided
        if (categoryData.getParentCategory() != null && categoryData.getParentCategory().getId() != null) {
            Optional<Category> parentCategory = categoryRepository.findById(categoryData.getParentCategory().getId());
            if (!parentCategory.isPresent()) {
                logger.error("Parent category with ID {} not found", categoryData.getParentCategory().getId());
                throw new IllegalArgumentException("Parent category not found");
            }
            
            // Set the actual parent category entity
            categoryData.setParentCategory(parentCategory.get());
        }
        
        // Set default values if not provided
        if (categoryData.getSortOrder() == null) {
            categoryData.setSortOrder(1000); // Default to a high sort order
        }
        
        if (categoryData.isActive() == false) {
            categoryData.setActive(true); // Default to active
        }
        
        return categoryRepository.save(categoryData);
    }
    
    /**
     * Updates an existing category.
     * 
     * @param categoryId The ID of the category to update
     * @param updatedData The updated category data
     * @return The updated category
     * @throws IllegalArgumentException if the category is not found
     */
    @Transactional
    public Category updateCategory(Long categoryId, Category updatedData) {
        logger.info("Updating category with ID: {}", categoryId);
        
        Category existingCategory = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new IllegalArgumentException("Category not found with ID: " + categoryId));
        
        // Update fields
        existingCategory.setName(updatedData.getName());
        existingCategory.setDescription(updatedData.getDescription());
        existingCategory.setSortOrder(updatedData.getSortOrder());
        existingCategory.setActive(updatedData.isActive());
        
        // Handle parent category update if provided
        if (updatedData.getParentCategory() != null) {
            // Prevent circular reference
            if (updatedData.getParentCategory().getId() != null && 
                updatedData.getParentCategory().getId().equals(categoryId)) {
                logger.error("Cannot set category as its own parent");
                throw new IllegalArgumentException("Category cannot be its own parent");
            }
            
            // Check if the parent category exists
            if (updatedData.getParentCategory().getId() != null) {
                Category parentCategory = categoryRepository.findById(updatedData.getParentCategory().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Parent category not found"));
                
                // FIXME: Need to check for circular references in the hierarchy
                existingCategory.setParentCategory(parentCategory);
            } else {
                // Set as a root category
                existingCategory.setParentCategory(null);
            }
        }
        
        return categoryRepository.save(existingCategory);
    }
    
    /**
     * Gets the category hierarchy starting from a given parent category.
     * 
     * @param parentCategoryId The ID of the parent category (null for top-level hierarchy)
     * @return List of categories in the hierarchy
     */
    @Transactional(readOnly = true)
    public List<Category> getCategoryHierarchy(Long parentCategoryId) {
        logger.info("Getting category hierarchy for parent ID: {}", parentCategoryId);
        
        // If null, return top-level categories
        if (parentCategoryId == null) {
            return getTopLevelCategories();
        }
        
        // Verify the parent category exists
        Optional<Category> parentCategory = categoryRepository.findById(parentCategoryId);
        if (!parentCategory.isPresent()) {
            logger.warn("Parent category with ID {} not found", parentCategoryId);
            return Collections.emptyList();
        }
        
        try {
            // Get all descendants using recursive query
            List<Category> descendants = categoryRepository.findAllDescendants(parentCategoryId);
            
            // Add the parent category at the beginning
            List<Category> hierarchy = new ArrayList<>();
            hierarchy.add(parentCategory.get());
            hierarchy.addAll(descendants);
            
            return hierarchy;
        } catch (Exception e) {
            // If the database doesn't support recursive queries, fall back to manual traversal
            logger.warn("Recursive query failed, using manual traversal: {}", e.getMessage());
            return getHierarchyManually(parentCategoryId);
        }
    }
    
    /**
     * Manual implementation of hierarchy traversal for databases that don't support recursive queries.
     * 
     * @param parentCategoryId The parent category ID
     * @return The category hierarchy
     */
    private List<Category> getHierarchyManually(Long parentCategoryId) {
        List<Category> result = new ArrayList<>();
        
        // Get the parent category
        Category parentCategory = categoryRepository.findById(parentCategoryId).orElse(null);
        if (parentCategory != null) {
            result.add(parentCategory);
            addChildCategories(parentCategory, result);
        }
        
        return result;
    }
    
    /**
     * Recursively adds child categories to the result list.
     * 
     * @param parent The parent category
     * @param result The list to add categories to
     */
    private void addChildCategories(Category parent, List<Category> result) {
        List<Category> children = categoryRepository.findByParentCategory(parent);
        for (Category child : children) {
            result.add(child);
            addChildCategories(child, result);
        }
    }
    
    /**
     * Assigns a product to a category.
     * 
     * @param productId The ID of the product
     * @param categoryId The ID of the category
     */
    @Transactional
    public void assignProductToCategory(Long productId, Long categoryId) {
        logger.info("Assigning product ID {} to category ID {}", productId, categoryId);
        
        // TODO: Implement this method
        // This would typically involve:
        // 1. Finding the product by ID
        // 2. Finding the category by ID
        // 3. Setting the product's category
        // 4. Saving the product
        
        logger.warn("Product assignment implemented in ProductService - this method delegates");
        throw new UnsupportedOperationException("Product assignment should be handled by ProductService");
    }
    
    /**
     * Gets all top-level categories (categories without a parent).
     * 
     * @return List of top-level categories
     */
    @Transactional(readOnly = true)
    public List<Category> getTopLevelCategories() {
        logger.info("Getting all top-level categories");
        
        // Get active top-level categories sorted by their sort order
        List<Category> categories = categoryRepository.findByParentCategoryIsNull();
        
        // Filter for active categories and sort by sortOrder
        return categories.stream()
            .filter(Category::isActive)
            .sorted((c1, c2) -> {
                // Handle null sort orders
                Integer sortOrder1 = c1.getSortOrder() == null ? Integer.MAX_VALUE : c1.getSortOrder();
                Integer sortOrder2 = c2.getSortOrder() == null ? Integer.MAX_VALUE : c2.getSortOrder();
                return sortOrder1.compareTo(sortOrder2);
            })
            .collect(Collectors.toList());
    }
    
    /**
     * Gets a category by its ID.
     * 
     * @param categoryId The ID of the category
     * @return The category if found, or null if not found
     */
    @Transactional(readOnly = true)
    public Category getCategoryById(Long categoryId) {
        logger.info("Getting category by ID: {}", categoryId);
        return categoryRepository.findById(categoryId).orElse(null);
    }
    
    /**
     * Gets active categories by name (partial match, case-insensitive).
     * 
     * @param name The category name to search for
     * @return List of matching categories
     */
    @Transactional(readOnly = true)
    public List<Category> searchCategoriesByName(String name) {
        logger.info("Searching categories by name: {}", name);
        
        if (name == null || name.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Category> categories = categoryRepository.findByNameContainingIgnoreCase(name.trim());
        
        // Filter for active categories
        return categories.stream()
            .filter(Category::isActive)
            .collect(Collectors.toList());
    }
}