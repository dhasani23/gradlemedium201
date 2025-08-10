package com.gradlemedium201.businesslogic.model;

import java.time.LocalDateTime;

/**
 * Represents the result of a payment processing operation.
 * Contains information about transaction status, reference numbers,
 * and processing details needed for transaction logs and receipts.
 */
public class PaymentResult {
    private boolean successful;
    private String transactionId;
    private String gatewayReference;
    private String message;
    private LocalDateTime processingTime;
    private String errorCode;
    
    /**
     * Default constructor
     */
    public PaymentResult() {
        this.processingTime = LocalDateTime.now();
    }
    
    /**
     * Constructor for successful payment results
     * 
     * @param transactionId Transaction identifier
     * @param gatewayReference Reference from payment gateway
     */
    public PaymentResult(String transactionId, String gatewayReference) {
        this.successful = true;
        this.transactionId = transactionId;
        this.gatewayReference = gatewayReference;
        this.message = "Payment processed successfully";
        this.processingTime = LocalDateTime.now();
    }
    
    /**
     * Constructor for failed payment results
     * 
     * @param errorCode Error code from payment gateway
     * @param errorMessage Error message
     */
    public PaymentResult(String errorCode, boolean failed) {
        this.successful = false;
        this.errorCode = errorCode;
        this.message = "Payment failed: " + errorCode;
        this.processingTime = LocalDateTime.now();
    }
    
    /**
     * Constructor for failed payment results with custom message
     * 
     * @param errorCode Error code from payment gateway
     * @param errorMessage Error message
     */
    public PaymentResult(String errorCode, String errorMessage, boolean failed) {
        this.successful = false;
        this.errorCode = errorCode;
        this.message = errorMessage;
        this.processingTime = LocalDateTime.now();
    }
    
    /**
     * Creates a successful payment result
     * 
     * @param transactionId Transaction identifier
     * @param gatewayReference Reference from payment gateway
     * @return A new successful PaymentResult
     */
    public static PaymentResult success(String transactionId, String gatewayReference) {
        return new PaymentResult(transactionId, gatewayReference);
    }
    
    /**
     * Creates a failed payment result
     * 
     * @param errorCode Error code from payment gateway
     * @param message Error message
     * @return A new failed PaymentResult
     */
    public static PaymentResult failure(String errorCode, String message) {
        return new PaymentResult(errorCode, message, false);
    }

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

    public String getGatewayReference() {
        return gatewayReference;
    }

    public void setGatewayReference(String gatewayReference) {
        this.gatewayReference = gatewayReference;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    
    /**
     * Gets the error message (alias for getMessage for compatibility)
     * 
     * @return The error message
     */
    public String getErrorMessage() {
        return message;
    }

    public LocalDateTime getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(LocalDateTime processingTime) {
        this.processingTime = processingTime;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    @Override
    public String toString() {
        return "PaymentResult{" +
                "successful=" + successful +
                ", transactionId='" + transactionId + '\'' +
                ", gatewayReference='" + gatewayReference + '\'' +
                ", message='" + message + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", processingTime=" + processingTime +
                '}';
    }
}