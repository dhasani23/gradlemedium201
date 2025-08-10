package com.gradlemedium201.webservices.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for payment processing results and transaction details.
 * Contains information about the payment transaction including status,
 * amount, and processing details.
 */
public class PaymentResponse {

    private String transactionId;
    private Long orderId;
    private BigDecimal amount;
    private String status;
    private String paymentMethod;
    private LocalDateTime processedAt;
    private String failureReason;

    /**
     * Predefined payment status constants
     */
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_PENDING = "PENDING";

    /**
     * Default constructor
     */
    public PaymentResponse() {
    }

    /**
     * Parameterized constructor with all fields
     *
     * @param transactionId Payment transaction ID
     * @param orderId Related order ID
     * @param amount Payment amount
     * @param status Payment status (SUCCESS, FAILED, PENDING)
     * @param paymentMethod Payment method used
     * @param processedAt Payment processing timestamp
     * @param failureReason Reason for payment failure if applicable
     */
    public PaymentResponse(String transactionId, Long orderId, BigDecimal amount, 
                          String status, String paymentMethod, LocalDateTime processedAt, 
                          String failureReason) {
        this.transactionId = transactionId;
        this.orderId = orderId;
        this.amount = amount;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.processedAt = processedAt;
        this.failureReason = failureReason;
    }

    /**
     * Creates a successful payment response
     *
     * @param transactionId Payment transaction ID
     * @param orderId Related order ID
     * @param amount Payment amount
     * @param paymentMethod Payment method used
     * @return PaymentResponse with SUCCESS status
     */
    public static PaymentResponse createSuccessResponse(String transactionId, Long orderId,
                                                       BigDecimal amount, String paymentMethod) {
        return new PaymentResponse(
            transactionId,
            orderId,
            amount,
            STATUS_SUCCESS,
            paymentMethod,
            LocalDateTime.now(),
            null
        );
    }

    /**
     * Creates a failed payment response
     *
     * @param orderId Related order ID
     * @param amount Payment amount
     * @param paymentMethod Payment method used
     * @param failureReason Reason for payment failure
     * @return PaymentResponse with FAILED status
     */
    public static PaymentResponse createFailedResponse(Long orderId, BigDecimal amount,
                                                     String paymentMethod, String failureReason) {
        return new PaymentResponse(
            null, // No transaction ID for failed payments
            orderId,
            amount,
            STATUS_FAILED,
            paymentMethod,
            LocalDateTime.now(),
            failureReason
        );
    }

    /**
     * Check if payment was successful
     *
     * @return true if payment status is SUCCESS
     */
    public boolean isSuccessful() {
        return STATUS_SUCCESS.equals(this.status);
    }

    /**
     * Check if payment failed
     *
     * @return true if payment status is FAILED
     */
    public boolean isFailed() {
        return STATUS_FAILED.equals(this.status);
    }

    /**
     * Get transaction ID
     *
     * @return Payment transaction ID
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * Set transaction ID
     *
     * @param transactionId Payment transaction ID
     */
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    /**
     * Get order ID
     *
     * @return Related order ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Set order ID
     *
     * @param orderId Related order ID
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Get payment amount
     *
     * @return Payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Set payment amount
     *
     * @param amount Payment amount
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Get payment status
     *
     * @return Payment status (SUCCESS, FAILED, PENDING)
     */
    public String getStatus() {
        return status;
    }

    /**
     * Set payment status
     *
     * @param status Payment status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Get payment method used
     *
     * @return Payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Set payment method
     *
     * @param paymentMethod Payment method
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Get payment processing timestamp
     *
     * @return Processing timestamp
     */
    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    /**
     * Set payment processing timestamp
     *
     * @param processedAt Processing timestamp
     */
    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    /**
     * Get failure reason if applicable
     *
     * @return Reason for payment failure
     */
    public String getFailureReason() {
        return failureReason;
    }

    /**
     * Set failure reason
     *
     * @param failureReason Reason for payment failure
     */
    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    /**
     * Check if payment is in pending state
     *
     * @return true if payment status is PENDING
     */
    public boolean isPending() {
        return STATUS_PENDING.equals(this.status);
    }

    @Override
    public String toString() {
        return "PaymentResponse{" +
                "transactionId='" + transactionId + '\'' +
                ", orderId=" + orderId +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", processedAt=" + processedAt +
                ", failureReason='" + failureReason + '\'' +
                '}';
    }
}