package com.gradlemedium201.commonutils.validation;

import java.util.Collection;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/**
 * Utility class for common validation operations used across the application.
 * 
 * This class provides methods for validating various types of data including
 * strings, emails, phone numbers, and other common data formats.
 */
@Component
public class ValidationUtils {
    
    // Regular expression for validating email addresses
    private static final Pattern EMAIL_PATTERN = 
            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);
    
    // Regular expression for validating phone numbers (simple version)
    private static final Pattern PHONE_PATTERN = 
            Pattern.compile("^[+]?[0-9]{10,15}$");
    
    /**
     * Checks if a string is null or empty (after trimming).
     * 
     * @param str the string to check
     * @return true if the string is null or empty after trimming
     */
    public boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Checks if a string is not null and not empty (after trimming).
     * 
     * @param str the string to check
     * @return true if the string is not null and not empty after trimming
     */
    public boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
    
    /**
     * Checks if a collection is null or empty.
     * 
     * @param collection the collection to check
     * @return true if the collection is null or empty
     */
    public boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }
    
    /**
     * Checks if a collection is not null and not empty.
     * 
     * @param collection the collection to check
     * @return true if the collection is not null and not empty
     */
    public boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }
    
    /**
     * Validates an email address against a regular expression pattern.
     * 
     * @param email the email address to validate
     * @return true if the email address is valid
     */
    public boolean isValidEmail(String email) {
        if (isEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Validates a phone number against a regular expression pattern.
     * The phone number can include an optional + prefix and should be between 10 and 15 digits.
     * 
     * @param phoneNumber the phone number to validate
     * @return true if the phone number is valid
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        if (isEmpty(phoneNumber)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phoneNumber).matches();
    }
    
    /**
     * Checks if a string is within the specified length limits.
     * 
     * @param str the string to check
     * @param minLength the minimum allowed length
     * @param maxLength the maximum allowed length
     * @return true if the string length is within the specified limits
     */
    public boolean isValidLength(String str, int minLength, int maxLength) {
        if (str == null) {
            return minLength == 0;
        }
        int length = str.length();
        return length >= minLength && length <= maxLength;
    }
    
    /**
     * Checks if a number is within the specified range.
     * 
     * @param value the value to check
     * @param min the minimum allowed value (inclusive)
     * @param max the maximum allowed value (inclusive)
     * @return true if the value is within the specified range
     */
    public boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }
    
    /**
     * Validates that a string matches a regular expression pattern.
     * 
     * @param str the string to validate
     * @param pattern the regular expression pattern
     * @return true if the string matches the pattern
     */
    public boolean matchesPattern(String str, Pattern pattern) {
        if (str == null) {
            return false;
        }
        return pattern.matcher(str).matches();
    }
    
    /**
     * Validates that a string matches a regular expression pattern.
     * 
     * @param str the string to validate
     * @param regex the regular expression pattern as a string
     * @return true if the string matches the pattern
     */
    public boolean matchesPattern(String str, String regex) {
        if (str == null || regex == null) {
            return false;
        }
        return str.matches(regex);
    }
    
    /**
     * Checks if a string contains only alphabetic characters.
     * 
     * @param str the string to check
     * @return true if the string contains only alphabetic characters
     */
    public boolean isAlpha(String str) {
        if (isEmpty(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isLetter(c)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Checks if a string contains only alphabetic characters and spaces.
     * 
     * @param str the string to check
     * @return true if the string contains only alphabetic characters and spaces
     */
    public boolean isAlphaSpace(String str) {
        if (isEmpty(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isLetter(c) && !Character.isSpaceChar(c)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Checks if a string contains only alphanumeric characters.
     * 
     * @param str the string to check
     * @return true if the string contains only alphanumeric characters
     */
    public boolean isAlphanumeric(String str) {
        if (isEmpty(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isLetterOrDigit(c)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Checks if a string contains only numeric characters.
     * 
     * @param str the string to check
     * @return true if the string contains only numeric characters
     */
    public boolean isNumeric(String str) {
        if (isEmpty(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Validates a zip/postal code. Basic implementation that ensures
     * the code is not empty and contains valid alphanumeric characters.
     * 
     * @param zipCode the zip/postal code to validate
     * @return true if the zip code is valid
     */
    public boolean isValidZipCode(String zipCode) {
        if (isEmpty(zipCode)) {
            return false;
        }
        // Basic zip code validation - adjust as needed for specific country formats
        return isValidLength(zipCode, 5, 10) && 
               matchesPattern(zipCode, "^[a-zA-Z0-9\\-\\s]+$");
    }
    
    /**
     * Validates text content for general use.
     * Checks if the text is not null, not empty, and within reasonable length.
     * 
     * @param text the text to validate
     * @return true if the text is valid
     */
    public boolean validateText(String text) {
        if (isEmpty(text)) {
            return false;
        }
        // Basic text validation - not empty and reasonable length
        return isValidLength(text, 1, 1000);
    }
    
    /**
     * Validates a code (product code, SKU, etc.)
     * Ensures the code is not empty and contains valid alphanumeric characters.
     * 
     * @param code the code to validate
     * @return true if the code is valid
     */
    public boolean validateCode(String code) {
        if (isEmpty(code)) {
            return false;
        }
        // Code should be alphanumeric and reasonable length
        return isAlphanumeric(code) && isValidLength(code, 2, 50);
    }
}