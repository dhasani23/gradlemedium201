package com.gradlemedium201.businesslogic.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gradlemedium201.businesslogic.calculator.TaxCalculator;
import com.gradlemedium201.businesslogic.repository.TaxRateRepository;
import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.OrderItem;
import com.gradlemedium201.datamodel.entity.Product;
import com.gradlemedium201.datamodel.entity.TaxRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ArrayList;

/**
 * Service class for tax-related operations including tax rate management,
 * tax calculations, and tax reporting.
 * 
 * This service provides functionality to:
 * 1. Calculate taxes for orders based on customer location and product types
 * 2. Retrieve tax rates for specific locations and product categories
 * 3. Update tax rates for jurisdictions and product categories
 * 4. Generate tax reports for specific time periods
 * 5. Check tax exemption status for customers
 */
@Service
public class TaxService {
    
    private static final Logger logger = LoggerFactory.getLogger(TaxService.class);
    
    private static final int CALCULATION_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    
    @Autowired
    private TaxCalculator taxCalculator;
    
    @Autowired
    private TaxRateRepository taxRateRepository;
    
    /**
     * Calculate total tax for an order based on customer location and items ordered
     * 
     * @param order The order to calculate tax for
     * @return The calculated tax amount
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateTaxForOrder(Order order) {
        logger.debug("Calculating tax for order: {}", order.getOrderNumber());
        
        if (order == null) {
            logger.warn("Cannot calculate tax for null order");
            return BigDecimal.ZERO;
        }
        
        Customer customer = order.getCustomer();
        if (customer == null) {
            logger.warn("Order {} has no associated customer, cannot calculate tax", order.getOrderNumber());
            return BigDecimal.ZERO;
        }
        
        // Check if customer is tax exempt
        if (isCustomerTaxExempt(customer)) {
            logger.info("Customer {} is tax exempt, no tax applied to order {}", 
                customer.getId(), order.getOrderNumber());
            return BigDecimal.ZERO;
        }
        
        BigDecimal totalTax = BigDecimal.ZERO;
        
        // Calculate tax for each order item
        for (OrderItem item : order.getOrderItems()) {
            if (item.getProduct() == null || item.getPrice() == null || item.getQuantity() == null) {
                logger.warn("Skipping tax calculation for incomplete order item in order {}", order.getOrderNumber());
                continue;
            }
            
            Product product = item.getProduct();
            BigDecimal itemPrice = item.getPrice();
            Integer quantity = item.getQuantity();
            
            // Calculate extended price (price * quantity)
            BigDecimal extendedPrice = itemPrice.multiply(new BigDecimal(quantity));
            
            // Get product category (or use "GENERAL" if not specified)
            String productCategory = "GENERAL";
            if (product.getCategory() != null && product.getCategory().getName() != null) {
                productCategory = product.getCategory().getName();
            }
            
            // Get applicable tax rate for this customer location and product category
            BigDecimal taxRate = getTaxRate(customer.getState(), productCategory);
            
            // Calculate tax for this item
            BigDecimal itemTax = extendedPrice.multiply(taxRate)
                .setScale(CALCULATION_SCALE, ROUNDING_MODE);
            
            totalTax = totalTax.add(itemTax);
            logger.debug("Tax for item {} ({}): {} * {} = {}", 
                product.getId(), productCategory, extendedPrice, taxRate, itemTax);
        }
        
        logger.info("Total tax calculated for order {}: {}", order.getOrderNumber(), totalTax);
        return totalTax;
    }
    
    /**
     * Simple alias for calculateTaxForOrder for compatibility
     * 
     * @param order The order to calculate tax for
     */
    @Transactional(readOnly = true)
    public void calculateTax(Order order) {
        if (order == null) return;
        BigDecimal tax = calculateTaxForOrder(order);
        order.setTax(tax);
    }
    
