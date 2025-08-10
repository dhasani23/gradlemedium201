package com.gradlemedium201.businesslogic.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Payment;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Service responsible for detecting potentially fraudulent payment activities.
 * This service applies various fraud detection rules to identify suspicious transactions
 * and can flag them for manual review or automatic rejection.
 */
@Service
public class FraudDetectionService {
    
    private static final Logger logger = LoggerFactory.getLogger(FraudDetectionService.class);
    
    // Threshold values for fraud detection
    private static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("1000.00");
    private static final int MAX_TRANSACTIONS_PER_HOUR = 5;
    private static final int SUSPICIOUS_COUNTRY_CODE_CHANGE_WINDOW_HOURS = 24;
    
    // In-memory cache for tracking customer activity (should use a proper cache in production)
    private final Map<Long, CustomerActivityTracker> customerActivityCache = new HashMap<>();
    
    /**
     * Analyzes a payment for potential fraud indicators
     * 
     * @param payment The payment to analyze
     * @param customer The customer making the payment
     * @return true if the payment appears legitimate, false if potential fraud detected
     */
    public boolean analyzePayment(Payment payment, Customer customer) {
        logger.info("Analyzing payment {} for potential fraud", payment.getId());
        
        // Get or create customer activity tracker
        CustomerActivityTracker activityTracker = customerActivityCache.computeIfAbsent(
                customer.getId(), id -> new CustomerActivityTracker());
        
        // Apply various fraud detection rules
        boolean isLegitimate = true;
        
        // Check for high-value transactions
        if (payment.getAmount().compareTo(HIGH_VALUE_THRESHOLD) > 0) {
            logger.info("High value payment detected: {}", payment.getAmount());
            // Additional verification might be required but doesn't automatically mean fraud
            isLegitimate = verifyHighValueTransaction(payment, customer);
        }
        
        // Check for unusual transaction frequency
        if (!activityTracker.recordTransaction()) {
            logger.warn("Unusual transaction frequency detected for customer {}", customer.getId());
            isLegitimate = false;
        }
        
        // Record this transaction for future reference
        activityTracker.addTransaction(payment);
        
        return isLegitimate;
    }
    
    /**
     * Calculate risk score for a payment
     * Higher score indicates higher risk of fraud
     * 
     * @param payment The payment to evaluate
     * @return Risk score between 0.0 (no risk) and 1.0 (highest risk)
     */
    public double calculateRiskScore(Payment payment) {
        if (payment == null) {
            return 0.0;
        }
        
        logger.info("Calculating fraud risk score for payment {}", payment.getId());
        
        double riskScore = 0.0;
        Customer customer = payment.getOrder().getCustomer();
        
        // Factor 1: Payment amount (higher amounts = higher risk)
        if (payment.getAmount().compareTo(HIGH_VALUE_THRESHOLD) > 0) {
            // Calculate risk based on amount over threshold
            BigDecimal amountOverThreshold = payment.getAmount().subtract(HIGH_VALUE_THRESHOLD);
            double amountFactor = Math.min(0.3, amountOverThreshold.doubleValue() / 10000.0);
            riskScore += amountFactor;
        }
        
        // Factor 2: Customer history
        boolean isNewCustomer = customer.getCreatedDate().plusDays(30).isAfter(payment.getCreatedDate());
        if (isNewCustomer) {
            riskScore += 0.2; // New customers have higher risk
        }
        
        // Factor 3: Payment method risk
        String paymentMethod = payment.getPaymentMethod();
        if ("WIRE_TRANSFER".equals(paymentMethod)) {
            riskScore += 0.1;
        } else if ("CRYPTOCURRENCY".equals(paymentMethod)) {
            riskScore += 0.3;
        }
        
        // Factor 4: Shipping/Billing address mismatch
        // This is simplified - in a real system would compare actual addresses
        boolean addressMismatch = false; // Placeholder
        if (addressMismatch) {
            riskScore += 0.15;
        }
        
        // Cap risk score at 1.0
        return Math.min(1.0, riskScore);
    }
    
