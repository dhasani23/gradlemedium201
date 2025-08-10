package com.gradlemedium201.datamodel.util;

import com.gradlemedium201.datamodel.constants.ValidationConstants;
import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Utility class providing data validation methods and business rule enforcement helpers.
 * This class contains methods for validating common data formats such as email addresses,
 * phone numbers, and ensuring data integrity according to business rules.
 *
 * @author GradleMedium201
 * @version 1.0
 */
public final class DataValidationUtils {

    // Compile regex patterns for better performance
    private static final Pattern EMAIL_PATTERN = Pattern.compile(ValidationConstants.EMAIL_REGEX);
    private static final Pattern PHONE_PATTERN = Pattern.compile(ValidationConstants.PHONE_REGEX);

    /**
     * Private constructor to prevent instantiation of utility class
     */
    private DataValidationUtils() {
        throw new UnsupportedOperationException("DataValidationUtils is a utility class and cannot be instantiated");
    }

    /**
     * Validates whether the provided email address follows a valid format.
     * Uses the email regex pattern defined in ValidationConstants.
     *
     * @param email the email address to validate
     * @return true if the email address is valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validates whether the provided phone number follows a valid format.
     * Supports various formats including those with country codes, 
     * parentheses, dashes, or periods.
     *
     * @param phoneNumber the phone number to validate
     * @return true if the phone number is valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Validates that the provided amount is not null and is greater than zero.
     * This method is useful for validating prices, discounts, quantities, etc.
     *
     * @param amount the monetary amount to validate
     * @throws IllegalArgumentException if the amount is null or not positive
     */
    public static void validatePositiveAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    /**
     * Validates that the provided string does not exceed the specified maximum length.
     * Returns true if the string is valid (null, empty, or within length constraints).
     *
     * @param value the string to validate
     * @param maxLength the maximum allowed length for the string
     * @return true if the string is within the length constraint, false otherwise
     */
    public static boolean validateStringLength(String value, int maxLength) {
        if (value == null) {
            return true; // Null values are considered valid - null check should be separate
        }
        return value.length() <= maxLength;
    }
    
    /**
     * Convenience method to check if a string is null or empty.
     *
     * @param value the string to check
     * @return true if the string is null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
    
    /**
     * Validates that a string is not null or empty.
     *
     * @param value the string to validate
     * @param fieldName the name of the field being validated (for error message)
     * @throws IllegalArgumentException if the string is null or empty
     */
    public static void validateRequired(String value, String fieldName) {
        if (isNullOrEmpty(value)) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
    }
    
    // TODO: Add validation methods for date ranges
    
    // TODO: Add additional business rule validation methods for order processing
    
    // FIXME: Consider adding overloaded methods to validate numbers within specific ranges
}