    /**
     * Calculate tax for a specific product, customer and subtotal
     * 
     * @param product The product
     * @param customer The customer
     * @param subtotal The subtotal amount
     * @return The calculated tax amount
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateTax(Product product, Customer customer, BigDecimal subtotal) {
        if (product == null || customer == null || subtotal == null) {
            logger.warn("Missing required parameters for tax calculation");
            return BigDecimal.ZERO;
        }
        
        // Check if customer is tax exempt
        if (isCustomerTaxExempt(customer)) {
            logger.info("Customer {} is tax exempt, no tax applied", customer.getId());
            return BigDecimal.ZERO;
        }
        
        // Get product category (or use "GENERAL" if not specified)
        String productCategory = "GENERAL";
        if (product.getCategory() != null && product.getCategory().getName() != null) {
            productCategory = product.getCategory().getName();
        }
        
        // Get applicable tax rate
        BigDecimal taxRate = getTaxRate(customer.getState(), productCategory);
        
        // Calculate tax
        BigDecimal tax = subtotal.multiply(taxRate).setScale(CALCULATION_SCALE, ROUNDING_MODE);
        
        logger.debug("Tax for product {} ({}): {} * {} = {}", 
            product.getId(), productCategory, subtotal, taxRate, tax);
            
        return tax;
    }
    
    /**
     * Get tax rate for specific location and product category
     * 
     * @param state The state code
     * @param productCategory The product category
     * @return The applicable tax rate
     */
    @Transactional(readOnly = true)
    public BigDecimal getTaxRate(String state, String productCategory) {
        if (state == null || state.trim().isEmpty()) {
            logger.warn("Cannot determine tax rate without state information");
            return BigDecimal.ZERO;
        }
        
        // Normalize inputs for consistency
        String stateCode = state.trim().toUpperCase();
        String category = (productCategory != null) ? productCategory.trim().toUpperCase() : "GENERAL";
        
        logger.debug("Getting tax rate for state: {} and category: {}", stateCode, category);
        
        // Try to find specific rate for state and product category
        Optional<TaxRate> taxRate = taxRateRepository.findByStateCodeAndProductCategory(stateCode, category);
        
        // If no specific rate for category, fall back to general state rate
        if (!taxRate.isPresent()) {
            logger.debug("No specific tax rate found for category {}, falling back to general state rate", category);
            taxRate = taxRateRepository.findByStateCode(stateCode);
        }
        
        // If still no rate found, return zero (tax-free)
        if (!taxRate.isPresent() || !taxRate.get().isActive()) {
            logger.info("No active tax rate found for state: {} and category: {}, defaulting to zero", 
                stateCode, category);
            return BigDecimal.ZERO;
        }
        
        logger.debug("Found tax rate for state {} and category {}: {}", 
            stateCode, category, taxRate.get().getRate());
        return taxRate.get().getRate();
    }
    
    /**
     * Update tax rate for a specific state and product category
     * 
     * @param state The state code
     * @param category The product category
     * @param rate The new tax rate to apply
     */
    @Transactional
    public void updateTaxRate(String state, String category, BigDecimal rate) {
        if (state == null || state.trim().isEmpty()) {
            throw new IllegalArgumentException("State code cannot be null or empty");
        }
        
        if (rate == null) {
            throw new IllegalArgumentException("Tax rate cannot be null");
        }
        
        // Validate tax rate (must be non-negative)
        if (rate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tax rate cannot be negative");
        }
        
        // Normalize inputs for consistency
        String stateCode = state.trim().toUpperCase();
        String productCategory = (category != null) ? category.trim().toUpperCase() : "GENERAL";
        
        logger.debug("Updating tax rate for state: {} and category: {} to {}", 
            stateCode, productCategory, rate);
        
        // Try to find existing tax rate record
        Optional<TaxRate> existingTaxRate = taxRateRepository.findByStateCodeAndProductCategory(stateCode, productCategory);
        
        TaxRate taxRate;
        if (existingTaxRate.isPresent()) {
            // Update existing tax rate
            taxRate = existingTaxRate.get();
            taxRate.setRate(rate);
            logger.info("Updated existing tax rate for state: {} and category: {} to {}", 
                stateCode, productCategory, rate);
        } else {
            // Create new tax rate record
            taxRate = new TaxRate();
            taxRate.setStateCode(stateCode);
            taxRate.setProductCategory(productCategory);
            taxRate.setRate(rate);
            taxRate.setActive(true);
            logger.info("Created new tax rate for state: {} and category: {} with rate {}", 
                stateCode, productCategory, rate);
        }
        
        // Save the tax rate
        taxRateRepository.save(taxRate);
    }
    
    /**
     * Generate tax report for a specific time period
     * 
     * @param startDate Start date of the report period
     * @param endDate End date of the report period
     * @return TaxReport containing summarized tax data
     */
    @Transactional(readOnly = true)
    public TaxReport generateTaxReport(LocalDate startDate, LocalDate endDate) {
        logger.info("Generating tax report for period: {} to {}", startDate, endDate);
        
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Create and populate the tax report
        TaxReport report = new TaxReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        
        // TODO: Implement logic to gather tax data for the specified period
        // This would typically involve querying the database for orders in the date range
        // and aggregating tax information
        
        // FIXME: This is a placeholder implementation. Real implementation would query
        // database for actual tax data from orders within the date range
        
        report.setTotalTaxCollected(BigDecimal.ZERO);
        report.setOrderCount(0);
        report.setTaxByState(new HashMap<>());
        report.setTaxByCategory(new HashMap<>());
        
        logger.debug("Generated tax report: {}", report);
        
        return report;
    }
    
