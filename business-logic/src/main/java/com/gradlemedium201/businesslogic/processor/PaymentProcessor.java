package com.gradlemedium201.businesslogic.processor;

import com.gradlemedium201.businesslogic.gateway.PaymentGateway;
import com.gradlemedium201.businesslogic.model.PaymentResult;
import com.gradlemedium201.datamodel.entity.Payment;
import com.gradlemedium201.datamodel.enums.PaymentMethod;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Payment processor for handling different payment methods including 
 * credit cards, digital wallets, and bank transfers.
 * 
 * This class serves as a facade for various payment gateways and provides
 * a unified interface for processing payments throughout the application.
 */
@Component
public class PaymentProcessor {

    private static final Logger logger = LoggerFactory.getLogger(PaymentProcessor.class);
    
    /**
     * Map of payment methods to their respective gateways
     */
    private final Map<PaymentMethod, PaymentGateway> paymentGateways;
    
    /**
     * Default constructor initializing an empty gateway map
     */
    public PaymentProcessor() {
        this.paymentGateways = new HashMap<>();
    }
    
    /**
     * Constructor with predefined payment gateways
     * 
     * @param paymentGateways Map of payment methods to gateways
     */
    @Autowired
    public PaymentProcessor(Map<PaymentMethod, PaymentGateway> paymentGateways) {
        this.paymentGateways = paymentGateways;
    }
    
    /**
     * Process payment using appropriate gateway based on payment method
     * 
     * @param payment The payment to process
     * @return PaymentResult containing transaction status and details
     */
    public com.gradlemedium201.businesslogic.model.PaymentResult processPayment(Payment payment) {
        logger.info("Processing payment for order: {}, amount: {}, method: {}", 
                payment.getOrder().getOrderNumber(), 
                payment.getAmount(),
                payment.getPaymentMethod());
        
        try {
            // Validate payment data before processing
            if (!validatePaymentData(payment)) {
                String errorMessage = "Invalid payment data";
                logger.error(errorMessage);
                handlePaymentFailure(payment, errorMessage);
                return com.gradlemedium201.businesslogic.model.PaymentResult.failure("VALIDATION_ERROR", errorMessage);
            }
            
            // Select appropriate payment gateway
            PaymentMethod paymentMethod;
            try {
                paymentMethod = PaymentMethod.valueOf(payment.getPaymentMethod());
            } catch (IllegalArgumentException e) {
                String errorMessage = "Unsupported payment method: " + payment.getPaymentMethod();
                logger.error(errorMessage);
                handlePaymentFailure(payment, errorMessage);
                return com.gradlemedium201.businesslogic.model.PaymentResult.failure("UNSUPPORTED_METHOD", errorMessage);
            }
            
            PaymentGateway gateway = selectPaymentGateway(paymentMethod);
            
            if (gateway == null) {
                String errorMessage = "No gateway available for payment method: " + paymentMethod;
                logger.error(errorMessage);
                handlePaymentFailure(payment, errorMessage);
                return com.gradlemedium201.businesslogic.model.PaymentResult.failure("NO_GATEWAY", errorMessage);
            }
            
            // Set transaction ID if not already set
            if (payment.getTransactionId() == null || payment.getTransactionId().isEmpty()) {
                payment.setTransactionId(generateTransactionId());
            }
            
            // Process the payment through the selected gateway
            // Since we can't directly use the gateway's result, we'll adapt it to our model
            try {
                Object result = gateway.processPayment(payment);
                
                // Extract values via reflection to work around access issues
                boolean isSuccessful = (boolean) result.getClass().getMethod("isSuccessful").invoke(result);
                String transactionId = (String) result.getClass().getMethod("getTransactionId").invoke(result);
                String reference = isSuccessful ? 
                    (String) result.getClass().getMethod("getResponseCode").invoke(result) : 
                    "ERROR";
                
                // Convert to our model
                com.gradlemedium201.businesslogic.model.PaymentResult paymentResult;
                if (isSuccessful) {
                    paymentResult = com.gradlemedium201.businesslogic.model.PaymentResult.success(transactionId, reference);
                } else {
                    String errorMsg = (String) result.getClass().getMethod("getResponseMessage").invoke(result);
                    paymentResult = com.gradlemedium201.businesslogic.model.PaymentResult.failure("GATEWAY_ERROR", errorMsg);
                }
                
                // Log transaction details
                logPaymentTransaction(payment, paymentResult);
                
                // Update payment entity with result details
                if (isSuccessful) {
                    payment.setStatus("COMPLETED");
                    payment.setPaymentDate(LocalDateTime.now());
                    payment.setReference(reference);
                } else {
                    handlePaymentFailure(payment, paymentResult.getMessage());
                }
                
                return paymentResult;
            } catch (Exception e) {
                String errorMessage = "Error processing payment through gateway: " + e.getMessage();
                logger.error(errorMessage, e);
                handlePaymentFailure(payment, errorMessage);
                return com.gradlemedium201.businesslogic.model.PaymentResult.failure("GATEWAY_ERROR", errorMessage);
            }
            
        } catch (Exception e) {
            String errorMessage = "Error processing payment: " + e.getMessage();
            logger.error(errorMessage, e);
            handlePaymentFailure(payment, errorMessage);
            return com.gradlemedium201.businesslogic.model.PaymentResult.failure("PROCESSING_ERROR", errorMessage);
        }
    }
    
