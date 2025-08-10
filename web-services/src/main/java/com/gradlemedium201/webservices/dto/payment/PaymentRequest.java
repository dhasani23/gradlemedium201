package com.gradlemedium201.webservices.dto.payment;

import com.gradlemedium201.webservices.dto.order.AddressRequest;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Request DTO for payment processing with encrypted payment details.
 * This class contains all necessary information to process a payment for an order
 * including encrypted card token for secure payment processing.
 */
public class PaymentRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Payment method is required")
    private String paymentMethod;

    @NotNull(message = "Card token is required")
    private String cardToken;

    @Valid
    @NotNull(message = "Billing address is required")
    private AddressRequest billingAddress;

    /**
     * Default constructor
     */
    public PaymentRequest() {
    }

    /**
     * Parameterized constructor with all fields
     *
     * @param orderId Order ID for payment
     * @param amount Payment amount
     * @param paymentMethod Payment method type
     * @param cardToken Encrypted card token
     * @param billingAddress Billing address for payment
     */
    public PaymentRequest(Long orderId, BigDecimal amount, String paymentMethod,
                         String cardToken, AddressRequest billingAddress) {
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.cardToken = cardToken;
        this.billingAddress = billingAddress;
    }

    /**
     * Get order ID
     * @return Order ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Set order ID
     * @param orderId Order ID
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Get payment amount
     * @return Payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Set payment amount
     * @param amount Payment amount
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Get payment method type
     * @return Payment method type
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Set payment method type
     * @param paymentMethod Payment method type
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Get encrypted card token
     * @return Encrypted card token
     */
    public String getCardToken() {
        return cardToken;
    }

    /**
     * Set encrypted card token
     * @param cardToken Encrypted card token
     */
    public void setCardToken(String cardToken) {
        this.cardToken = cardToken;
    }

    /**
     * Get billing address for payment
     * @return Billing address
     */
    public AddressRequest getBillingAddress() {
        return billingAddress;
    }

    /**
     * Set billing address for payment
     * @param billingAddress Billing address
     */
    public void setBillingAddress(AddressRequest billingAddress) {
        this.billingAddress = billingAddress;
    }

    @Override
    public String toString() {
        // For security, we don't include the cardToken in toString
        return "PaymentRequest{" +
                "orderId=" + orderId +
                ", amount=" + amount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", cardToken='[MASKED]'" +
                ", billingAddress=" + billingAddress +
                '}';
    }
}