    /**
     * Check if a customer is tax exempt
     * 
     * @param customer The customer to check
     * @return true if customer is tax exempt, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean isCustomerTaxExempt(Customer customer) {
        if (customer == null) {
            logger.warn("Cannot check tax exemption for null customer");
            return false;
        }
        
        // TODO: Implement comprehensive tax exemption logic
        // This might involve checking:
        // 1. Customer type (government, nonprofit, educational institution)
        // 2. Tax exemption certificates stored in customer profile
        // 3. Special customer status flags
        
        // For demonstration, we'll check a simple tax exempt flag on the customer
        // This assumes the Customer entity has a taxExempt field
        boolean isExempt = customer.isTaxExempt();
        
        logger.debug("Customer {} tax exempt status: {}", customer.getId(), isExempt);
        return isExempt;
    }
    
    /**
     * Inner class representing a tax report for a time period
     */
    public class TaxReport {
        private LocalDate startDate;
        private LocalDate endDate;
        private BigDecimal totalTaxCollected;
        private int orderCount;
        private Map<String, BigDecimal> taxByState;
        private Map<String, BigDecimal> taxByCategory;
        private List<TaxReportEntry> detailedEntries;
        
        public TaxReport() {
            this.totalTaxCollected = BigDecimal.ZERO;
            this.orderCount = 0;
            this.taxByState = new HashMap<>();
            this.taxByCategory = new HashMap<>();
            this.detailedEntries = new ArrayList<>();
        }
        
        // Getters and Setters
        public LocalDate getStartDate() {
            return startDate;
        }
        
        public void setStartDate(LocalDate startDate) {
            this.startDate = startDate;
        }
        
        public LocalDate getEndDate() {
            return endDate;
        }
        
        public void setEndDate(LocalDate endDate) {
            this.endDate = endDate;
        }
        
        public BigDecimal getTotalTaxCollected() {
            return totalTaxCollected;
        }
        
        public void setTotalTaxCollected(BigDecimal totalTaxCollected) {
            this.totalTaxCollected = totalTaxCollected;
        }
        
        public int getOrderCount() {
            return orderCount;
        }
        
        public void setOrderCount(int orderCount) {
            this.orderCount = orderCount;
        }
        
        public Map<String, BigDecimal> getTaxByState() {
            return taxByState;
        }
        
        public void setTaxByState(Map<String, BigDecimal> taxByState) {
            this.taxByState = taxByState;
        }
        
        public Map<String, BigDecimal> getTaxByCategory() {
            return taxByCategory;
        }
        
        public void setTaxByCategory(Map<String, BigDecimal> taxByCategory) {
            this.taxByCategory = taxByCategory;
        }
        
        public List<TaxReportEntry> getDetailedEntries() {
            return detailedEntries;
        }
        
        public void setDetailedEntries(List<TaxReportEntry> detailedEntries) {
            this.detailedEntries = detailedEntries;
        }
        
        @Override
        public String toString() {
            return "TaxReport{" +
                   "startDate=" + startDate +
                   ", endDate=" + endDate +
                   ", totalTaxCollected=" + totalTaxCollected +
                   ", orderCount=" + orderCount +
                   ", states=" + taxByState.size() +
                   ", categories=" + taxByCategory.size() +
                   '}';
        }
    }
    
    /**
     * Inner class representing a detailed entry in a tax report
     */
    public class TaxReportEntry {
        private String orderNumber;
        private LocalDate orderDate;
        private String customerState;
        private BigDecimal orderTotal;
        private BigDecimal taxAmount;
        private BigDecimal taxRate;
        
        // Getters and Setters
        public String getOrderNumber() {
            return orderNumber;
        }
        
        public void setOrderNumber(String orderNumber) {
            this.orderNumber = orderNumber;
        }
        
        public LocalDate getOrderDate() {
            return orderDate;
        }
        
        public void setOrderDate(LocalDate orderDate) {
            this.orderDate = orderDate;
        }
        
        public String getCustomerState() {
            return customerState;
        }
        
        public void setCustomerState(String customerState) {
            this.customerState = customerState;
        }
        
        public BigDecimal getOrderTotal() {
            return orderTotal;
        }
        
        public void setOrderTotal(BigDecimal orderTotal) {
            this.orderTotal = orderTotal;
        }
        
        public BigDecimal getTaxAmount() {
            return taxAmount;
        }
        
        public void setTaxAmount(BigDecimal taxAmount) {
            this.taxAmount = taxAmount;
        }
        
        public BigDecimal getTaxRate() {
            return taxRate;
        }
        
        public void setTaxRate(BigDecimal taxRate) {
            this.taxRate = taxRate;
        }
    }
}