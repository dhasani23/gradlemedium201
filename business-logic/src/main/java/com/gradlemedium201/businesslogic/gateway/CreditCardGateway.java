package com.gradlemedium201.businesslogic.gateway;

import com.gradlemedium201.datamodel.entity.Payment;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.regex.Pattern;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gateway implementation for credit card payment processing.
 * Connects to a third-party credit card processor to execute payment
 * transactions including authorization, capture, refund, and void operations.
 * 
 * This implementation handles credit card validation, secure transmission of
 * payment data, and processing of responses from the credit card processor.
 * 
 * @since 1.0
 */
public class CreditCardGateway implements PaymentGateway {

    private static final Logger logger = LoggerFactory.getLogger(CreditCardGateway.class);
    
    // Regular expression patterns for credit card validation
    private static final Pattern CARD_NUMBER_PATTERN = Pattern.compile("^[0-9]{13,19}$");
    private static final Pattern CVV_PATTERN = Pattern.compile("^[0-9]{3,4}$");
    private static final Pattern EXPIRY_DATE_PATTERN = Pattern.compile("^(0[1-9]|1[0-2])/[0-9]{2}$");
    
    // Authentication credentials for the payment processor
    private String merchantId;
    private String apiKey;
    
    /**
     * Constructs a new CreditCardGateway with the specified merchant credentials.
     * 
     * @param merchantId The merchant identifier assigned by the payment processor
     * @param apiKey The API key used for authenticating with the payment processor
     */
    public CreditCardGateway(String merchantId, String apiKey) {
        if (merchantId == null || merchantId.trim().isEmpty()) {
            throw new IllegalArgumentException("Merchant ID cannot be null or empty");
        }
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("API key cannot be null or empty");
        }
        
        this.merchantId = merchantId;
        this.apiKey = apiKey;
        
