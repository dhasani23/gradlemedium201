package com.gradlemedium201.businesslogic.model;

import com.gradlemedium201.datamodel.entity.Promotion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Wrapper class for Promotion entity to provide missing methods while
 * we wait for the entity to be updated.
 * 
 * This is a temporary solution to work around the missing methods in the Promotion entity.
 */
public class PromotionWrapper {
    
    private static final Map<Long, PromotionData> promotionDataMap = new HashMap<>();
    
    // Nested data class for storing promotion related fields not available in the entity
    private static class PromotionData {
        private Integer maxUsage;
        private Integer currentUsage;
        private String customerRestriction;
        private Integer maxUsagePerCustomer;
        private Boolean active;
        private String discountType;
        private BigDecimal discountValue;
        
        public PromotionData() {
            this.maxUsage = -1;  // Unlimited by default
            this.currentUsage = 0;
            this.customerRestriction = "";
            this.maxUsagePerCustomer = -1;  // Unlimited by default
            this.active = true;
            this.discountType = "FIXED";  // Default discount type
            this.discountValue = BigDecimal.ZERO;
        }
    }
    
    // Get or create data for a promotion
    private static PromotionData getData(Promotion promotion) {
        if (promotion == null || promotion.getId() == null) {
            return new PromotionData();
        }
        
        return promotionDataMap.computeIfAbsent(promotion.getId(), id -> new PromotionData());
    }
    
    // Public methods to mimic the missing entity methods
    
    public static Integer getMaxUsage(Promotion promotion) {
        return getData(promotion).maxUsage;
    }
    
    public static void setMaxUsage(Promotion promotion, Integer maxUsage) {
        getData(promotion).maxUsage = maxUsage;
    }
    
    public static Integer getCurrentUsage(Promotion promotion) {
        return getData(promotion).currentUsage;
    }
    
    public static void setCurrentUsage(Promotion promotion, Integer currentUsage) {
        getData(promotion).currentUsage = currentUsage;
    }
    
    public static String getCustomerRestriction(Promotion promotion) {
        return getData(promotion).customerRestriction;
    }
    
    public static void setCustomerRestriction(Promotion promotion, String customerRestriction) {
        getData(promotion).customerRestriction = customerRestriction;
    }
    
    public static Integer getMaxUsagePerCustomer(Promotion promotion) {
        return getData(promotion).maxUsagePerCustomer;
    }
    
    public static void setMaxUsagePerCustomer(Promotion promotion, Integer maxUsagePerCustomer) {
        getData(promotion).maxUsagePerCustomer = maxUsagePerCustomer;
    }
    
    public static Boolean getActive(Promotion promotion) {
        return getData(promotion).active;
    }
    
    public static void setActive(Promotion promotion, Boolean active) {
        getData(promotion).active = active;
    }
    
    public static String getDiscountType(Promotion promotion) {
        return getData(promotion).discountType;
    }
    
    public static void setDiscountType(Promotion promotion, String discountType) {
        getData(promotion).discountType = discountType;
    }
    
    public static BigDecimal getDiscountValue(Promotion promotion) {
        return getData(promotion).discountValue;
    }
    
    public static void setDiscountValue(Promotion promotion, BigDecimal discountValue) {
        getData(promotion).discountValue = discountValue;
    }
}