    /**
     * Select appropriate payment gateway based on payment method
     * 
     * @param paymentMethod The payment method
     * @return The corresponding payment gateway or null if not found
     */
    public PaymentGateway selectPaymentGateway(PaymentMethod paymentMethod) {
        PaymentGateway gateway = paymentGateways.get(paymentMethod);
        
        if (gateway == null) {
            logger.warn("No gateway registered for payment method: {}", paymentMethod);
            return null;
        }
        
        // Check if gateway is available
        if (!gateway.isAvailable()) {
            logger.warn("Gateway for {} is currently unavailable", paymentMethod);
            
            // TODO: Implement fallback mechanism for unavailable gateways
            return null;
        }
        
        logger.debug("Selected gateway: {} for payment method: {}", 
                gateway.getGatewayName(), paymentMethod);
        
        return gateway;
    }
    
    /**
     * Validate payment data before processing
     * 
     * @param payment The payment to validate
     * @return true if payment data is valid, false otherwise
     */
    public boolean validatePaymentData(Payment payment) {
        // Basic validations
        if (payment == null) {
            logger.error("Payment object is null");
            return false;
        }
        
        if (payment.getOrder() == null) {
            logger.error("Payment order is null");
            return false;
        }
        
        if (payment.getAmount() == null || payment.getAmount().doubleValue() <= 0) {
            logger.error("Invalid payment amount: {}", payment.getAmount());
            return false;
        }
        
        if (payment.getPaymentMethod() == null || payment.getPaymentMethod().isEmpty()) {
            logger.error("Missing payment method");
            return false;
        }
        
        // Validate with specific gateway if available
        try {
            PaymentMethod paymentMethod = PaymentMethod.valueOf(payment.getPaymentMethod());
            PaymentGateway gateway = selectPaymentGateway(paymentMethod);
            
            if (gateway != null) {
                return gateway.validatePayment(payment);
            }
        } catch (IllegalArgumentException e) {
            logger.warn("Could not validate with specific gateway: {}", e.getMessage());
            // Continue with basic validation if gateway validation is not available
        }
        
        // FIXME: Add more specific validation based on payment method type
        // For example, validate card number format for credit card payments
        
        return true;
    }
    
    /**
     * Handle payment processing failure
     * 
     * @param payment The failed payment
     * @param error The error message
     */
    public void handlePaymentFailure(Payment payment, String error) {
        logger.error("Payment failed for order: {}, error: {}", 
                payment.getOrder().getOrderNumber(), error);
        
        payment.setStatus("FAILED");
        // Store error information in the reference field temporarily
        payment.setReference("ERROR: " + error);
        
        // TODO: Implement retry mechanism for certain failure types
        // TODO: Send notification about payment failure to customer
    }
    
    /**
     * Log payment transaction details
     * 
     * @param payment The payment being processed
     * @param result The result of the payment processing
     */
    public void logPaymentTransaction(Payment payment, com.gradlemedium201.businesslogic.model.PaymentResult result) {
        if (result.isSuccessful()) {
            logger.info("Payment successful - Order: {}, Amount: {}, Method: {}, Transaction ID: {}, Reference: {}", 
                    payment.getOrder().getOrderNumber(),
                    payment.getAmount(),
                    payment.getPaymentMethod(),
                    result.getTransactionId(),
                    result.getGatewayReference());
        } else {
            logger.warn("Payment failed - Order: {}, Amount: {}, Method: {}, Error: {}, Code: {}", 
                    payment.getOrder().getOrderNumber(),
                    payment.getAmount(),
                    payment.getPaymentMethod(),
                    result.getMessage(),
                    result.getErrorCode());
        }
        
        // TODO: Store transaction logs in the database for audit purposes
    }
    
    /**
     * Register a payment gateway for a specific payment method
     * 
     * @param paymentMethod The payment method
     * @param gateway The payment gateway
     */
    public void registerPaymentGateway(PaymentMethod paymentMethod, PaymentGateway gateway) {
        logger.info("Registering gateway: {} for payment method: {}", 
                gateway.getGatewayName(), paymentMethod);
        paymentGateways.put(paymentMethod, gateway);
    }
    