        logger.info("CreditCardGateway initialized for merchant: {}", merchantId);
    }
    
    /**
     * Processes a complete credit card payment transaction.
     * This method handles both authorization and capture in a single operation.
     * 
     * @param payment The payment entity containing credit card details and amount
     * @return PaymentResult containing transaction details and status
     * @throws IllegalArgumentException if payment details are invalid
     * @throws PaymentProcessingException if there's an error with the payment processor
     */
    @Override
    public PaymentResult processPayment(Payment payment) {
        logger.debug("Processing credit card payment for amount: {}", payment.getAmount());
        
        validatePaymentData(payment);
        
        try {
            // Simulate communication with payment processor
            // In a real implementation, this would make an API call to the processor
            String transactionId = generateTransactionId();
            
            PaymentResult result = new PaymentResult();
            result.setSuccessful(true);
            result.setTransactionId(transactionId);
            result.setResponseCode("00");
            result.setResponseMessage("Transaction approved");
            result.setProcessedAmount(payment.getAmount());
            
            logger.info("Payment processed successfully, transaction ID: {}", transactionId);
            return result;
            
        } catch (Exception e) {
            logger.error("Error processing payment", e);
            throw new PaymentProcessingException("Failed to process credit card payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Validates credit card information including card number format, expiry date,
     * and CVV code.
     * 
     * @param cardNumber The credit card number
     * @param expiryDate The expiry date in MM/YY format
     * @param cvv The card verification value (3-4 digits)
     * @return true if credit card information is valid, false otherwise
     */
    public boolean validateCreditCard(String cardNumber, String expiryDate, String cvv) {
        logger.debug("Validating credit card information");
        
        // Validate card number format
        if (cardNumber == null || !CARD_NUMBER_PATTERN.matcher(cardNumber).matches()) {
            logger.warn("Invalid credit card number format");
            return false;
        }
        
        // Validate card number using Luhn algorithm
        if (!validateLuhnCheck(cardNumber)) {
            logger.warn("Credit card number failed Luhn check");
            return false;
        }
        
        // Validate expiry date format
        if (expiryDate == null || !EXPIRY_DATE_PATTERN.matcher(expiryDate).matches()) {
            logger.warn("Invalid expiry date format, expected MM/YY");
            return false;
        }
        
        // Validate expiry date is not expired
        if (!validateExpiryDate(expiryDate)) {
            logger.warn("Credit card is expired");
            return false;
        }
        
        // Validate CVV format
        if (cvv == null || !CVV_PATTERN.matcher(cvv).matches()) {
            logger.warn("Invalid CVV format");
            return false;
        }
        
        logger.debug("Credit card validation passed");
        return true;
    }
    
    /**
     * Authorizes a credit card payment without capturing funds.
     * This method requests an authorization hold on the customer's card.
     * 
     * @param payment The payment entity containing credit card details and amount
     * @return AuthorizationResult containing authorization details and status
     * @throws IllegalArgumentException if payment details are invalid
     * @throws PaymentProcessingException if there's an error with the payment processor
     */
    @Override
    public AuthorizationResult authorizePayment(Payment payment) {
        logger.debug("Authorizing credit card payment for amount: {}", payment.getAmount());
        
        validatePaymentData(payment);
        
        try {
            // Simulate communication with payment processor
            // In a real implementation, this would make an API call to the processor
            String authorizationId = generateTransactionId();
            
            AuthorizationResult result = new AuthorizationResult();
            result.setSuccessful(true);
            result.setAuthorizationId(authorizationId);
            result.setResponseCode("00");
            result.setResponseMessage("Authorization approved");
            result.setAuthorizedAmount(payment.getAmount());
            // Set authorization to expire in 7 days (in seconds)
            result.setExpirationTimeInSeconds(7 * 24 * 60 * 60);
            
            logger.info("Payment authorized successfully, authorization ID: {}", authorizationId);
            return result;
            
        } catch (Exception e) {
            logger.error("Error authorizing payment", e);
            throw new PaymentProcessingException("Failed to authorize credit card payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Captures a previously authorized payment.
     * This method completes a pre-authorized transaction by capturing the funds.
     * 
     * @param authorizationId The ID of the previously authorized transaction
     * @param amount The amount to capture, must be less than or equal to the authorized amount
     * @return CaptureResult containing capture details and status
     * @throws IllegalArgumentException if parameters are invalid
     * @throws PaymentProcessingException if there's an error with the payment processor
     */
    @Override
    public CaptureResult capturePayment(String authorizationId, BigDecimal amount) {
        logger.debug("Capturing credit card payment for authorization ID: {} and amount: {}", authorizationId, amount);
        
        if (authorizationId == null || authorizationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Authorization ID cannot be null or empty");
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Capture amount must be greater than zero");
        }
        
        try {
            // Simulate communication with payment processor
            // In a real implementation, this would make an API call to the processor
            String transactionId = generateTransactionId();
            
            CaptureResult result = new CaptureResult();
            result.setSuccessful(true);
            result.setTransactionId(transactionId);
            result.setResponseCode("00");
            result.setResponseMessage("Capture approved");
            result.setCapturedAmount(amount);
            
            logger.info("Payment captured successfully, transaction ID: {}", transactionId);
            return result;
            
        } catch (Exception e) {
            logger.error("Error capturing payment", e);
            throw new PaymentProcessingException("Failed to capture credit card payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Refunds a processed payment transaction.
     * This method returns funds to the customer's credit card.
     * 
     * @param transactionId The ID of the original payment transaction
     * @param refundAmount The amount to be refunded
     * @return RefundResult containing refund details and status
     * @throws IllegalArgumentException if parameters are invalid
     * @throws PaymentProcessingException if there's an error with the payment processor
     */
    @Override
    public RefundResult refundPayment(String transactionId, BigDecimal refundAmount) {
        logger.debug("Processing refund for transaction ID: {} and amount: {}", transactionId, refundAmount);
        
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be null or empty");
        }
        
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than zero");
        }
        
        try {
            // Simulate communication with payment processor
            // In a real implementation, this would make an API call to the processor
            String refundId = "REF-" + generateTransactionId();
            
            RefundResult result = new RefundResult();
            result.setSuccessful(true);
            result.setRefundId(refundId);
            result.setResponseCode("00");
            result.setResponseMessage("Refund approved");
            result.setRefundedAmount(refundAmount);
            result.setOriginalTransactionId(transactionId);
            
            logger.info("Payment refunded successfully, refund ID: {}", refundId);
            return result;
            
        } catch (Exception e) {
            logger.error("Error processing refund", e);
            throw new PaymentProcessingException("Failed to refund credit card payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Voids a payment transaction that has been authorized but not yet settled.
     * 
     * @param transactionId The ID of the transaction to void
     * @return VoidResult containing void details and status
     * @throws IllegalArgumentException if parameters are invalid
     * @throws PaymentProcessingException if there's an error with the payment processor
     */
    @Override
    public VoidResult voidPayment(String transactionId) {
        logger.debug("Voiding transaction ID: {}", transactionId);
        
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be null or empty");
        }
        
        try {
            // Simulate communication with payment processor
            // In a real implementation, this would make an API call to the processor
            VoidResult result = new VoidResult();
            result.setSuccessful(true);
            result.setResponseCode("00");
            result.setResponseMessage("Transaction voided");
            result.setOriginalTransactionId(transactionId);
            
            logger.info("Payment voided successfully for transaction ID: {}", transactionId);
            return result;
            
        } catch (Exception e) {
            logger.error("Error voiding payment", e);
            throw new PaymentProcessingException("Failed to void credit card payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Gets the merchant ID used for credit card processing.
     * 
     * @return the merchant ID
     */
    public String getMerchantId() {
        return merchantId;
    }
    
    /**
     * Sets the merchant ID used for credit card processing.
     * 
     * @param merchantId the merchant ID to set
     */
    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }
    
    /**
     * Gets the API key used for credit card processing.
     * 
     * @return the API key
     */
    public String getApiKey() {
        // FIXME: This should not expose the actual API key - consider a more secure approach
        return apiKey;
    }
    
    /**
     * Sets the API key used for credit card processing.
     * 
     * @param apiKey the API key to set
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
    
    // --- Helper methods ---
    
    /**
     * Validates a payment entity before processing.
     * 
     * @param payment The payment to validate
     * @throws IllegalArgumentException if payment is invalid
     */
    @Override
    public boolean settlePayment(String transactionId) {
        logger.debug("Settling payment for transaction ID: {}", transactionId);
        
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be null or empty");
        }
        
        try {
            // Simulate communication with payment processor
            // In a real implementation, this would make an API call to the processor
            logger.info("Payment settled successfully for transaction ID: {}", transactionId);
            return true;
            
        } catch (Exception e) {
            logger.error("Error settling payment", e);
            throw new PaymentProcessingException("Failed to settle credit card payment: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean validatePayment(Payment payment) {
        try {
            if (payment == null) {
                return false;
            }
            
            if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                return false;
            }
            
            if (!"CREDIT_CARD".equals(payment.getPaymentMethod())) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            logger.error("Error validating payment", e);
            return false;
        }
    }

    @Override
    public boolean isAvailable() {
        // In a real implementation, this would check connectivity with the payment processor
        return true;
    }

    @Override
    public String getGatewayName() {
        return "CreditCard";
    }
    
    /**
     * Validates a payment entity before processing.
     * 
     * @param payment The payment to validate
     * @throws IllegalArgumentException if payment is invalid
     */
    protected void validatePaymentData(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        
        if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }
        
        if (!"CREDIT_CARD".equals(payment.getPaymentMethod())) {
            throw new IllegalArgumentException("Invalid payment method for credit card gateway: " + payment.getPaymentMethod());
        }
        
        // Additional validations could be performed here
        // TODO: Add additional validations for credit card details stored in payment entity
    }
    
    /**
     * Validates a credit card number using the Luhn algorithm.
     * 
     * @param cardNumber The credit card number to validate
     * @return true if the card number passes the Luhn check, false otherwise
     */
    private boolean validateLuhnCheck(String cardNumber) {
        int sum = 0;
        boolean alternate = false;
        
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(cardNumber.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        
        return (sum % 10 == 0);
    }
    
    /**
     * Validates that the credit card expiry date is not in the past.
     * 
     * @param expiryDate The expiry date in MM/YY format
     * @return true if the expiry date is valid and not expired, false otherwise
     */
    private boolean validateExpiryDate(String expiryDate) {
        try {
            // Parse the expiry date
            String[] parts = expiryDate.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt(parts[1]) + 2000; // Convert YY to 20YY
            
            // Create a date representing the last day of the expiry month
            LocalDate cardExpiryDate = LocalDate.of(year, month, 1)
                    .plusMonths(1)
                    .minusDays(1);
            
            // Compare with current date
            return !LocalDate.now().isAfter(cardExpiryDate);
            
        } catch (DateTimeParseException | ArrayIndexOutOfBoundsException | NumberFormatException e) {
            logger.error("Error parsing expiry date", e);
            return false;
        }
    }
    
    /**
     * Generates a unique transaction ID.
     * 
     * @return a unique transaction ID
     */
    private String generateTransactionId() {
        return "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}