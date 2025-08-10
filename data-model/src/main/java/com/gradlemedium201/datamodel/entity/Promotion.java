package com.gradlemedium201.datamodel.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * JPA entity representing promotions and discount codes with validation and business rules.
 * This class manages promotion data including discount types, values, usage limits, and validity periods.
 */
@Entity
@Table(name = "promotions")
public class Promotion extends BaseEntity {

    @NotBlank
    @Size(max = 50)
    @Column(name = "promotion_code", nullable = false, unique = true)
    private String promotionCode;

    @NotBlank
    @Size(max = 200)
    @Column(name = "description")
    private String description;

    @NotBlank
    @Column(name = "discount_type", nullable = false)
    private String discountType;

    @NotNull
    @Column(name = "discount_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "max_usage")
    private Integer maxUsage;

    @Column(name = "current_usage")
    private Integer currentUsage = 0;

    @Column(name = "max_usage_per_customer")
    private Integer maxUsagePerCustomer;

    @Column(name = "customer_restriction")
    private String customerRestriction;

    @Column(name = "active")
    private Boolean active = true;

    @Column(name = "minimum_order_amount", precision = 10, scale = 2)
    private BigDecimal minimumOrderAmount;

    /**
     * Default constructor required by JPA
     */
    public Promotion() {
        // Default constructor required by JPA
    }

    /**
     * Constructor with required fields
     *
     * @param promotionCode the promotion code
     * @param discountType the type of discount (PERCENTAGE, FIXED, etc.)
     * @param discountValue the discount value
     */
    public Promotion(String promotionCode, String discountType, BigDecimal discountValue) {
        this.promotionCode = promotionCode;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.currentUsage = 0;
        this.active = true;
    }

    /**
     * Gets the promotion code
     *
     * @return the promotion code
     */
    public String getPromotionCode() {
        return promotionCode;
    }

    /**
     * Sets the promotion code
     *
     * @param promotionCode the promotion code to set
     */
    public void setPromotionCode(String promotionCode) {
        this.promotionCode = promotionCode;
    }

    /**
     * Gets the promotion description
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the promotion description
     *
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the discount type
     *
     * @return the discount type
     */
    public String getDiscountType() {
        return discountType;
    }

    /**
     * Sets the discount type
     *
     * @param discountType the discount type to set
     */
    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    /**
     * Gets the discount value
     *
     * @return the discount value
     */
    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    /**
     * Sets the discount value
     *
     * @param discountValue the discount value to set
     */
    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    /**
     * Gets the start date
     *
     * @return the start date
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * Sets the start date
     *
     * @param startDate the start date to set
     */
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    /**
     * Gets the end date
     *
     * @return the end date
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Sets the end date
     *
     * @param endDate the end date to set
     */
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    /**
     * Gets the maximum usage limit
     *
     * @return the maximum usage limit
     */
    public Integer getMaxUsage() {
        return maxUsage;
    }

    /**
     * Sets the maximum usage limit
     *
     * @param maxUsage the maximum usage limit to set
     */
    public void setMaxUsage(Integer maxUsage) {
        this.maxUsage = maxUsage;
    }

    /**
     * Gets the current usage count
     *
     * @return the current usage count
     */
    public Integer getCurrentUsage() {
        return currentUsage;
    }

    /**
     * Sets the current usage count
     *
     * @param currentUsage the current usage count to set
     */
    public void setCurrentUsage(Integer currentUsage) {
        this.currentUsage = currentUsage;
    }

    /**
     * Gets the maximum usage per customer
     *
     * @return the maximum usage per customer
     */
    public Integer getMaxUsagePerCustomer() {
        return maxUsagePerCustomer;
    }

    /**
     * Sets the maximum usage per customer
     *
     * @param maxUsagePerCustomer the maximum usage per customer to set
     */
    public void setMaxUsagePerCustomer(Integer maxUsagePerCustomer) {
        this.maxUsagePerCustomer = maxUsagePerCustomer;
    }

    /**
     * Gets the customer restriction
     *
     * @return the customer restriction
     */
    public String getCustomerRestriction() {
        return customerRestriction;
    }

    /**
     * Sets the customer restriction
     *
     * @param customerRestriction the customer restriction to set
     */
    public void setCustomerRestriction(String customerRestriction) {
        this.customerRestriction = customerRestriction;
    }

    /**
     * Checks if the promotion is active
     *
     * @return true if active, false otherwise
     */
    public Boolean getActive() {
        return active;
    }

    /**
     * Sets the promotion active status
     *
     * @param active the active status to set
     */
    public void setActive(Boolean active) {
        this.active = active;
    }

    /**
     * Gets the minimum order amount required for the promotion
     *
     * @return the minimum order amount
     */
    public BigDecimal getMinimumOrderAmount() {
        return minimumOrderAmount;
    }

    /**
     * Sets the minimum order amount required for the promotion
     *
     * @param minimumOrderAmount the minimum order amount to set
     */
    public void setMinimumOrderAmount(BigDecimal minimumOrderAmount) {
        this.minimumOrderAmount = minimumOrderAmount;
    }

    /**
     * Checks if the promotion has expired based on the end date
     *
     * @return true if expired, false otherwise
     */
    public boolean isExpired() {
        return endDate != null && LocalDate.now().isAfter(endDate);
    }

    /**
     * Checks if the promotion has started based on the start date
     *
     * @return true if started, false otherwise
     */
    public boolean hasStarted() {
        return startDate == null || !LocalDate.now().isBefore(startDate);
    }

    /**
     * Calculates the discount amount for a given order amount
     *
     * @param orderAmount the order amount
     * @return the discount amount
     */
    public BigDecimal calculateDiscount(BigDecimal orderAmount) {
        if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // Check minimum order amount requirement
        if (minimumOrderAmount != null && orderAmount.compareTo(minimumOrderAmount) < 0) {
            return BigDecimal.ZERO;
        }

        if ("PERCENTAGE".equals(discountType)) {
            // Calculate percentage discount
            return orderAmount.multiply(discountValue.divide(new BigDecimal("100")));
        } else if ("FIXED".equals(discountType)) {
            // Apply fixed amount discount, but don't exceed the order amount
            return discountValue.compareTo(orderAmount) > 0 ? orderAmount : discountValue;
        } else {
            // Unknown discount type
            return BigDecimal.ZERO;
        }
    }

    @Override
    public String toString() {
        return "Promotion{" +
                "id=" + getId() +
                ", promotionCode='" + promotionCode + '\'' +
                ", discountType='" + discountType + '\'' +
                ", discountValue=" + discountValue +
                ", active=" + active +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
}