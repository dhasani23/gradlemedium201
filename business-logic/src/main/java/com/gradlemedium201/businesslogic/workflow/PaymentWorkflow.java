package com.gradlemedium201.businesslogic.workflow;

import com.gradlemedium201.businesslogic.processor.PaymentProcessor;
import com.gradlemedium201.businesslogic.service.PaymentService;
import com.gradlemedium201.datamodel.entity.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Workflow manager for payment processing including payment authorization,
 * capture, settlement, and refund workflows.
 * 
 * This class orchestrates the complete payment lifecycle from authorization to settlement
 * and handles refund scenarios.
 */
@Component
public class PaymentWorkflow {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentWorkflow.class);
    
    private final PaymentService paymentService;
    private final PaymentProcessor paymentProcessor;
    
    /**
     * Constructor with dependencies injected.
     * 
     * @param paymentService service for payment operations
     * @param paymentProcessor processor for payment transactions
     */
    @Autowired
    public PaymentWorkflow(PaymentService paymentService, PaymentProcessor paymentProcessor) {
        this.paymentService = paymentService;
        this.paymentProcessor = paymentProcessor;
    }
    
    /**
     * Process complete payment workflow from authorization to settlement.
     * 
     * @param payment the payment to process
     * @return PaymentResult containing the result of payment processing
     */
    @Transactional
    public PaymentResult processPaymentFlow(Payment payment) {
        logger.info("Starting payment workflow for order: {}", 
                payment.getOrder() != null ? payment.getOrder().getId() : "N/A");
        
        try {
            // Step 1: Authorize payment
            boolean isAuthorized = authorizePayment(payment);
            if (!isAuthorized) {
                logger.error("Payment authorization failed for order: {}", 
                        payment.getOrder() != null ? payment.getOrder().getId() : "N/A");
                return new PaymentResult(false, null, "Payment authorization failed");
            }
            
            // Step 2: Capture the authorized payment
            boolean isCaptured = capturePayment(payment.getId());
            if (!isCaptured) {
                logger.error("Payment capture failed for order: {}", 
                        payment.getOrder() != null ? payment.getOrder().getId() : "N/A");
                return new PaymentResult(false, null, "Payment capture failed");
            }
            
            // Step 3: Settle the captured payment
            boolean isSettled = settlePayment(payment.getId());
            if (!isSettled) {
                logger.error("Payment settlement failed for order: {}", 
                        payment.getOrder() != null ? payment.getOrder().getId() : "N/A");
                return new PaymentResult(false, null, "Payment settlement failed");
            }
            
            // Return successful result with transaction ID
            String transactionId = payment.getTransactionId();
            logger.info("Payment workflow completed successfully. Transaction ID: {}", transactionId);
            return new PaymentResult(true, transactionId, null);
            
        } catch (Exception e) {
            logger.error("Error in payment workflow", e);
            return new PaymentResult(false, null, "Payment workflow error: " + e.getMessage());
        }
    }
    
    /**
     * Authorize payment transaction.
     * 
     * @param payment the payment to authorize
     * @return true if authorization successful, false otherwise
     */
    public boolean authorizePayment(Payment payment) {
        logger.info("Authorizing payment for order: {}", 
                payment.getOrder() != null ? payment.getOrder().getId() : "N/A");
        
        try {
            // Use payment service to handle authorization
            boolean isAuthorized = paymentService.authorizePayment(payment);
            
            if (isAuthorized) {
                logger.info("Payment authorized successfully");
            } else {
                logger.error("Payment authorization failed");
            }
            
            return isAuthorized;
        } catch (Exception e) {
            logger.error("Error during payment authorization", e);
            return false;
        }
    }
    
    /**
     * Capture previously authorized payment.
     * 
     * @param paymentId ID of the payment to capture
     * @return true if capture successful, false otherwise
     */
    @Transactional
    public boolean capturePayment(Long paymentId) {
        logger.info("Capturing payment ID: {}", paymentId);
        
        try {
            // Retrieve payment entity
            Optional<Payment> paymentOpt = paymentService.findPaymentById(paymentId);
            if (!paymentOpt.isPresent()) {
                logger.error("Payment not found with ID: {}", paymentId);
                return false;
            }
            
            Payment payment = paymentOpt.get();
            
            // Verify payment is in AUTHORIZED state
            if (!"AUTHORIZED".equals(payment.getStatus())) {
                logger.error("Cannot capture payment that is not in AUTHORIZED state. Current status: {}", 
                        payment.getStatus());
                return false;
            }
            
            // Execute capture through payment processor
            boolean captured = paymentProcessor.capturePayment(payment.getTransactionId(), payment.getAmount());
            
            if (captured) {
                // Update payment status to CAPTURED
                payment.setStatus("CAPTURED");
                paymentService.updatePayment(payment);
                logger.info("Payment captured successfully");
                return true;
            } else {
                logger.error("Payment capture failed");
                return false;
            }
        } catch (Exception e) {
            logger.error("Error during payment capture", e);
            return false;
        }
    }
    
    /**
     * Settle captured payment - finalize the payment transaction.
     * 
     * @param paymentId ID of the payment to settle
     * @return true if settlement successful, false otherwise
     */
    @Transactional
    public boolean settlePayment(Long paymentId) {
        logger.info("Settling payment ID: {}", paymentId);
        
        try {
            // Retrieve payment entity
            Optional<Payment> paymentOpt = paymentService.findPaymentById(paymentId);
            if (!paymentOpt.isPresent()) {
                logger.error("Payment not found with ID: {}", paymentId);
                return false;
            }
            
            Payment payment = paymentOpt.get();
            
            // Verify payment is in CAPTURED state
            if (!"CAPTURED".equals(payment.getStatus())) {
                logger.error("Cannot settle payment that is not in CAPTURED state. Current status: {}", 
                        payment.getStatus());
                return false;
            }
            
            // Execute settlement through payment processor
            boolean settled = paymentProcessor.settlePayment(payment.getTransactionId());
            
            if (settled) {
                // Update payment status to COMPLETED
                payment.setStatus("COMPLETED");
                paymentService.updatePayment(payment);
                logger.info("Payment settled successfully");
                
                // TODO: Trigger any post-settlement processes like invoicing or notifications
                
                return true;
            } else {
                logger.error("Payment settlement failed");
                return false;
            }
        } catch (Exception e) {
            logger.error("Error during payment settlement", e);
            return false;
        }
    }
    
    /**
     * Process payment refund.
     * 
     * @param paymentId ID of the payment to refund
     * @param refundAmount amount to refund
     * @return RefundResult containing the result of refund processing
     */
    @Transactional
    public RefundResult processRefund(Long paymentId, BigDecimal refundAmount) {
        logger.info("Processing refund for payment ID: {}, amount: {}", paymentId, refundAmount);
        
        try {
            // Verify refund amount is valid
            if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
                return new RefundResult(false, null, "Refund amount must be positive");
            }
            
            // Retrieve payment entity
            Optional<Payment> paymentOpt = paymentService.findPaymentById(paymentId);
            if (!paymentOpt.isPresent()) {
                return new RefundResult(false, null, "Payment not found with ID: " + paymentId);
            }
            
            Payment payment = paymentOpt.get();
            
            // Verify payment can be refunded
            if (!"COMPLETED".equals(payment.getStatus()) && !"SETTLED".equals(payment.getStatus())) {
                return new RefundResult(false, null, 
                        "Cannot refund payment with status: " + payment.getStatus());
            }
            
            // Verify refund amount doesn't exceed payment amount
            if (refundAmount.compareTo(payment.getAmount()) > 0) {
                return new RefundResult(false, null, 
                        "Refund amount cannot be greater than payment amount");
            }
            
            // Process refund through payment processor
            boolean refunded = paymentProcessor.refundPayment(
                    payment.getTransactionId(), refundAmount);
            
            if (refunded) {
                // Generate refund ID
                String refundId = "REF-" + UUID.randomUUID().toString().substring(0, 8);
                
                // Update payment status
                // FIXME: Implement partial refund tracking
                if (refundAmount.compareTo(payment.getAmount()) == 0) {
                    payment.setStatus("REFUNDED");
                } else {
                    payment.setStatus("PARTIALLY_REFUNDED");
                    // TODO: Store original and refunded amounts separately
                }
                
                payment.setReference("Refund ID: " + refundId);
                paymentService.updatePayment(payment);
                
                logger.info("Refund processed successfully. Refund ID: {}", refundId);
                return new RefundResult(true, refundId, null);
            } else {
                logger.error("Refund processing failed");
                return new RefundResult(false, null, "Refund processing failed");
            }
            
        } catch (Exception e) {
            logger.error("Error during refund processing", e);
            return new RefundResult(false, null, "Refund error: " + e.getMessage());
        }
    }
    
    /**
     * Result class for payment processing operations.
     */
    public static class PaymentResult {
        private final boolean successful;
        private final String transactionId;
        private final String errorMessage;
        
        public PaymentResult(boolean successful, String transactionId, String errorMessage) {
            this.successful = successful;
            this.transactionId = transactionId;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccessful() {
            return successful;
        }
        
        public String getTransactionId() {
            return transactionId;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }
    
    /**
     * Result class for refund processing operations.
     */
    public static class RefundResult {
        private final boolean successful;
        private final String refundId;
        private final String errorMessage;
        
        public RefundResult(boolean successful, String refundId, String errorMessage) {
            this.successful = successful;
            this.refundId = refundId;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccessful() {
            return successful;
        }
        
        public String getRefundId() {
            return refundId;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }
}