    /**
     * Determines if a payment is suspicious based on various fraud indicators
     * 
     * @param payment The payment to check
     * @return true if payment is suspicious, false otherwise
     */
    public boolean isSuspiciousPayment(Payment payment) {
        double riskScore = calculateRiskScore(payment);
        return riskScore > 0.5; // Threshold for suspicious activity
    }
    
    /**
     * Check if the payment amount is unusually large for this customer
     * 
     * @param customerId Customer ID
     * @param amount Payment amount
     * @return true if amount is unusually large, false otherwise
     */
    public boolean isUnusuallyLargeAmount(Long customerId, BigDecimal amount) {
        // This is a simplified implementation
        // In a real system, would compare to customer's average transaction amount
        return amount.compareTo(HIGH_VALUE_THRESHOLD) > 0;
    }
    
    /**
     * Check if there have been multiple failed payment attempts for an order
     * 
     * @param orderId Order ID to check
     * @return true if multiple failed attempts detected, false otherwise
     */
    public boolean hasMultipleFailedAttempts(Long orderId) {
        // Simplified implementation
        // In a real system, would query payment repository for failed attempts
        return false;
    }
    
    /**
     * Record a fraud alert for auditing and reporting
     * 
     * @param payment The suspicious payment
     * @param riskScore The calculated risk score
     */
    public void recordFraudAlert(Payment payment, double riskScore) {
        logger.warn("FRAUD ALERT: Payment {} has risk score of {}", 
                payment.getId(), riskScore);
        
        // In a real system, would persist this alert to database
        // and potentially trigger notifications
    }
    
    /**
     * Send a fraud alert to the appropriate channels
     * 
     * @param alertMessage The alert message
     */
    public void sendFraudAlert(String alertMessage) {
        logger.warn("Sending fraud alert: {}", alertMessage);
        
        // In a real system, would send email, SMS, or other notifications
        // to fraud team or system administrators
    }
    
    /**
     * Additional verification for high-value transactions
     * This is a placeholder for more sophisticated verification logic
     * 
     * @param payment The high-value payment
     * @param customer The customer making the payment
     * @return true if the high-value transaction seems legitimate
     */
    private boolean verifyHighValueTransaction(Payment payment, Customer customer) {
        // In a real system, this might include:
        // - Checking customer purchase history for similar transactions
        // - Verifying shipping address matches billing address
        // - Requesting additional verification from customer
        // - Checking if payment method has been used before by this customer
        
        // For demo purposes, we'll just assume it's legitimate if:
        // - Customer account is more than 30 days old
        // - Payment method has been used before
        // - Amount is not extremely high (over $5000)
        
        boolean isLongTermCustomer = customer.getCreatedAt().plusDays(30).isBefore(payment.getCreatedAt());
        boolean isExtremelyHighValue = payment.getAmount().compareTo(new BigDecimal("5000.00")) > 0;
        
        // This is simplified logic - real fraud detection would be more sophisticated
        return isLongTermCustomer && !isExtremelyHighValue;
    }
    
    /**
     * Class to track a customer's payment activity for fraud detection
     */
    private static class CustomerActivityTracker {
        private final Map<String, Payment> recentTransactions = new HashMap<>();
        private int transactionsInLastHour = 0;
        private long lastHourlyReset = System.currentTimeMillis();
        
        /**
         * Records a transaction and updates frequency tracking
         * @return true if frequency is within normal limits, false otherwise
         */
        boolean recordTransaction() {
            // Reset hourly counter if needed
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastHourlyReset > 3600000) { // 1 hour in milliseconds
                transactionsInLastHour = 0;
                lastHourlyReset = currentTime;
            }
            
            // Increment and check transaction counter
            transactionsInLastHour++;
            return transactionsInLastHour <= MAX_TRANSACTIONS_PER_HOUR;
        }
        
        /**
         * Adds a transaction to the recent transactions history
         * @param payment The payment to add
         */
        void addTransaction(Payment payment) {
            recentTransactions.put(payment.getId().toString(), payment);
            
            // In a real implementation, we would also purge old transactions
        }
    }
}