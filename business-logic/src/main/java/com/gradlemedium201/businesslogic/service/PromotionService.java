package com.gradlemedium201.businesslogic.service;

import com.gradlemedium201.businesslogic.calculator.DiscountCalculator;
import com.gradlemedium201.businesslogic.model.PromotionWrapper;
import com.gradlemedium201.businesslogic.repository.PromotionRepository;
import com.gradlemedium201.datamodel.entity.Promotion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service class for promotion management including creating promotions, 
 * applying discounts, and tracking promotion usage.
 */
@Service
public class PromotionService {
    
    private static final Logger logger = LoggerFactory.getLogger(PromotionService.class);
    
    private final PromotionRepository promotionRepository;
    private final DiscountCalculator discountCalculator;
    
    // Track promotion usage in-memory cache (for performance optimization)
    // In a production environment, this could be replaced with a distributed cache
    private final Map<String, Integer> promotionUsageCounter = new HashMap<>();
    
    @Autowired
    public PromotionService(PromotionRepository promotionRepository, DiscountCalculator discountCalculator) {
        this.promotionRepository = promotionRepository;
        this.discountCalculator = discountCalculator;
    }
    
    /**
     * Creates a new promotion in the system
     * 
     * @param promotionData The promotion to create
     * @return The created promotion with generated ID
     */
    @Transactional
    public Promotion createPromotion(Promotion promotionData) {
        logger.debug("Creating new promotion: {}", promotionData.getPromotionCode());
        
        // Validate promotion data
        validateNewPromotion(promotionData);
        
        // Set default values if not provided
        if (promotionData.getStartDate() == null) {
            // Get current date as LocalDate and convert to LocalDateTime for compatibility
            promotionData.setStartDate(convertToDateTime(LocalDate.now()));
        }
        
        if (PromotionWrapper.getMaxUsage(promotionData) == null) {
            // Default to unlimited usage if not specified
            PromotionWrapper.setMaxUsage(promotionData, -1);
        }
        
        Promotion savedPromotion = promotionRepository.save(promotionData);
        logger.info("Created new promotion with ID: {}", savedPromotion.getId());
        return savedPromotion;
    }
    
    /**
     * Applies a promotion discount to the given order amount
     * 
     * @param promotionCode The promotion code to apply
     * @param orderAmount The original order amount
     * @return The discounted order amount after applying the promotion
     */
    @Transactional(readOnly = true)
    public BigDecimal applyPromotion(String promotionCode, BigDecimal orderAmount) {
        logger.debug("Applying promotion code: {} to order amount: {}", promotionCode, orderAmount);
        
        if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Order amount must be positive");
        }
        
        // Find promotion by code
        Promotion promotion = promotionRepository.findByPromotionCode(promotionCode);
        
        if (promotion == null) {
            logger.warn("Promotion code not found: {}", promotionCode);
            throw new IllegalArgumentException("Invalid promotion code: " + promotionCode);
        }
        
        // Check if promotion is active
        if (!isPromotionActive(promotion)) {
            logger.info("Promotion is not active: {}", promotionCode);
            throw new IllegalArgumentException("Promotion is not active: " + promotionCode);
        }
        
        // Apply discount calculation
        BigDecimal discountedAmount = discountCalculator.applyPromotionCode(orderAmount, promotionCode);
        logger.info("Applied promotion {}, original amount: {}, discounted amount: {}", 
                promotionCode, orderAmount, discountedAmount);
        
