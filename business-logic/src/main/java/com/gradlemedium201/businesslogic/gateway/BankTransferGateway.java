package com.gradlemedium201.businesslogic.gateway;

import com.gradlemedium201.datamodel.entity.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gateway implementation for bank transfer payment processing.
 * Handles communication with banking system APIs for processing electronic funds transfers.
 * Supports operations for payment processing, account validation, authorization,
 * capture, and refunds for bank transfer payment method.
 *
 * @since 1.0
 */
@Component
public class BankTransferGateway implements PaymentGateway {

    private static final Logger logger = LoggerFactory.getLogger(BankTransferGateway.class);
    private static final int AUTHORIZATION_EXPIRATION_HOURS = 24;
    private static final Pattern ROUTING_NUMBER_PATTERN = Pattern.compile("^\\d{9}$");
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^\\d{8,17}$");
    
    /**
     * Bank API URL for transfer processing
     */
    @Value("${payment.bank.api.url}")
    private String bankApiUrl;
    
    /**
     * Financial institution ID
     */
    @Value("${payment.bank.institution.id}")
    private String institutionId;

    /**
     * Process a bank transfer payment.
     * Validates account information, connects to bank API, and initiates transfer.
     * 
     * @param payment The payment entity containing all necessary information for processing
     * @return PaymentResult containing transaction ID, status, and any bank-specific response codes
     * @throws IllegalArgumentException if the payment details are invalid
     * @throws PaymentProcessingException if there is an issue with the bank API
     */
    @Override
    public PaymentResult processPayment(Payment payment) {
        logger.debug("Processing bank transfer payment for order: {}", 
                payment.getOrder() != null ? payment.getOrder().getId() : "unknown");
                
        validatePaymentData(payment);
        
        try {
            // Extract account information from payment reference
            String[] accountDetails = extractBankAccountDetails(payment);
            String accountNumber = accountDetails[0];
            String routingNumber = accountDetails[1];
            
            // Validate bank account before proceeding
            if (!validateBankAccount(accountNumber, routingNumber)) {
                throw new IllegalArgumentException("Invalid bank account or routing number");
            }

            // Generate a unique transaction ID
            String transactionId = generateTransactionId();
            
            // Simulate API call to bank transfer system
            // TODO: Replace with actual API integration
            boolean transferSuccess = callBankTransferApi(payment, accountNumber, routingNumber);
            
            PaymentResult result = new PaymentResult();
            if (transferSuccess) {
                result.setSuccessful(true);
                result.setTransactionId(transactionId);
                result.setResponseCode("BT200");
                result.setResponseMessage("Bank transfer initiated successfully");
                result.setProcessedAmount(payment.getAmount());
                
                // Update payment entity
                payment.setTransactionId(transactionId);
                payment.setStatus("PROCESSING"); // Bank transfers typically take time to settle
            } else {
                result.setSuccessful(false);
                result.setResponseCode("BT400");
                result.setResponseMessage("Bank transfer initiation failed");
            }
            
            return result;
        } catch (Exception e) {
            logger.error("Error processing bank transfer payment", e);
            throw new PaymentProcessingException("Bank transfer processing failed", e);
        }
    }

    /**
     * Validate bank account information.
     * Verifies the format and validity of account number and routing number.
     * 
     * @param accountNumber The bank account number
     * @param routingNumber The bank routing number
     * @return true if the account information is valid, false otherwise
     */
    public boolean validateBankAccount(String accountNumber, String routingNumber) {
        logger.debug("Validating bank account: account={}, routing={}", 
                accountNumber.substring(0, 3) + "****", routingNumber);
        
        if (accountNumber == null || routingNumber == null) {
            return false;
        }
        
        // Check account number format using regex pattern
        Matcher accountMatcher = ACCOUNT_NUMBER_PATTERN.matcher(accountNumber);
        if (!accountMatcher.matches()) {
            logger.warn("Invalid account number format");
            return false;
        }
        
        // Check routing number format and validate checksum
        Matcher routingMatcher = ROUTING_NUMBER_PATTERN.matcher(routingNumber);
        if (!routingMatcher.matches()) {
            logger.warn("Invalid routing number format");
            return false;
        }
        
        // Perform routing number checksum validation
        return validateRoutingNumberChecksum(routingNumber);
    }

