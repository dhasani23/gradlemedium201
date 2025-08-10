package com.gradlemedium201.businesslogic.gateway;

import com.gradlemedium201.datamodel.entity.Payment;
import java.math.BigDecimal;

/**
 * Gateway interface for payment processing with external payment providers.
 * Defines standard operations for payment processing, authorization, capture,
 * refund, and void transactions. Implementation classes will connect to specific
 * payment providers like credit card processors, digital wallets, or bank transfer systems.
 * 
 * @since 1.0
 */
public interface PaymentGateway {
    
    /**
     * Process a complete payment transaction.
     * This method handles the full payment lifecycle including authorization and capture
     * in a single operation. Use this for immediate payment processing.
     * 
     * @param payment The payment entity containing all necessary information for processing
     * @return PaymentResult containing transaction ID, status, and any provider-specific response codes
     * @throws IllegalArgumentException if the payment details are invalid
     * @throws PaymentProcessingException if there is an issue with the payment processor
     */
    PaymentResult processPayment(Payment payment);
    
    /**
     * Authorize a payment transaction without capturing funds.
     * This is typically used in two-step payment flows where authorization happens
     * at order placement, but funds are only captured when the order is fulfilled.
     * 
     * @param payment The payment entity containing all necessary authorization information
     * @return AuthorizationResult containing the authorization ID, status, and expiration time
     * @throws IllegalArgumentException if the payment details are invalid
     * @throws PaymentProcessingException if there is an issue with the payment processor
     */
    AuthorizationResult authorizePayment(Payment payment);
    
    /**
     * Capture a previously authorized payment.
     * This method completes a pre-authorized transaction by capturing the specified amount.
     * The captured amount can be less than or equal to the authorized amount.
     * 
     * @param authorizationId The ID of the previously authorized transaction
     * @param amount The amount to capture, must be less than or equal to the authorized amount
     * @return CaptureResult containing the transaction ID, status, and captured amount
     * @throws IllegalArgumentException if the amount exceeds the authorized amount
     * @throws PaymentProcessingException if there is an issue with the payment processor
     */
    CaptureResult capturePayment(String authorizationId, BigDecimal amount);
    
    /**
     * Refund a processed payment transaction.
     * This method returns funds to the customer for a previously processed payment.
     * The refund amount can be partial or full.
     * 
     * @param transactionId The ID of the original payment transaction
     * @param refundAmount The amount to be refunded
     * @return RefundResult containing the refund ID, status, and refunded amount
     * @throws IllegalArgumentException if the refund amount exceeds the original payment
     * @throws PaymentProcessingException if there is an issue with the payment processor
     */
    RefundResult refundPayment(String transactionId, BigDecimal refundAmount);
    
    /**
     * Void a payment transaction.
     * This method cancels a payment that has been authorized but not yet captured or settled.
     * Once a payment has been settled, it must be refunded instead of voided.
     * 
     * @param transactionId The ID of the transaction to void
     * @return VoidResult containing the status and any provider-specific response
     * @throws IllegalArgumentException if the transaction ID is invalid
     * @throws PaymentProcessingException if the transaction cannot be voided
     */
    VoidResult voidPayment(String transactionId);
    
    /**
     * Check if the payment gateway is currently available for processing.
     * 
     * @return true if the gateway is available, false otherwise
     */
    boolean isAvailable();
    
    /**
     * Get the name of this payment gateway provider.
     * 
     * @return the gateway provider name
     */
    String getGatewayName();
    
    /**
     * Validate a payment without processing it.
     * This is used to check if a payment would be accepted before submitting it.
     * 
     * @param payment The payment entity to validate
     * @return true if the payment is valid, false otherwise
     */
    boolean validatePayment(Payment payment);
    
    /**
     * Settle a payment that has been previously authorized and captured.
     * This finalizes the payment transaction in the payment processor's system.
     * 
     * @param transactionId The ID of the transaction to settle
     * @return true if settlement was successful, false otherwise
     */
    boolean settlePayment(String transactionId);
}

/**
 * Result class for payment processing operations.
 * Contains details about the processed payment transaction.
 */
class PaymentResult {
    private boolean successful;
    private String transactionId;
    private String responseCode;
    private String responseMessage;
    private BigDecimal processedAmount;
    
    // Getters and setters
    
    public boolean isSuccessful() {
        return successful;
    }
    
    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public String getResponseCode() {
        return responseCode;
    }
    
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }
    
    public String getResponseMessage() {
        return responseMessage;
    }
    
    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }
    
    public BigDecimal getProcessedAmount() {
        return processedAmount;
    }
    
    public void setProcessedAmount(BigDecimal processedAmount) {
        this.processedAmount = processedAmount;
    }
}

/**
 * Result class for payment authorization operations.
 * Contains details about the authorized payment.
 */
