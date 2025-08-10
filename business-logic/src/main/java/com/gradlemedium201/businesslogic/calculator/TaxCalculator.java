package com.gradlemedium201.businesslogic.calculator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.gradlemedium201.businesslogic.repository.TaxRateRepository;
import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Product;
import com.gradlemedium201.datamodel.entity.TaxRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Calculator class for tax calculations based on product categories, customer location, and tax rules.
 * Handles various taxation scenarios including state taxes, local taxes, and exemptions.
 */
@Component
public class TaxCalculator {
    
    private static final Logger logger = LoggerFactory.getLogger(TaxCalculator.class);
    
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final int CALCULATION_SCALE = 4;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    
    // Some tax exempt states (for demonstration purposes)
    private static final Map<String, Boolean> TAX_EXEMPT_STATES = new HashMap<>();
    
    // Some tax exempt product categories (for demonstration purposes)
    private static final Map<String, Boolean> TAX_EXEMPT_CATEGORIES = new HashMap<>();
    
    static {
        TAX_EXEMPT_STATES.put("DE", true); // Delaware
        TAX_EXEMPT_STATES.put("MT", true); // Montana
        TAX_EXEMPT_STATES.put("NH", true); // New Hampshire
        TAX_EXEMPT_STATES.put("OR", true); // Oregon
        
        TAX_EXEMPT_CATEGORIES.put("GROCERIES", true);
        TAX_EXEMPT_CATEGORIES.put("PRESCRIPTION_DRUGS", true);
        TAX_EXEMPT_CATEGORIES.put("MEDICAL_DEVICES", true);
    }
    
    @Autowired
    private TaxRateRepository taxRateRepository;
    
    /**
     * Calculate tax based on amount, customer location, and product category
     * 
     * @param amount The transaction amount
     * @param customer Customer information containing location data
     * @param product Product information containing category data
     * @return Calculated tax amount
     */
    public BigDecimal calculateTax(BigDecimal amount, Customer customer, Product product) {
        if (amount == null || amount.compareTo(ZERO) <= 0) {
            return ZERO;
        }
        
        if (customer == null || product == null) {
            logger.warn("Cannot calculate tax with null customer or product");
            return ZERO;
        }
        
        // Check for tax exemptions
        if (isTaxExempt(customer, product)) {
            logger.debug("Tax exempt transaction for customer {} and product {}", customer.getId(), product.getId());
            return ZERO;
        }
        
        // Get customer state and product category
        String state = customer.getState();
        String productCategory = product.getCategory() != null ? product.getCategory().getName() : "GENERAL";
        
        // Calculate state tax
        BigDecimal stateTax = calculateStateTax(amount, state);
        
        // Calculate local tax based on zip code
        BigDecimal localTax = calculateLocalTax(amount, customer.getZipCode());
        
        // Sum the taxes
        BigDecimal totalTax = stateTax.add(localTax).setScale(CALCULATION_SCALE, ROUNDING_MODE);
        logger.debug("Calculated tax for amount {} in state {} with category {}: {}", 
                    amount, state, productCategory, totalTax);
        
        return totalTax;
    }
    
    /**
     * Get tax rate for state and product category
     * 
     * @param state The state code
     * @param productCategory The product category
     * @return Tax rate as decimal
     */
    public BigDecimal getTaxRate(String state, String productCategory) {
        if (state == null || state.trim().isEmpty()) {
            return ZERO;
        }
        
        // Check for tax exempt state
        if (TAX_EXEMPT_STATES.getOrDefault(state, false)) {
            return ZERO;
        }
        
        // Normalize state code
        String stateCode = state.toUpperCase().trim();
        
        // Try to find specific rate for state and product category
        if (productCategory != null && !productCategory.trim().isEmpty()) {
            String category = productCategory.toUpperCase().trim();
            
            // Check for exempt product category
            if (TAX_EXEMPT_CATEGORIES.getOrDefault(category, false)) {
                return ZERO;
            }
            
            Optional<TaxRate> specificRate = taxRateRepository.findByStateCodeAndProductCategory(stateCode, category);
            if (specificRate.isPresent()) {
                return specificRate.get().getRate();
            }
        }
        
        // Fall back to general state rate
        Optional<TaxRate> generalRate = taxRateRepository.findByStateCode(stateCode);
        return generalRate.map(TaxRate::getRate).orElse(ZERO);
    }
    
    /**
     * Calculate state tax
     * 
     * @param amount The transaction amount
     * @param state The state code
     * @return Calculated state tax
     */
    public BigDecimal calculateStateTax(BigDecimal amount, String state) {
        if (amount == null || state == null || state.trim().isEmpty()) {
            return ZERO;
        }
        
        BigDecimal taxRate = getTaxRate(state, "GENERAL");
        return amount.multiply(taxRate).setScale(CALCULATION_SCALE, ROUNDING_MODE);
    }
    
    /**
     * Calculate local tax based on zip code
     * 
     * @param amount The transaction amount
     * @param zipCode The zip code
     * @return Calculated local tax
     */
    public BigDecimal calculateLocalTax(BigDecimal amount, String zipCode) {
        if (amount == null || zipCode == null || zipCode.trim().isEmpty()) {
            return ZERO;
        }
        
        // Try to find local tax rate for the zip code
        Optional<BigDecimal> localRate = taxRateRepository.findLocalRateByZipCode(zipCode);
        
        if (!localRate.isPresent()) {
            return ZERO;
        }
        
        return amount.multiply(localRate.get()).setScale(CALCULATION_SCALE, ROUNDING_MODE);
    }
    
    /**
     * Check if customer or product is tax exempt
     * 
     * @param customer The customer
     * @param product The product
     * @return true if tax exempt, false otherwise
     */
    public boolean isTaxExempt(Customer customer, Product product) {
        if (customer == null || product == null) {
            return false;
        }
        
        // Check for tax exempt state
        String state = customer.getState();
        if (state != null && TAX_EXEMPT_STATES.getOrDefault(state.toUpperCase().trim(), false)) {
            return true;
        }
        
        // Check for tax exempt product category
        if (product.getCategory() != null) {
            String category = product.getCategory().getName();
            if (category != null && TAX_EXEMPT_CATEGORIES.getOrDefault(category.toUpperCase().trim(), false)) {
                return true;
            }
        }
        
        // TODO: Implement additional exemption checks:
        // - Customer tax exemption status (government, nonprofit, etc.)
        // - Special product exemptions by state (varies by jurisdiction)
        // - Temporary tax holidays by date
        
        // FIXME: Currently doesn't account for partial exemptions that may apply in some jurisdictions
        
        return false;
    }
}