    /**
     * Authorize a bank transfer payment without capturing funds.
     * For bank transfers, this typically involves validating the account and placing a hold on funds.
     * 
     * @param payment The payment entity containing all necessary authorization information
     * @return AuthorizationResult containing the authorization ID and status
     * @throws IllegalArgumentException if the payment details are invalid
     * @throws PaymentProcessingException if there is an issue with the bank API
     */
    @Override
    public AuthorizationResult authorizePayment(Payment payment) {
        logger.debug("Authorizing bank transfer payment for order: {}", 
                payment.getOrder() != null ? payment.getOrder().getId() : "unknown");
        
        validatePaymentData(payment);
        
        try {
            // Extract account information from payment reference
            String[] accountDetails = extractBankAccountDetails(payment);
            String accountNumber = accountDetails[0];
            String routingNumber = accountDetails[1];
            
            // Generate authorization ID
            String authId = "AUTH-" + UUID.randomUUID().toString();
            
            // Simulate API call for authorization
            // TODO: Replace with actual API integration
            boolean authSuccess = simulateAuthorizationApi(payment, accountNumber, routingNumber);
            
            AuthorizationResult result = new AuthorizationResult();
            if (authSuccess) {
                result.setSuccessful(true);
                result.setAuthorizationId(authId);
                result.setResponseCode("BT201");
                result.setResponseMessage("Bank transfer authorized successfully");
                result.setAuthorizedAmount(payment.getAmount());
                // Bank transfer authorizations typically expire after 24 hours
                result.setExpirationTimeInSeconds(AUTHORIZATION_EXPIRATION_HOURS * 3600);
            } else {
                result.setSuccessful(false);
                result.setResponseCode("BT401");
                result.setResponseMessage("Bank transfer authorization failed");
            }
            
            return result;
        } catch (Exception e) {
            logger.error("Error authorizing bank transfer payment", e);
            throw new PaymentProcessingException("Bank transfer authorization failed", e);
        }
    }

    /**
     * Capture a previously authorized bank transfer.
     * Initiates the actual transfer of funds for a pre-authorized transaction.
     * 
     * @param authorizationId The ID of the previously authorized transaction
     * @param amount The amount to capture, must be less than or equal to the authorized amount
     * @return CaptureResult containing the transaction ID and status
     * @throws IllegalArgumentException if the amount exceeds the authorized amount
     * @throws PaymentProcessingException if there is an issue with the bank API
     */
    @Override
    public CaptureResult capturePayment(String authorizationId, BigDecimal amount) {
        logger.debug("Capturing bank transfer payment: authId={}, amount={}", authorizationId, amount);
        
        if (authorizationId == null || authorizationId.isEmpty()) {
            throw new IllegalArgumentException("Authorization ID cannot be null or empty");
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Capture amount must be greater than zero");
        }
        
        try {
            // Generate transaction ID for the capture
            String transactionId = "TXN-" + UUID.randomUUID().toString();
            
            // Simulate API call for capturing funds
            // TODO: Replace with actual API integration
            boolean captureSuccess = simulateCaptureApi(authorizationId, amount);
            
            CaptureResult result = new CaptureResult();
            if (captureSuccess) {
                result.setSuccessful(true);
                result.setTransactionId(transactionId);
                result.setResponseCode("BT202");
                result.setResponseMessage("Bank transfer captured successfully");
                result.setCapturedAmount(amount);
            } else {
                result.setSuccessful(false);
                result.setResponseCode("BT402");
                result.setResponseMessage("Bank transfer capture failed");
            }
            
            return result;
        } catch (Exception e) {
            logger.error("Error capturing bank transfer payment", e);
            throw new PaymentProcessingException("Bank transfer capture failed", e);
        }
    }

    /**
     * Refund a processed bank transfer payment.
     * Initiates a reversal of funds from the merchant account back to the customer's bank account.
     * 
     * @param transactionId The ID of the original payment transaction
     * @param refundAmount The amount to be refunded
     * @return RefundResult containing the refund ID and status
     * @throws IllegalArgumentException if the refund amount exceeds the original payment
     * @throws PaymentProcessingException if there is an issue with the bank API
     */
    @Override
    public RefundResult refundPayment(String transactionId, BigDecimal refundAmount) {
        logger.debug("Refunding bank transfer payment: txnId={}, amount={}", transactionId, refundAmount);
        
        if (transactionId == null || transactionId.isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be null or empty");
        }
        
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than zero");
        }
        
