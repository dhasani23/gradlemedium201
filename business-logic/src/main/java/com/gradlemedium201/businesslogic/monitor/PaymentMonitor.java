package com.gradlemedium201.businesslogic.monitor;

import com.gradlemedium201.datamodel.entity.Payment;
import com.gradlemedium201.businesslogic.service.PaymentService;
import com.gradlemedium201.businesslogic.service.FraudDetectionService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Monitor class for tracking payment transactions, failed payments, and payment fraud detection.
 * This class provides functionality to monitor payment activities, detect suspicious patterns,
 * and generate alerts for potentially fraudulent transactions.
 */
@Component
public class PaymentMonitor {

    private static final Logger logger = LoggerFactory.getLogger(PaymentMonitor.class);
    
    // Threshold for suspicious activity (configurable)
    private static final double RISK_THRESHOLD = 0.7;
    
    // Map to store customer payment patterns (customer ID -> list of payment timestamps)
    private final Map<Long, List<LocalDateTime>> customerPaymentPatterns = new HashMap<>();
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private FraudDetectionService fraudDetectionService;
    
    /**
     * Monitors all payment transactions.
     * This method is scheduled to run at regular intervals to check for any irregular payment patterns.
     */
    @Scheduled(fixedRate = 3600000) // Run every hour
    public void monitorPaymentTransactions() {
        logger.info("Starting payment transaction monitoring process");
        
        try {
            // Get recent payments
            List<Payment> recentPayments = paymentService.getRecentPayments();
            
            // Check for failed payments
            List<Payment> failedPayments = checkFailedPayments();
            if (!failedPayments.isEmpty()) {
                logger.warn("Found {} failed payments", failedPayments.size());
            }
            
            // Check for suspicious activities
            List<Payment> suspiciousPayments = detectSuspiciousActivity();
            for (Payment payment : suspiciousPayments) {
                double riskScore = fraudDetectionService.calculateRiskScore(payment);
                if (riskScore > RISK_THRESHOLD) {
                    generateFraudAlert(payment, riskScore);
                }
                
                // Track payment patterns for the customer
                trackPaymentPatterns(payment.getOrder().getCustomer().getId());
            }
            
            logger.info("Payment transaction monitoring completed. Processed {} transactions", 
                    recentPayments.size());
        } catch (Exception e) {
            logger.error("Error during payment transaction monitoring", e);
            // FIXME: Implement proper error handling mechanism with notification to administrators
        }
    }
    
    /**
     * Checks for failed payment transactions.
     * 
     * @return List of failed payment transactions
     */
    public List<Payment> checkFailedPayments() {
        logger.debug("Checking for failed payments");
        
        try {
            List<Payment> failedPayments = paymentService.getPaymentsByStatus("FAILED");
            
            // Log each failed payment for audit purposes
            for (Payment payment : failedPayments) {
                logger.info("Failed payment detected: PaymentID={}, OrderID={}, Amount={}, Method={}",
                        payment.getId(),
                        payment.getOrder().getId(),
                        payment.getAmount(),
                        payment.getPaymentMethod());
            }
            
            return failedPayments;
        } catch (Exception e) {
            logger.error("Error while checking failed payments", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Detects suspicious payment activity based on various criteria.
     * 
     * @return List of payments flagged as potentially suspicious
     */
    public List<Payment> detectSuspiciousActivity() {
        logger.debug("Running fraud detection checks");
        
        try {
            // Get recent payments for analysis
            List<Payment> recentPayments = paymentService.getRecentPayments();
            
            // Use the fraud detection service to filter suspicious payments
            return recentPayments.stream()
                    .filter(payment -> {
                        // Apply multiple fraud detection rules
                        boolean isSuspicious = fraudDetectionService.isSuspiciousPayment(payment);
                        
                        // Additional check for unusually large payments
                        boolean isUnusuallyLarge = fraudDetectionService.isUnusuallyLargeAmount(
                                payment.getOrder().getCustomer().getId(), 
                                payment.getAmount());
                        
                        // Check for multiple failed payment attempts
                        boolean hasMultipleFailedAttempts = fraudDetectionService
                                .hasMultipleFailedAttempts(payment.getOrder().getId());
                        
                        return isSuspicious || isUnusuallyLarge || hasMultipleFailedAttempts;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error during suspicious activity detection", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Generates a fraud alert for a suspicious payment.
     * 
     * @param payment The suspicious payment transaction
     * @param riskScore The calculated risk score (0.0 to 1.0)
     */
    public void generateFraudAlert(Payment payment, double riskScore) {
        logger.warn("FRAUD ALERT: Payment {} has a risk score of {}", payment.getId(), riskScore);
        
        try {
            // Record the fraud alert
            fraudDetectionService.recordFraudAlert(payment, riskScore);
            
            // Send notification to appropriate channels
            String alertMessage = String.format(
                    "Suspicious payment detected: PaymentID=%s, OrderID=%s, CustomerID=%s, Amount=%s, Risk Score=%s",
                    payment.getId(),
                    payment.getOrder().getId(),
                    payment.getOrder().getCustomer().getId(),
                    payment.getAmount(),
                    riskScore);
            
            fraudDetectionService.sendFraudAlert(alertMessage);
            
            // TODO: Implement integration with external fraud monitoring systems
            
        } catch (Exception e) {
            logger.error("Failed to generate fraud alert for payment {}", payment.getId(), e);
        }
    }
    
    /**
     * Tracks payment patterns for a specific customer to establish baseline behavior.
     * 
     * @param customerId The customer ID to track
     */
    public void trackPaymentPatterns(Long customerId) {
        logger.debug("Tracking payment patterns for customer {}", customerId);
        
        try {
            // Get customer's payment history
            List<Payment> customerPayments = paymentService.getPaymentsByCustomerId(customerId);
            
            // Extract payment timestamps and update the tracking map
            List<LocalDateTime> paymentTimestamps = customerPayments.stream()
                    .map(Payment::getPaymentDate)
                    .collect(Collectors.toList());
            
            // Store or update customer's payment pattern
            customerPaymentPatterns.put(customerId, paymentTimestamps);
            
            // Analyze payment frequency and patterns
            if (paymentTimestamps.size() > 1) {
                // Calculate time differences between payments to establish patterns
                // This is a simplified example - real implementation would be more sophisticated
                
                // TODO: Implement more advanced pattern recognition algorithms
                logger.info("Customer {} has {} recorded payments in the system", 
                        customerId, paymentTimestamps.size());
            }
        } catch (Exception e) {
            logger.error("Error tracking payment patterns for customer {}", customerId, e);
        }
    }
}