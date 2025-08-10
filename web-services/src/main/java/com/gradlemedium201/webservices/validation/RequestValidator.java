package com.gradlemedium201.webservices.validation;

import com.gradlemedium201.webservices.dto.customer.CustomerRegistrationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;
import java.time.LocalDate;
import java.time.Period;

/**
 * Custom validator for complex request validation beyond standard annotations.
 * This validator implements additional business rules that can't be expressed
 * using standard validation annotations.
 */
public class RequestValidator {
    
    /**
     * Logger instance for validation logging
     */
    private static final Logger logger = LoggerFactory.getLogger(RequestValidator.class);
    
    /**
     * Email pattern for strict validation - requires TLD with 2-6 chars
     */
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    
    /**
     * Password pattern requiring at least one uppercase letter,
     * one lowercase letter, one digit, and one special character
     */
    private static final Pattern PASSWORD_STRONG_PATTERN = 
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
    
    /**
     * North American phone number pattern (US/Canada)
     */
    private static final Pattern PHONE_US_PATTERN = 
        Pattern.compile("^(\\+?1[-\\s.]?)?(\\(?[2-9]\\d{2}\\)?[-\\s.]?)[2-9]\\d{2}[-\\s.]?\\d{4}$");
    
    /**
     * International phone number pattern (E.164 format)
     */
    private static final Pattern PHONE_INTL_PATTERN = 
        Pattern.compile("^\\+[1-9]\\d{1,14}$");

    /**
     * Validates a customer registration request with business rules
     * beyond the standard validation annotations.
     * 
     * @param request the customer registration request to validate
     * @param context the constraint validator context
     * @return true if the request is valid, false otherwise
     */
    public boolean validateCustomerRegistration(CustomerRegistrationRequest request, 
                                                ConstraintValidatorContext context) {
        logger.debug("Validating customer registration request for email: {}", request.getEmail());
        boolean isValid = true;
        
        // Check email domain restrictions
        if (request.getEmail() != null && !validateEmailFormat(request.getEmail())) {
            addConstraintViolation(context, "Email format is invalid or domain is not allowed");
            isValid = false;
        }
        
        // Check password strength
        if (request.getPassword() != null && !validatePasswordStrength(request.getPassword())) {
            addConstraintViolation(context, "Password does not meet security requirements");
            isValid = false;
        }
        
        // Check phone number format if provided
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isEmpty() 
                && !validatePhoneNumber(request.getPhoneNumber())) {
            addConstraintViolation(context, "Phone number format is invalid");
            isValid = false;
        }
        
        // Check age requirement (minimum 18 years)
        if (request.getDateOfBirth() != null) {
            int age = Period.between(request.getDateOfBirth(), LocalDate.now()).getYears();
            if (age < 18) {
                addConstraintViolation(context, "Customer must be at least 18 years old");
                isValid = false;
            }
        }
        
        // Additional business rules can be added here
        
        logger.debug("Customer registration validation result: {}", isValid ? "valid" : "invalid");
        return isValid;
    }
    
    /**
     * Validates password strength according to security policies.
     * Password must contain at least one uppercase letter, one lowercase letter, 
     * one digit, and one special character.
     * 
     * @param password the password to validate
     * @return true if the password meets the strength requirements, false otherwise
     */
    public boolean validatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            logger.debug("Password validation failed: empty password");
            return false;
        }
        
        boolean isStrong = PASSWORD_STRONG_PATTERN.matcher(password).matches();
        
        // Check for common password patterns
        if (isStrong) {
            // Check for keyboard patterns (qwerty, 12345, etc.)
            if (containsKeyboardPattern(password)) {
                logger.debug("Password validation failed: contains keyboard pattern");
                isStrong = false;
            }
            
            // Check for repetitive characters (aaa, 111, etc.)
            if (containsRepetitiveCharacters(password)) {
                logger.debug("Password validation failed: contains repetitive characters");
                isStrong = false;
            }
        }
        
        logger.debug("Password validation result: {}", isStrong ? "strong" : "weak");
        return isStrong;
    }
    
    /**
     * Validates email format and domain restrictions.
     * 
     * @param email the email to validate
     * @return true if the email format is valid and domain is allowed, false otherwise
     */
    public boolean validateEmailFormat(String email) {
        if (email == null || email.isEmpty()) {
            logger.debug("Email validation failed: empty email");
            return false;
        }
        
        boolean isValid = EMAIL_PATTERN.matcher(email).matches();
        
        if (isValid) {
            // Check for disposable email domains
            String domain = email.substring(email.lastIndexOf('@') + 1).toLowerCase();
            if (isDisposableEmailDomain(domain)) {
                logger.debug("Email validation failed: disposable email domain: {}", domain);
                return false;
            }
            
            // FIXME: Consider implementing MX record validation for domains
        }
        
        logger.debug("Email validation result for {}: {}", email, isValid ? "valid" : "invalid");
        return isValid;
    }
    
    /**
     * Validates phone number format for different regions.
     * Supports North American and international formats.
     * 
     * @param phoneNumber the phone number to validate
     * @return true if the phone number format is valid, false otherwise
     */
    public boolean validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            logger.debug("Phone validation failed: empty phone number");
            return false;
        }
        
        // Clean the phone number of any common separators
        String cleanedNumber = phoneNumber.replaceAll("[\\s.()-]", "");
        
        // Check for US/Canada format first
        boolean isValidUS = PHONE_US_PATTERN.matcher(phoneNumber).matches();
        
        // If not US/Canada format, check international format
        boolean isValidIntl = !isValidUS && PHONE_INTL_PATTERN.matcher(cleanedNumber).matches();
        
        boolean isValid = isValidUS || isValidIntl;
        
        logger.debug("Phone validation result for {}: {}", phoneNumber, isValid ? "valid" : "invalid");
        return isValid;
    }
    
    /**
     * Helper method to add a constraint violation to the context.
     * 
     * @param context the constraint validator context
     * @param message the violation message
     */
    private void addConstraintViolation(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
               .addConstraintViolation();
    }
    
    /**
     * Checks if a password contains keyboard patterns like "qwerty" or "12345".
     * 
     * @param password the password to check
     * @return true if the password contains keyboard patterns, false otherwise
     */
    private boolean containsKeyboardPattern(String password) {
        // List of common keyboard patterns
        String[] patterns = {"qwerty", "12345", "asdfg", "zxcvb", "qazwsx"};
        
        String lowerPassword = password.toLowerCase();
        for (String pattern : patterns) {
            if (lowerPassword.contains(pattern)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Checks if a password contains repetitive characters like "aaa" or "111".
     * 
     * @param password the password to check
     * @return true if the password contains repetitive characters, false otherwise
     */
    private boolean containsRepetitiveCharacters(String password) {
        // Check for 3 or more repetitive characters
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1) && 
                password.charAt(i) == password.charAt(i + 2)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Checks if an email domain is a known disposable email domain.
     * 
     * @param domain the email domain to check
     * @return true if the domain is a known disposable email domain, false otherwise
     */
    private boolean isDisposableEmailDomain(String domain) {
        // List of common disposable email domains
        String[] disposableDomains = {
            "mailinator.com", "yopmail.com", "tempmail.com", "10minutemail.com", 
            "guerrillamail.com", "sharklasers.com", "throwawaymail.com"
        };
        
        for (String disposableDomain : disposableDomains) {
            if (domain.equals(disposableDomain)) {
                return true;
            }
        }
        
        return false;
    }
    
    // TODO: Implement domain MX record validation for email validation
    // TODO: Add support for additional phone number formats from other regions
    // TODO: Consider implementing a banned password list check
}