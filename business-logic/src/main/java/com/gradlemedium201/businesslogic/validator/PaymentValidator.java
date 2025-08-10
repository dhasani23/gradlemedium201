package com.gradlemedium201.businesslogic.validator;

import com.gradlemedium201.commonutils.exception.ValidationException;
import com.gradlemedium201.commonutils.validation.ValidationUtils;
import com.gradlemedium201.datamodel.entity.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Validator class for payment validation including amount validation, 
 * payment method validation, and fraud detection
 */
@Component
public class PaymentValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentValidator.class);
    
    // Credit card number validation regex (supports major card formats)
    private static final Pattern CREDIT_CARD_PATTERN = 
            Pattern.compile("^(?:4[0-9]{12}(?:[0-9]{3})?|5[1-5][0-9]{14}|3[47][0-9]{13}|6(?:011|5[0-9]{2})[0-9]{12})$");
    
    // Expiry date validation regex (MM/YY format)
    private static final Pattern EXPIRY_DATE_PATTERN = Pattern.compile("^(0[1-9]|1[0-2])/([0-9]{2})$");
    
    // CVV validation regex (3-4 digits)
    private static final Pattern CVV_PATTERN = Pattern.compile("^[0-9]{3,4}$");
    
    // Minimum payment amount
    private static final BigDecimal MINIMUM_PAYMENT_AMOUNT = BigDecimal.ONE;
    
    // Maximum payment amount for regular transactions (configurable)
    private static final BigDecimal MAXIMUM_PAYMENT_AMOUNT = new BigDecimal("50000.00");

    // Valid payment methods
    private static final String[] VALID_PAYMENT_METHODS = {
            "CREDIT_CARD", "DEBIT_CARD", "PAYPAL", "BANK_TRANSFER", "DIGITAL_WALLET"
    };
    
    @Autowired
    private ValidationUtils validationUtils;
    
    /**
     * Validates complete payment data including amount, payment method, and fraud detection
     *
     * @param payment The payment object to validate
     * @return true if payment is valid, false otherwise
     * @throws ValidationException if payment validation fails
     */
    public boolean validatePaymentData(Payment payment) {
        logger.debug("Validating payment data: {}", payment.getTransactionId());
        
        if (payment == null) {
            throw new ValidationException("Payment cannot be null");
        }
        
        // Validate required fields
        if (payment.getOrder() == null) {
            throw new ValidationException("Order is required for payment", "order");
        }
        
        // Validate payment amount
        if (!validatePaymentAmount(payment.getAmount())) {
            throw new ValidationException("Invalid payment amount", "amount", payment.getAmount());
        }
        
        // Validate payment method
        if (!validatePaymentMethod(payment.getPaymentMethod())) {
            throw new ValidationException("Invalid payment method", "paymentMethod", payment.getPaymentMethod());
        }
        
        // Check for potential fraud
        if (detectFraud(payment)) {
            // Log fraud detection but don't throw exception - let the service layer handle this
            logger.warn("Potential fraud detected in payment: {}", payment.getTransactionId());
            return false;
        }
        
        return true;
    }
    
    /**
     * Validates payment amount is within acceptable range
     *
     * @param amount The payment amount to validate
     * @return true if amount is valid, false otherwise
     */
    public boolean validatePaymentAmount(BigDecimal amount) {
        if (amount == null) {
            logger.warn("Payment amount cannot be null");
            return false;
        }
        
        // Amount must be positive and greater than minimum
        if (amount.compareTo(MINIMUM_PAYMENT_AMOUNT) < 0) {
            logger.warn("Payment amount {} is below minimum threshold of {}", 
                    amount, MINIMUM_PAYMENT_AMOUNT);
            return false;
        }
        
        // Check if amount exceeds maximum allowed
        if (amount.compareTo(MAXIMUM_PAYMENT_AMOUNT) > 0) {
            logger.warn("Payment amount {} exceeds maximum threshold of {}", 
                    amount, MAXIMUM_PAYMENT_AMOUNT);
            return false;
        }
        
        return true;
    }
    
    /**
     * Validates that the payment method is supported
     *
     * @param paymentMethod The payment method to validate
     * @return true if payment method is valid, false otherwise
     */
    public boolean validatePaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            logger.warn("Payment method cannot be null or empty");
            return false;
        }
        
        // Check if payment method is in the list of valid methods
        for (String validMethod : VALID_PAYMENT_METHODS) {
            if (validMethod.equals(paymentMethod)) {
                return true;
            }
        }
        
        logger.warn("Unsupported payment method: {}", paymentMethod);
        return false;
    }
    
    /**
     * Detects potential fraud in payment based on various factors:
     * - Unusual payment amounts
     * - Multiple payment attempts in short time
     * - Unusual locations or patterns
     *
     * @param payment The payment to analyze for fraud
     * @return true if potential fraud is detected, false otherwise
     */
    public boolean detectFraud(Payment payment) {
        if (payment == null) {
            return false;
        }
        
        // FIXME: Implement more sophisticated fraud detection algorithm
        // This is a simplified implementation for demonstration
        
        // Check for unusually large amounts that might indicate fraud
        if (payment.getAmount() != null && 
                payment.getAmount().compareTo(new BigDecimal("10000.00")) > 0) {
            
            // TODO: Enhance fraud detection with machine learning models
            // For now, just flag unusually large transactions for review
            logger.info("Large payment amount detected: {}, flagged for review", 
                    payment.getAmount());
            return true;
        }
        
        // Check for multiple payment attempts within short timeframe
        // This would require checking payment history, simplified for now
        if (payment.getPaymentDate() != null) {
            LocalDateTime now = LocalDateTime.now();
            if (payment.getPaymentDate().isAfter(now)) {
                logger.warn("Payment date is in the future: {}", payment.getPaymentDate());
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Validates credit card information
     *
     * @param cardNumber The credit card number
     * @param expiryDate The expiry date in MM/YY format
     * @param cvv The card verification value (CVV)
     * @return true if credit card information is valid, false otherwise
     */
    public boolean validateCreditCardInfo(String cardNumber, String expiryDate, String cvv) {
        // Validate card number format
        if (cardNumber == null || !CREDIT_CARD_PATTERN.matcher(cardNumber).matches()) {
            logger.warn("Invalid credit card number format");
            return false;
        }
        
        // Validate expiry date format and not expired
        if (expiryDate == null || !EXPIRY_DATE_PATTERN.matcher(expiryDate).matches()) {
            logger.warn("Invalid expiry date format, expected MM/YY");
            return false;
        } else {
            try {
                // Check if card is expired
                String[] parts = expiryDate.split("/");
                int month = Integer.parseInt(parts[0]);
                int year = Integer.parseInt(parts[1]) + 2000; // Convert YY to 20YY
                
                LocalDateTime now = LocalDateTime.now();
                if (year < now.getYear() || (year == now.getYear() && month < now.getMonthValue())) {
                    logger.warn("Credit card has expired: {}", expiryDate);
                    return false;
                }
            } catch (Exception e) {
                logger.error("Error parsing expiry date", e);
                return false;
            }
        }
        
        // Validate CVV format
        if (cvv == null || !CVV_PATTERN.matcher(cvv).matches()) {
            logger.warn("Invalid CVV format");
            return false;
        }
        
        // Use Luhn algorithm to validate card number
        if (!validateLuhnCheck(cardNumber)) {
            logger.warn("Credit card number failed Luhn check");
            return false;
        }
        
        return true;
    }
    
    /**
     * Validates a credit card number using the Luhn algorithm
     * 
     * @param cardNumber The credit card number to validate
     * @return true if the card number passes the Luhn check
     */
    private boolean validateLuhnCheck(String cardNumber) {
        if (cardNumber == null) {
            return false;
        }
        
        // Remove any non-digit characters
        String digits = cardNumber.replaceAll("\\D", "");
        
        int sum = 0;
        boolean alternate = false;
        
        // Process digits from right to left
        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = digits.charAt(i) - '0';
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        // Number is valid if sum modulo 10 is 0
        return sum % 10 == 0;
    }
}