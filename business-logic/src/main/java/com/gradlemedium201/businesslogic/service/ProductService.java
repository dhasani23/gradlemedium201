package com.gradlemedium201.businesslogic.service;

import com.gradlemedium201.businesslogic.repository.ProductRepository;
import com.gradlemedium201.businesslogic.validator.ProductValidator;
import com.gradlemedium201.datamodel.entity.Product;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service class for product catalog management including product creation, 
 * updates, search, categorization, and pricing operations.
 */
@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final ProductValidator productValidator;
    private final CategoryService categoryService;

    /**
     * Constructor for ProductService with required dependencies
     * 
     * @param productRepository Repository for product data access operations
     * @param productValidator Validator for product data validation
     * @param categoryService Service for product category management
     */
    @Autowired
    public ProductService(ProductRepository productRepository, 
                         ProductValidator productValidator,
                         CategoryService categoryService) {
        this.productRepository = productRepository;
        this.productValidator = productValidator;
        this.categoryService = categoryService;
    }

    /**
     * Create a new product with validation
     * 
     * @param productData The product data to be created
     * @return The newly created product
     * @throws IllegalArgumentException if product data is invalid
     */
    @Transactional
    public Product createProduct(Product productData) {
        logger.info("Creating new product: {}", productData.getName());
        
        // Validate product data
        if (!productValidator.validateProductData(productData)) {
            logger.error("Invalid product data: {}", productData.getName());
            throw new IllegalArgumentException("Invalid product data");
        }
        
        // Validate product name uniqueness
        if (!productValidator.validateProductName(productData.getName())) {
            logger.error("Product name already exists: {}", productData.getName());
            throw new IllegalArgumentException("Product name already exists");
        }
        
        // Validate product SKU
        if (!productValidator.validateProductSKU(productData.getSku())) {
            logger.error("Invalid or duplicate SKU: {}", productData.getSku());
            throw new IllegalArgumentException("Invalid or duplicate SKU");
        }
        
        // Validate pricing
        if (!productValidator.validatePricing(productData.getPrice())) {
            logger.error("Invalid product pricing: {}", productData.getPrice());
            throw new IllegalArgumentException("Invalid product pricing");
        }
        
        // Validate category if provided
        if (productData.getCategory() != null && productData.getCategory().getId() != null) {
            if (!productValidator.validateCategory(productData.getCategory().getId())) {
                logger.error("Invalid product category: {}", productData.getCategory().getId());
                throw new IllegalArgumentException("Invalid product category");
            }
        }
        
        // Set default values for new product
        productData.setActive(true);
        
        // Save and return the new product
        Product savedProduct = productRepository.save(productData);
        logger.info("Product created successfully with ID: {}", savedProduct.getId());
        return savedProduct;
    }

    /**
     * Update existing product information
     * 
     * @param productId ID of the product to update
     * @param updatedData Updated product data
     * @return The updated product
     * @throws IllegalArgumentException if product not found or data is invalid
     */
    @Transactional
    public Product updateProduct(Long productId, Product updatedData) {
        logger.info("Updating product with ID: {}", productId);
        
        // Find existing product
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> {
                    logger.error("Product not found with ID: {}", productId);
                    return new IllegalArgumentException("Product not found with ID: " + productId);
                });
        
        // Validate product data
        if (!productValidator.validateProductData(updatedData)) {
            logger.error("Invalid product data for update");
            throw new IllegalArgumentException("Invalid product data for update");
        }
        
        // Update fields
        if (StringUtils.hasText(updatedData.getName()) && 
                !existingProduct.getName().equals(updatedData.getName())) {
            // Validate name uniqueness only if it's changing
            if (!productValidator.validateProductName(updatedData.getName())) {
                logger.error("Updated product name already exists: {}", updatedData.getName());
                throw new IllegalArgumentException("Product name already exists");
            }
            existingProduct.setName(updatedData.getName());
        }
        
        if (StringUtils.hasText(updatedData.getDescription())) {
            existingProduct.setDescription(updatedData.getDescription());
        }
        
        if (updatedData.getPrice() != null) {
            if (!productValidator.validatePricing(updatedData.getPrice())) {
                logger.error("Invalid product pricing in update: {}", updatedData.getPrice());
                throw new IllegalArgumentException("Invalid product pricing");
            }
            existingProduct.setPrice(updatedData.getPrice());
        }
        
        if (StringUtils.hasText(updatedData.getSku()) && 
                !existingProduct.getSku().equals(updatedData.getSku())) {
            // Validate SKU uniqueness only if it's changing
            if (!productValidator.validateProductSKU(updatedData.getSku())) {
                logger.error("Invalid or duplicate SKU in update: {}", updatedData.getSku());
                throw new IllegalArgumentException("Invalid or duplicate SKU");
            }
            existingProduct.setSku(updatedData.getSku());
        }
        
        if (updatedData.getCategory() != null && updatedData.getCategory().getId() != null) {
            if (!productValidator.validateCategory(updatedData.getCategory().getId())) {
                logger.error("Invalid category in update: {}", updatedData.getCategory().getId());
                throw new IllegalArgumentException("Invalid category");
            }
            existingProduct.setCategory(updatedData.getCategory());
        }
        
        if (StringUtils.hasText(updatedData.getBrand())) {
            existingProduct.setBrand(updatedData.getBrand());
        }
        
        if (updatedData.getWeight() != null) {
            existingProduct.setWeight(updatedData.getWeight());
        }
        
        if (StringUtils.hasText(updatedData.getDimensions())) {
            existingProduct.setDimensions(updatedData.getDimensions());
        }
        
        // Save and return the updated product
        Product savedProduct = productRepository.save(existingProduct);
        logger.info("Product updated successfully: {}", savedProduct.getId());
        return savedProduct;
    }

    /**
     * Search products by criteria
     * 
     * @param searchCriteria Text to search for in product names and descriptions
     * @return List of matching products
     */
    @Transactional(readOnly = true)
    public List<Product> searchProducts(String searchCriteria) {
        logger.info("Searching for products with criteria: {}", searchCriteria);
        
        if (!StringUtils.hasText(searchCriteria)) {
            logger.debug("Empty search criteria, returning empty list");
            return Collections.emptyList();
        }
        
        // Search products by name containing the search criteria
        List<Product> products = productRepository.searchByNameContaining(searchCriteria);
        logger.debug("Found {} products matching search criteria", products.size());
        return products;
    }

    /**
     * Get products by category
     * 
     * @param categoryId ID of the category
     * @return List of products in the category
     */
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(Long categoryId) {
        logger.info("Getting products for category ID: {}", categoryId);
        
        if (categoryId == null) {
            logger.error("Category ID cannot be null");
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        
        // Get all products in the specified category
        List<Product> products = productRepository.findByCategory(categoryId);
        logger.debug("Found {} products in category {}", products.size(), categoryId);
        return products;
    }

    /**
     * Update product pricing
     * 
     * @param productId ID of the product to update
     * @param newPrice New product price
     * @throws IllegalArgumentException if product not found or price is invalid
     */
    @Transactional
    public void updateProductPricing(Long productId, BigDecimal newPrice) {
        logger.info("Updating pricing for product ID {}: {}", productId, newPrice);
        
        if (productId == null) {
            logger.error("Product ID cannot be null");
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        if (newPrice == null) {
            logger.error("New price cannot be null");
            throw new IllegalArgumentException("New price cannot be null");
        }
        
        // Validate pricing
        if (!productValidator.validatePricing(newPrice)) {
            logger.error("Invalid product pricing: {}", newPrice);
            throw new IllegalArgumentException("Invalid product pricing");
        }
        
        // Find existing product
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> {
                    logger.error("Product not found with ID: {}", productId);
                    return new IllegalArgumentException("Product not found with ID: " + productId);
                });
        
        // Update price and save
        existingProduct.setPrice(newPrice);
        productRepository.save(existingProduct);
        logger.info("Product pricing updated successfully for ID: {}", productId);
    }
    
    /**
     * Get product by ID
     * 
     * @param productId ID of the product
     * @return The product if found, otherwise empty Optional
     */
    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long productId) {
        logger.debug("Getting product by ID: {}", productId);
        return productRepository.findById(productId);
    }
    
    /**
     * Get all active products
     * 
     * @return List of all active products
     */
    @Transactional(readOnly = true)
    public List<Product> getAllActiveProducts() {
        logger.debug("Getting all active products");
        return productRepository.findActiveProducts();
    }
    
    /**
     * Deactivate a product
     * 
     * @param productId ID of the product to deactivate
     * @throws IllegalArgumentException if product not found
     */
    @Transactional
    public void deactivateProduct(Long productId) {
        logger.info("Deactivating product with ID: {}", productId);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> {
                    logger.error("Product not found with ID: {}", productId);
                    return new IllegalArgumentException("Product not found with ID: " + productId);
                });
        
        product.setActive(false);
        productRepository.save(product);
        logger.info("Product deactivated successfully: {}", productId);
    }
    
    /**
     * Get products by price range
     * 
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @return List of products within the price range
     */
    @Transactional(readOnly = true)
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        logger.debug("Getting products in price range: {} to {}", minPrice, maxPrice);
        
        // Validate inputs
        if (minPrice == null || maxPrice == null) {
            logger.error("Price range boundaries cannot be null");
            throw new IllegalArgumentException("Price range boundaries cannot be null");
        }
        
        if (minPrice.compareTo(BigDecimal.ZERO) < 0) {
            logger.error("Minimum price cannot be negative");
            throw new IllegalArgumentException("Minimum price cannot be negative");
        }
        
        if (maxPrice.compareTo(minPrice) < 0) {
            logger.error("Maximum price cannot be less than minimum price");
            throw new IllegalArgumentException("Maximum price cannot be less than minimum price");
        }
        
        return productRepository.findByPriceRange(minPrice, maxPrice);
    }
    
    // FIXME: Add method for bulk price updates based on category or brand
    
    // TODO: Implement featured product management
    
    // TODO: Add product rating and review functionality
}