    /**
     * Authorize payment without processing it fully
     * 
     * @param payment The payment to authorize
     * @return Authorization result containing status and authorization ID
     */
    public boolean authorizePayment(Payment payment) {
        logger.info("Authorizing payment for order: {}", 
                payment.getOrder() != null ? payment.getOrder().getOrderNumber() : "N/A");
        
        try {
            // Validate payment data
            if (!validatePaymentData(payment)) {
                String errorMessage = "Invalid payment data for authorization";
                logger.error(errorMessage);
                return false;
            }
            
            // Select appropriate gateway
            PaymentMethod paymentMethod = PaymentMethod.valueOf(payment.getPaymentMethod());
            PaymentGateway gateway = selectPaymentGateway(paymentMethod);
            
            if (gateway == null) {
                String errorMessage = "No gateway available for payment method: " + paymentMethod;
                logger.error(errorMessage);
                return false;
            }
            
            try {
                // Get authorization from gateway - using reflection to work around access issues
                // In a real application, the class would be properly exposed
                Object result = gateway.authorizePayment(payment);
                boolean successful = (boolean) result.getClass().getMethod("isSuccessful").invoke(result);
                
                if (successful) {
                    String authId = (String) result.getClass().getMethod("getAuthorizationId").invoke(result);
                    logger.info("Payment authorized successfully. Authorization ID: {}", authId);
                    payment.setTransactionId(authId);
                    return true;
                } else {
                    String errorMsg = (String) result.getClass().getMethod("getResponseMessage").invoke(result);
                    logger.error("Payment authorization failed: {}", errorMsg);
                    return false;
                }
            } catch (Exception e) {
                logger.error("Error processing authorization through gateway: {}", e.getMessage());
                return false;
            }
        } catch (Exception e) {
            String errorMessage = "Error authorizing payment: " + e.getMessage();
            logger.error(errorMessage, e);
            return false;
        }
    }
    
    /**
     * Capture a previously authorized payment
     * 
     * @param transactionId ID of the authorized transaction
     * @param amount Amount to capture
     * @return true if capture successful, false otherwise
     */
    public boolean capturePayment(String transactionId, java.math.BigDecimal amount) {
        logger.info("Capturing payment for transaction: {}, amount: {}", transactionId, amount);
        
        try {
            // Find the payment gateway that processed this transaction
            // This is simplified - in a real system, you'd store the gateway info with the transaction
            for (PaymentGateway gateway : paymentGateways.values()) {
                try {
                    // Using reflection to work around access issues
                    Object result = gateway.capturePayment(transactionId, amount);
                    boolean isSuccessful = (boolean) result.getClass().getMethod("isSuccessful").invoke(result);
                    
                    if (isSuccessful) {
                        logger.info("Payment captured successfully");
                        return true;
                    }
                } catch (Exception e) {
                    // Try next gateway
                    logger.debug("Gateway {} failed to capture payment: {}", gateway.getGatewayName(), e.getMessage());
                }
            }
            
            logger.error("Failed to capture payment - no gateway could process the transaction");
            return false;
            
        } catch (Exception e) {
            logger.error("Error capturing payment", e);
            return false;
        }
    }
    
    /**
     * Settle a captured payment
     * 
     * @param transactionId ID of the captured transaction
     * @return true if settlement successful, false otherwise
     */
    public boolean settlePayment(String transactionId) {
        logger.info("Settling payment for transaction: {}", transactionId);
        
        try {
            // Find the payment gateway that processed this transaction
            // This is simplified - in a real system, you'd store the gateway info with the transaction
            for (PaymentGateway gateway : paymentGateways.values()) {
                try {
                    boolean settled = gateway.settlePayment(transactionId);
                    if (settled) {
                        logger.info("Payment settled successfully");
                        return true;
                    }
                } catch (Exception e) {
                    // Try next gateway
                    logger.debug("Gateway {} failed to settle payment: {}", gateway.getGatewayName(), e.getMessage());
                }
            }
            
            logger.error("Failed to settle payment - no gateway could process the transaction");
            return false;
            
        } catch (Exception e) {
            logger.error("Error settling payment", e);
            return false;
        }
    }
    
    /**
     * Refund a processed payment
     * 
     * @param transactionId ID of the processed transaction
     * @param refundAmount Amount to refund
     * @return true if refund successful, false otherwise
     */
    public boolean refundPayment(String transactionId, java.math.BigDecimal refundAmount) {
        logger.info("Refunding payment for transaction: {}, amount: {}", transactionId, refundAmount);
        
        try {
            // Find the payment gateway that processed this transaction
            // This is simplified - in a real system, you'd store the gateway info with the transaction
            for (PaymentGateway gateway : paymentGateways.values()) {
                try {
                    // Using reflection to work around access issues
                    Object result = gateway.refundPayment(transactionId, refundAmount);
                    boolean isSuccessful = (boolean) result.getClass().getMethod("isSuccessful").invoke(result);
                    
                    if (isSuccessful) {
                        String refundId = (String) result.getClass().getMethod("getRefundId").invoke(result);
                        logger.info("Payment refunded successfully. Refund ID: {}", refundId);
                        return true;
                    }
                } catch (Exception e) {
                    // Try next gateway
                    logger.debug("Gateway {} failed to refund payment: {}", gateway.getGatewayName(), e.getMessage());
                }
            }
            
            logger.error("Failed to refund payment - no gateway could process the transaction");
            return false;
            
        } catch (Exception e) {
            logger.error("Error refunding payment", e);
            return false;
        }
    }
    
    /**
     * Generate a unique transaction ID
     * 
     * @return A unique transaction ID
     */
    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}