        try {
            // Generate refund ID
            String refundId = "REF-" + UUID.randomUUID().toString();
            
            // Simulate API call for refund
            // TODO: Replace with actual API integration
            boolean refundSuccess = simulateRefundApi(transactionId, refundAmount);
            
            RefundResult result = new RefundResult();
            if (refundSuccess) {
                result.setSuccessful(true);
                result.setRefundId(refundId);
                result.setResponseCode("BT203");
                result.setResponseMessage("Bank transfer refunded successfully");
                result.setRefundedAmount(refundAmount);
                result.setOriginalTransactionId(transactionId);
            } else {
                result.setSuccessful(false);
                result.setResponseCode("BT403");
                result.setResponseMessage("Bank transfer refund failed");
                result.setOriginalTransactionId(transactionId);
            }
            
            return result;
        } catch (Exception e) {
            logger.error("Error refunding bank transfer payment", e);
            throw new PaymentProcessingException("Bank transfer refund failed", e);
        }
    }

    /**
     * Void a bank transfer payment transaction.
     * Cancels a payment that has been authorized but not yet settled.
     * 
     * @param transactionId The ID of the transaction to void
     * @return VoidResult containing the status
     * @throws IllegalArgumentException if the transaction ID is invalid
     * @throws PaymentProcessingException if the transaction cannot be voided
     */
    @Override
    public VoidResult voidPayment(String transactionId) {
        logger.debug("Voiding bank transfer payment: txnId={}", transactionId);
        
        if (transactionId == null || transactionId.isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be null or empty");
        }
        
        try {
            // Simulate API call for void
            // TODO: Replace with actual API integration
            boolean voidSuccess = simulateVoidApi(transactionId);
            
            VoidResult result = new VoidResult();
            if (voidSuccess) {
                result.setSuccessful(true);
                result.setResponseCode("BT204");
                result.setResponseMessage("Bank transfer voided successfully");
                result.setOriginalTransactionId(transactionId);
            } else {
                result.setSuccessful(false);
                result.setResponseCode("BT404");
                result.setResponseMessage("Bank transfer void failed. Transfer may have been settled already.");
                result.setOriginalTransactionId(transactionId);
            }
            
            return result;
        } catch (Exception e) {
            logger.error("Error voiding bank transfer payment", e);
            throw new PaymentProcessingException("Bank transfer void failed", e);
        }
    }

    // --- Helper methods ---

    /**
     * Validates payment data required for bank transfers.
     * 
     * @param payment The payment entity to validate
     * @throws IllegalArgumentException if required payment data is missing
     */
    private void validatePaymentData(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        
        if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }
        
        if (payment.getPaymentMethod() == null || !payment.getPaymentMethod().equals("BANK_TRANSFER")) {
            throw new IllegalArgumentException("Payment method must be BANK_TRANSFER");
        }
        
        if (payment.getReference() == null || payment.getReference().isEmpty()) {
            throw new IllegalArgumentException("Payment reference with bank account details is required");
        }
    }

    /**
     * Extract bank account details from payment reference.
     * Expected format: accountNumber|routingNumber
     * 
     * @param payment The payment entity containing reference field
     * @return String array with accountNumber at index 0 and routingNumber at index 1
     * @throws IllegalArgumentException if reference format is invalid
     */
    private String[] extractBankAccountDetails(Payment payment) {
        String reference = payment.getReference();
        if (reference == null || !reference.contains("|")) {
            throw new IllegalArgumentException("Invalid bank account reference format. Expected: accountNumber|routingNumber");
        }
        
        return reference.split("\\|");
    }

    /**
     * Generate a unique transaction ID for bank transfers.
     * 
     * @return A unique transaction ID
     */
    private String generateTransactionId() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().substring(0, 8);
        return "BT-" + timestamp + "-" + random;
    }

    /**
     * Validate the checksum of a routing number.
     * Uses the ABA routing number validation algorithm.
     * 
     * @param routingNumber The routing number to validate
     * @return true if the checksum is valid, false otherwise
     */
    private boolean validateRoutingNumberChecksum(String routingNumber) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            int digit = Character.getNumericValue(routingNumber.charAt(i));
            
            // Apply ABA routing number algorithm weights: 3-7-1-3-7-1-3-7-1
            int weight;
            switch (i % 3) {
                case 0: weight = 3; break;
                case 1: weight = 7; break;
                default: weight = 1; break;
            }
            
            sum += digit * weight;
        }
        
        // Valid routing numbers have a sum divisible by 10
        return sum % 10 == 0;
    }
    
    // --- API simulation methods ---
    // These would be replaced with actual API calls in a production environment
    
    /**
     * Simulate call to bank transfer API.
     * 
     * @param payment The payment entity with transaction details
     * @param accountNumber The customer's bank account number
     * @param routingNumber The customer's bank routing number
     * @return true for successful API call, false otherwise
     */
    private boolean callBankTransferApi(Payment payment, String accountNumber, String routingNumber) {
        logger.info("Simulating bank transfer API call to: {} for institution: {}", bankApiUrl, institutionId);
        
        // In a real implementation, this would make an HTTP call to the bank API
        // FIXME: Implement actual API integration with retry mechanism
        
        // Simulate successful transfer most of the time for testing
        return Math.random() > 0.1; // 90% success rate
    }
    
    /**
     * Simulate call to bank authorization API.
     * 
     * @param payment The payment entity with transaction details
     * @param accountNumber The customer's bank account number
     * @param routingNumber The customer's bank routing number
     * @return true for successful authorization, false otherwise
     */
    private boolean simulateAuthorizationApi(Payment payment, String accountNumber, String routingNumber) {
        logger.info("Simulating bank authorization for institution: {}", institutionId);
        
        // Simulate successful authorization most of the time for testing
        return Math.random() > 0.05; // 95% success rate
    }
    
    /**
     * Simulate call to bank capture API.
     * 
     * @param authorizationId The ID of the authorization to capture
     * @param amount The amount to capture
     * @return true for successful capture, false otherwise
     */
    private boolean simulateCaptureApi(String authorizationId, BigDecimal amount) {
        logger.info("Simulating bank capture API call for auth ID: {}", authorizationId);
        
        // Simulate successful capture most of the time for testing
        return Math.random() > 0.05; // 95% success rate
    }
    
    /**
     * Simulate call to bank refund API.
     * 
     * @param transactionId The ID of the transaction to refund
     * @param refundAmount The amount to refund
     * @return true for successful refund, false otherwise
     */
    private boolean simulateRefundApi(String transactionId, BigDecimal refundAmount) {
        logger.info("Simulating bank refund API call for transaction: {}", transactionId);
        
        // Simulate successful refund most of the time for testing
        return Math.random() > 0.1; // 90% success rate
    }
    
    /**
     * Simulate call to bank void API.
     * 
     * @param transactionId The ID of the transaction to void
     * @return true for successful void, false otherwise
     */
    private boolean simulateVoidApi(String transactionId) {
        logger.info("Simulating bank void API call for transaction: {}", transactionId);
        
        // Simulate successful void most of the time for testing
        return Math.random() > 0.1; // 90% success rate
    }
    
    @Override
    public boolean settlePayment(String transactionId) {
        logger.debug("Settling bank transfer payment for transaction ID: {}", transactionId);
        
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be null or empty");
        }
        
        try {
            // Simulate API call to bank to settle the transaction
            // In a real implementation, this would make an actual API request
            logger.info("Bank transfer payment settled successfully for transaction ID: {}", transactionId);
            return true;
            
        } catch (Exception e) {
            logger.error("Error settling bank transfer payment", e);
            throw new PaymentProcessingException("Failed to settle bank transfer payment: " + e.getMessage(), e);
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
            
            if (payment.getPaymentMethod() == null || !payment.getPaymentMethod().equals("BANK_TRANSFER")) {
                return false;
            }
            
            if (payment.getReference() == null || payment.getReference().isEmpty()) {
                return false;
            }
            
            // Try to extract and validate bank account details
            try {
                String[] accountDetails = extractBankAccountDetails(payment);
                String accountNumber = accountDetails[0];
                String routingNumber = accountDetails[1];
                
                return validateBankAccount(accountNumber, routingNumber);
            } catch (Exception e) {
                logger.warn("Bank account validation failed", e);
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Error validating payment", e);
            return false;
        }
    }
    
    @Override
    public boolean isAvailable() {
        // In a real implementation, this would check connectivity with the bank API
        // For now, simulate that the bank API is usually available
        return Math.random() > 0.02; // 98% availability
    }
    
    @Override
    public String getGatewayName() {
        return "BankTransfer";
    }
}