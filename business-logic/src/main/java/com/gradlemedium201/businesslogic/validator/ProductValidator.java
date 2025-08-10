package com.gradlemedium201.businesslogic.validator;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.gradlemedium201.commonutils.validation.ValidationUtils;
import com.gradlemedium201.datamodel.entity.Product;

/**
 * Validator class for product data validation including pricing rules, 
 * category validation, and inventory constraints.
 * 
 * This class centralizes validation logic for all product-related
 * data operations to ensure consistent validation across the application.
 */
@Component
public class ProductValidator {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(ProductValidator.class);
    
    // Regular expression for validating product SKU format (alphanumeric with hyphens)
    private static final Pattern SKU_PATTERN = Pattern.compile("^[A-Za-z0-9-]{3,50}$");
    
    // Minimum product price allowed (in the default currency)
    private static final BigDecimal MIN_PRODUCT_PRICE = new BigDecimal("0.01");
    
    // Maximum product price allowed (in the default currency)
    private static final BigDecimal MAX_PRODUCT_PRICE = new BigDecimal("999999.99");
    
    // Minimum length for product name
    private static final int MIN_PRODUCT_NAME_LENGTH = 3;
    
    // Maximum length for product name
    private static final int MAX_PRODUCT_NAME_LENGTH = 100;
    
    @Autowired
    private ValidationUtils validationUtils;
    
    /**
     * Validates complete product data by running all validation checks.
     *
     * @param product The product to validate
     * @return true if the product passes all validations, false otherwise
     */
    public boolean validateProductData(Product product) {
        LOGGER.debug("Validating product data for product: {}", product);
        
        if (product == null) {
            LOGGER.error("Product validation failed: Product is null");
            return false;
        }
        
        // Run all validation methods and aggregate results
        boolean isValid = validateProductName(product.getName()) &&
                validatePricing(product.getPrice()) &&
                validateProductSKU(product.getSku()) &&
                validateCategory(product.getCategory() != null ? product.getCategory().getId() : null);
        
        if (!isValid) {
            LOGGER.warn("Product validation failed for product: {}", product);
        }
        
        return isValid;
    }
    
    /**
     * Validates product pricing rules including minimum/maximum price 
     * and valid numeric format.
     *
     * @param price The product price to validate
     * @return true if the price is valid, false otherwise
     */
    public boolean validatePricing(BigDecimal price) {
        if (price == null) {
            LOGGER.error("Product price validation failed: Price is null");
            return false;
        }
        
        // Check if price is within allowed range
        if (price.compareTo(MIN_PRODUCT_PRICE) < 0) {
            LOGGER.error("Product price validation failed: Price {} is below minimum allowed {}", 
                    price, MIN_PRODUCT_PRICE);
            return false;
        }
        
        if (price.compareTo(MAX_PRODUCT_PRICE) > 0) {
            LOGGER.error("Product price validation failed: Price {} exceeds maximum allowed {}", 
                    price, MAX_PRODUCT_PRICE);
            return false;
        }
        
        // Additional price validation logic could be added here
        // e.g., checking for specific price points based on product category
        
        return true;
    }
    
    /**
     * Validates product category assignment by checking if the category exists
     * and is valid for product assignment.
     *
     * @param categoryId The category ID to validate
     * @return true if the category is valid, false otherwise
     */
    public boolean validateCategory(Long categoryId) {
        // If category is null, it might be acceptable depending on business rules
        // Here we're assuming a category is required for all products
        if (categoryId == null) {
            LOGGER.error("Category validation failed: Category ID is null");
            return false;
        }
        
        // TODO: Add repository call to verify category exists in database
        // This would involve injecting CategoryRepository and checking if the ID exists
        
        // For now, just validate the ID is positive
        if (categoryId <= 0) {
            LOGGER.error("Category validation failed: Invalid category ID {}", categoryId);
            return false;
        }
        
        // FIXME: Add validation for category hierarchy and active status
        // Some categories might be container categories that shouldn't have products directly assigned
        
        return true;
    }
    
    /**
     * Validates product name uniqueness and format including length and content.
     *
     * @param name The product name to validate
     * @return true if the name is valid, false otherwise
     */
    public boolean validateProductName(String name) {
        if (StringUtils.isBlank(name)) {
            LOGGER.error("Product name validation failed: Name is blank");
            return false;
        }
        
        // Validate name length
        if (name.length() < MIN_PRODUCT_NAME_LENGTH || name.length() > MAX_PRODUCT_NAME_LENGTH) {
            LOGGER.error("Product name validation failed: Name length {} is outside allowed range {}-{}", 
                    name.length(), MIN_PRODUCT_NAME_LENGTH, MAX_PRODUCT_NAME_LENGTH);
            return false;
        }
        
        // Use common utility methods for additional validations
        if (!validationUtils.validateText(name)) {
            LOGGER.error("Product name validation failed: Name contains invalid characters");
            return false;
        }
        
        // TODO: Add check for product name uniqueness
        // This would require injecting ProductRepository and checking for existing products with the same name
        
        return true;
    }
    
    /**
     * Validates product SKU format and uniqueness.
     *
     * @param sku The product SKU to validate
     * @return true if the SKU is valid, false otherwise
     */
    public boolean validateProductSKU(String sku) {
        if (StringUtils.isBlank(sku)) {
            LOGGER.error("Product SKU validation failed: SKU is blank");
            return false;
        }
        
        // Validate SKU format using regex pattern
        if (!SKU_PATTERN.matcher(sku).matches()) {
            LOGGER.error("Product SKU validation failed: SKU does not match required format");
            return false;
        }
        
        // TODO: Add check for SKU uniqueness
        // This would require injecting ProductRepository and checking if the SKU already exists
        
        // Using common utilities for additional validations if needed
        if (!validationUtils.validateCode(sku)) {
            LOGGER.error("Product SKU validation failed: SKU contains invalid characters");
            return false;
        }
        
        return true;
    }
}