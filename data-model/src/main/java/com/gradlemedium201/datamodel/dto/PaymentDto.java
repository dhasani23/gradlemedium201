package com.gradlemedium201.datamodel.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data transfer object for Payment entity with transaction details and security masking.
 * Represents payment information associated with an order in the system.
 */
public class PaymentDto implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long orderId;
    private String paymentMethod;
    private BigDecimal amount;
    private String maskedTransactionId;
    private String status;
    private LocalDateTime paymentDate;
    
    /**
     * Default constructor
     */
    public PaymentDto() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Full constructor for creating a PaymentDto with all fields
     * 
     * @param id Payment identifier
     * @param orderId Associated order ID
     * @param paymentMethod Payment method (e.g., CREDIT_CARD, PAYPAL)
     * @param amount Payment amount
     * @param maskedTransactionId Masked transaction ID for security
     * @param status Payment status (e.g., PENDING, COMPLETED, FAILED)
     * @param paymentDate Date and time when payment was made
     */
    public PaymentDto(Long id, Long orderId, String paymentMethod, BigDecimal amount,
                     String maskedTransactionId, String status, LocalDateTime paymentDate) {
        this.id = id;
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.maskedTransactionId = maskedTransactionId;
        this.status = status;
        this.paymentDate = paymentDate;
    }

    /**
     * Gets payment ID
     * 
     * @return the payment identifier
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets payment ID
     * 
     * @param id the payment identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets associated order ID
     * 
     * @return the order identifier
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets associated order ID
     * 
     * @param orderId the order identifier to set
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Gets payment method
     * 
     * @return the payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Sets payment method
     * 
     * @param paymentMethod the payment method to set
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Gets payment amount
     * 
     * @return the payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets payment amount
     * 
     * @param amount the payment amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Gets masked transaction ID
     * 
     * @return the masked transaction ID
     */
    public String getMaskedTransactionId() {
        return maskedTransactionId;
    }

    /**
     * Sets masked transaction ID
     * 
     * @param maskedTransactionId the masked transaction ID to set
     */
    public void setMaskedTransactionId(String maskedTransactionId) {
        this.maskedTransactionId = maskedTransactionId;
    }

    /**
     * Gets payment status
     * 
     * @return the payment status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets payment status
     * 
     * @param status the payment status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets payment date
     * 
     * @return the payment date
     */
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    /**
     * Sets payment date
     * 
     * @param paymentDate the payment date to set
     */
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    /**
     * Checks if payment was successful
     * 
     * @return true if payment status is "COMPLETED" or "SUCCESS", false otherwise
     */
    public boolean isSuccessful() {
        // FIXME: Consider adding proper validation for all possible successful statuses
        return status != null && (status.equals("COMPLETED") || status.equals("SUCCESS"));
    }
    
    /**
     * Creates a builder for PaymentDto
     * 
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * Builder pattern implementation for PaymentDto
     */
    public static class Builder {
        private Long id;
        private Long orderId;
        private String paymentMethod;
        private BigDecimal amount;
        private String maskedTransactionId;
        private String status;
        private LocalDateTime paymentDate;
        
        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder orderId(Long orderId) {
            this.orderId = orderId;
            return this;
        }
        
        public Builder paymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }
        
        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }
        
        public Builder maskedTransactionId(String maskedTransactionId) {
            this.maskedTransactionId = maskedTransactionId;
            return this;
        }
        
        public Builder status(String status) {
            this.status = status;
            return this;
        }
        
        public Builder paymentDate(LocalDateTime paymentDate) {
            this.paymentDate = paymentDate;
            return this;
        }
        
        public PaymentDto build() {
            return new PaymentDto(id, orderId, paymentMethod, amount, 
                                 maskedTransactionId, status, paymentDate);
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentDto that = (PaymentDto) o;
        return Objects.equals(id, that.id) && 
               Objects.equals(orderId, that.orderId) &&
               Objects.equals(maskedTransactionId, that.maskedTransactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, orderId, maskedTransactionId);
    }

    @Override
    public String toString() {
        // TODO: Implement proper masking of sensitive data in toString() method
        return "PaymentDto{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", amount=" + amount +
                ", maskedTransactionId='" + maskedTransactionId + '\'' +
                ", status='" + status + '\'' +
                ", paymentDate=" + paymentDate +
                '}';
    }
}