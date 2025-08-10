package com.gradlemedium201.webservices.dto.order;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.Valid;

/**
 * Request DTO for creating new orders with shipping and billing information.
 * This class represents the data structure needed to process a new order
 * in the e-commerce system.
 */
public class OrderCreateRequest {

    @NotNull(message = "Shipping address is required")
    @Valid
    private AddressRequest shippingAddress;

    @NotNull(message = "Billing address is required")
    @Valid
    private AddressRequest billingAddress;

    @NotBlank(message = "Payment method is required")
    private String paymentMethod;

    private String specialInstructions;

    /**
     * Default constructor
     */
    public OrderCreateRequest() {
    }

    /**
     * Full constructor for OrderCreateRequest
     * 
     * @param shippingAddress Shipping address information
     * @param billingAddress Billing address information
     * @param paymentMethod Payment method (CARD, PAYPAL, etc.)
     * @param specialInstructions Special delivery instructions
     */
    public OrderCreateRequest(AddressRequest shippingAddress, AddressRequest billingAddress,
                             String paymentMethod, String specialInstructions) {
        this.shippingAddress = shippingAddress;
        this.billingAddress = billingAddress;
        this.paymentMethod = paymentMethod;
        this.specialInstructions = specialInstructions;
    }

    /**
     * Get shipping address
     * 
     * @return The shipping address information
     */
    public AddressRequest getShippingAddress() {
        return shippingAddress;
    }

    /**
     * Set shipping address
     * 
     * @param shippingAddress The shipping address information
     */
    public void setShippingAddress(AddressRequest shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    /**
     * Get billing address
     * 
     * @return The billing address information
     */
    public AddressRequest getBillingAddress() {
        return billingAddress;
    }

    /**
     * Set billing address
     * 
     * @param billingAddress The billing address information
     */
    public void setBillingAddress(AddressRequest billingAddress) {
        this.billingAddress = billingAddress;
    }

    /**
     * Get payment method
     * 
     * @return The payment method (CARD, PAYPAL, etc.)
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Set payment method
     * 
     * @param paymentMethod The payment method (CARD, PAYPAL, etc.)
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Get special instructions
     * 
     * @return Special delivery instructions
     */
    public String getSpecialInstructions() {
        return specialInstructions;
    }

    /**
     * Set special instructions
     * 
     * @param specialInstructions Special delivery instructions
     */
    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    @Override
    public String toString() {
        return "OrderCreateRequest{" +
                "shippingAddress=" + shippingAddress +
                ", billingAddress=" + billingAddress +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", specialInstructions='" + specialInstructions + '\'' +
                '}';
    }
}