class AuthorizationResult {
    private boolean successful;
    private String authorizationId;
    private String responseCode;
    private String responseMessage;
    private BigDecimal authorizedAmount;
    private long expirationTimeInSeconds;
    
    // Getters and setters
    
    public boolean isSuccessful() {
        return successful;
    }
    
    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }
    
    public String getAuthorizationId() {
        return authorizationId;
    }
    
    public void setAuthorizationId(String authorizationId) {
        this.authorizationId = authorizationId;
    }
    
    public String getResponseCode() {
        return responseCode;
    }
    
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }
    
    public String getResponseMessage() {
        return responseMessage;
    }
    
    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }
    
    public BigDecimal getAuthorizedAmount() {
        return authorizedAmount;
    }
    
    public void setAuthorizedAmount(BigDecimal authorizedAmount) {
        this.authorizedAmount = authorizedAmount;
    }
    
    public long getExpirationTimeInSeconds() {
        return expirationTimeInSeconds;
    }
    
    public void setExpirationTimeInSeconds(long expirationTimeInSeconds) {
        this.expirationTimeInSeconds = expirationTimeInSeconds;
    }
}

/**
 * Result class for payment capture operations.
 * Contains details about the captured payment.
 */
class CaptureResult {
    private boolean successful;
    private String transactionId;
    private String responseCode;
    private String responseMessage;
    private BigDecimal capturedAmount;
    
    // Getters and setters
    
    public boolean isSuccessful() {
        return successful;
    }
    
    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public String getResponseCode() {
        return responseCode;
    }
    
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }
    
    public String getResponseMessage() {
        return responseMessage;
    }
    
    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }
    
    public BigDecimal getCapturedAmount() {
        return capturedAmount;
    }
    
    public void setCapturedAmount(BigDecimal capturedAmount) {
        this.capturedAmount = capturedAmount;
    }
}

/**
 * Result class for payment refund operations.
 * Contains details about the refunded payment.
 */
class RefundResult {
    private boolean successful;
    private String refundId;
    private String responseCode;
    private String responseMessage;
    private BigDecimal refundedAmount;
    private String originalTransactionId;
    
    // Getters and setters
    
    public boolean isSuccessful() {
        return successful;
    }
    
    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }
    
    public String getRefundId() {
        return refundId;
    }
    
    public void setRefundId(String refundId) {
        this.refundId = refundId;
    }
    
    public String getResponseCode() {
        return responseCode;
    }
    
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }
    
    public String getResponseMessage() {
        return responseMessage;
    }
    
    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }
    
    public BigDecimal getRefundedAmount() {
        return refundedAmount;
    }
    
    public void setRefundedAmount(BigDecimal refundedAmount) {
        this.refundedAmount = refundedAmount;
    }
    
    public String getOriginalTransactionId() {
        return originalTransactionId;
    }
    
    public void setOriginalTransactionId(String originalTransactionId) {
        this.originalTransactionId = originalTransactionId;
    }
}

/**
 * Result class for payment void operations.
 * Contains details about the voided payment.
 */
class VoidResult {
    private boolean successful;
    private String responseCode;
    private String responseMessage;
    private String originalTransactionId;
    
    // Getters and setters
    
    public boolean isSuccessful() {
        return successful;
    }
    
    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }
    
    public String getResponseCode() {
        return responseCode;
    }
    
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }
    
    public String getResponseMessage() {
        return responseMessage;
    }
    
    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }
    
    public String getOriginalTransactionId() {
        return originalTransactionId;
    }
    
    public void setOriginalTransactionId(String originalTransactionId) {
        this.originalTransactionId = originalTransactionId;
    }
}

/**
 * Custom exception for payment processing errors.
 * Provides details about the payment processing failure.
 */
class PaymentProcessingException extends RuntimeException {
    private String errorCode;
    private String transactionId;
    
    /**
     * Constructor for payment processing exception.
     *
     * @param message The error message
     */
    public PaymentProcessingException(String message) {
        super(message);
    }
    
    /**
     * Constructor for payment processing exception with error code.
     *
     * @param message The error message
     * @param errorCode The provider-specific error code
     */
    public PaymentProcessingException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor for payment processing exception with cause.
     *
     * @param message The error message
     * @param cause The underlying cause
     */
    public PaymentProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructor for payment processing exception with error code and transaction ID.
     *
     * @param message The error message
     * @param errorCode The provider-specific error code
     * @param transactionId The transaction ID if available
     */
    public PaymentProcessingException(String message, String errorCode, String transactionId) {
        super(message);
        this.errorCode = errorCode;
        this.transactionId = transactionId;
    }
    
    /**
     * Gets the error code associated with this exception.
     *
     * @return The error code
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Gets the transaction ID associated with this exception.
     *
     * @return The transaction ID
     */
    public String getTransactionId() {
        return transactionId;
    }
}