        return discountedAmount;
    }
    
    /**
     * Validates if a promotion code is valid and can be used by the customer
     * 
     * @param promotionCode The promotion code to validate
     * @param customerId The ID of the customer
     * @return true if promotion is valid for the customer, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean validatePromotionCode(String promotionCode, Long customerId) {
        logger.debug("Validating promotion code: {} for customer ID: {}", promotionCode, customerId);
        
        if (promotionCode == null || promotionCode.trim().isEmpty()) {
            return false;
        }
        
        // Find promotion by code
        Promotion promotion = promotionRepository.findByPromotionCode(promotionCode);
        
        if (promotion == null) {
            logger.info("Promotion code not found: {}", promotionCode);
            return false;
        }
        
        // Check if promotion is active
        if (!isPromotionActive(promotion)) {
            logger.info("Promotion is not active: {}", promotionCode);
            return false;
        }
        
        // Check if promotion has customer restrictions
        if (PromotionWrapper.getCustomerRestriction(promotion) != null && !PromotionWrapper.getCustomerRestriction(promotion).isEmpty()) {
            // FIXME: Implement customer restriction validation
            // This would check if the customer is allowed to use this promotion based on
            // customer groups, tiers, or other attributes
            logger.warn("Customer restriction validation not fully implemented");
        }
        
        // Check if customer has already used this promotion more than allowed
        // TODO: Replace in-memory counter with persistent tracking in a production environment
        int usageCount = getUsageCountForCustomer(promotionCode, customerId);
        if (PromotionWrapper.getMaxUsagePerCustomer(promotion) != null && 
                PromotionWrapper.getMaxUsagePerCustomer(promotion) > 0 && 
                usageCount >= PromotionWrapper.getMaxUsagePerCustomer(promotion)) {
            logger.info("Promotion usage limit reached for customer: {}", customerId);
            return false;
        }
        
        return true;
    }
    
    /**
     * Retrieves all currently active promotions
     * 
     * @return List of all active promotions
     */
    @Transactional(readOnly = true)
    public List<Promotion> getActivePromotions() {
        logger.debug("Retrieving active promotions");
        LocalDate currentDate = LocalDate.now();
        List<Promotion> activePromotions = promotionRepository.findActivePromotions(currentDate);
        logger.debug("Found {} active promotions", activePromotions.size());
        return activePromotions;
    }
    
    /**
     * Tracks the usage of a promotion by a customer
     * 
     * @param promotionId The ID of the promotion
     * @param customerId The ID of the customer
     */
    @Transactional
    public void trackPromotionUsage(Long promotionId, Long customerId) {
        logger.debug("Tracking promotion usage: promotionId={}, customerId={}", promotionId, customerId);
        
        Optional<Promotion> promotionOpt = promotionRepository.findById(promotionId);
        if (!promotionOpt.isPresent()) {
            logger.warn("Cannot track usage for non-existent promotion: {}", promotionId);
            throw new IllegalArgumentException("Invalid promotion ID: " + promotionId);
        }
        
        Promotion promotion = promotionOpt.get();
        
        // Update usage counter for promotion
        Integer currentUsage = PromotionWrapper.getCurrentUsage(promotion);
        if (currentUsage == null) {
            currentUsage = 0;
        }
        PromotionWrapper.setCurrentUsage(promotion, currentUsage + 1);
        
        // Update in-memory counter for customer-specific usage
        // In a production environment, this should be stored in the database
        String usageKey = promotion.getPromotionCode() + "-" + customerId;
        promotionUsageCounter.put(usageKey, getUsageCountForCustomer(promotion.getPromotionCode(), customerId) + 1);
        
        // Save updated promotion
        promotionRepository.save(promotion);
        
        logger.info("Tracked usage of promotion: {} for customer: {}", promotionId, customerId);
    }
    
    /**
     * Validates the new promotion data before creation
     * 
     * @param promotion The promotion to validate
     * @throws IllegalArgumentException if the promotion data is invalid
     */
    private void validateNewPromotion(Promotion promotion) {
        if (promotion == null) {
            throw new IllegalArgumentException("Promotion data cannot be null");
        }
        
        if (promotion.getPromotionCode() == null || promotion.getPromotionCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Promotion code is required");
        }
        
        // Check for duplicate promotion code
        Promotion existingPromotion = promotionRepository.findByPromotionCode(promotion.getPromotionCode());
        if (existingPromotion != null) {
            throw new IllegalArgumentException("Promotion code already exists: " + promotion.getPromotionCode());
        }
        
        if (PromotionWrapper.getDiscountType(promotion) == null) {
            throw new IllegalArgumentException("Discount type is required");
        }
        
        if (PromotionWrapper.getDiscountValue(promotion) == null || PromotionWrapper.getDiscountValue(promotion).compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Discount value must be positive");
        }
        
        // Validate date range
        if (promotion.getEndDate() != null && promotion.getStartDate() != null) {
            if (promotion.getEndDate().isBefore(promotion.getStartDate())) {
                throw new IllegalArgumentException("End date cannot be before start date");
            }
        }
        
        // For percentage discounts, ensure value is between 0 and 100
        if ("PERCENTAGE".equals(PromotionWrapper.getDiscountType(promotion)) &&
                (PromotionWrapper.getDiscountValue(promotion).compareTo(BigDecimal.ZERO) < 0 ||
                PromotionWrapper.getDiscountValue(promotion).compareTo(new BigDecimal("100")) > 0)) {
            throw new IllegalArgumentException("Percentage discount must be between 0 and 100");
        }
    }
    
    /**
     * Checks if a promotion is currently active based on its date range and usage limits
     * 
     * @param promotion The promotion to check
     * @return true if promotion is active, false otherwise
     */
    private boolean isPromotionActive(Promotion promotion) {
        // Check date range
        LocalDate currentDate = LocalDate.now();
        LocalDate promotionStartDate = convertToDate(promotion.getStartDate());
        
        if (promotionStartDate != null && currentDate.isBefore(promotionStartDate)) {
            return false;
        }
        
        LocalDate promotionEndDate = convertToDate(promotion.getEndDate());
        if (promotionEndDate != null && currentDate.isAfter(promotionEndDate)) {
            return false;
        }
        
        // Check if usage limit reached
        if (PromotionWrapper.getMaxUsage(promotion) != null && PromotionWrapper.getMaxUsage(promotion) > 0) {
            Integer currentUsage = PromotionWrapper.getCurrentUsage(promotion);
            if (currentUsage != null && currentUsage >= PromotionWrapper.getMaxUsage(promotion)) {
                return false;
            }
        }
        
        // Check active flag
        return PromotionWrapper.getActive(promotion) != null && PromotionWrapper.getActive(promotion);
    }
    
    /**
     * Gets the number of times a customer has used a specific promotion
     * 
     * @param promotionCode The promotion code
     * @param customerId The customer ID
     * @return The number of times the customer has used the promotion
     */
    private int getUsageCountForCustomer(String promotionCode, Long customerId) {
        String usageKey = promotionCode + "-" + customerId;
        return promotionUsageCounter.getOrDefault(usageKey, 0);
    }
    
    /**
     * Helper method to convert LocalDate to LocalDateTime for compatibility with entity
     * 
     * @param date The LocalDate to convert
     * @return A LocalDateTime representing the start of the given date
     */
    private LocalDateTime convertToDateTime(LocalDate date) {
        if (date == null) return null;
        return date.atStartOfDay();
    }
    
    /**
     * Helper method to convert LocalDateTime to LocalDate for comparison
     * 
     * @param dateTime The LocalDateTime to convert
     * @return A LocalDate representing the date part of the given datetime
     */
    private LocalDate convertToDate(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.toLocalDate();
    }
}