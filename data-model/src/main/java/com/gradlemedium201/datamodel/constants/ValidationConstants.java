package com.gradlemedium201.datamodel.constants;

/**
 * Constants class containing validation messages, regex patterns, and business rule constraints
 * for the GradleMedium201 application. These constants are used across the application for
 * consistent validation of inputs and formatting of error messages.
 *
 * @author GradleMedium201
 * @version 1.0
 */
public final class ValidationConstants {

    /**
     * Private constructor to prevent instantiation
     */
    private ValidationConstants() {
        // Utility class should not be instantiated
        throw new UnsupportedOperationException("ValidationConstants class cannot be instantiated");
    }

    /**
     * Regular expression pattern for validating email addresses
     * Matches standard email format with optional subdomains
     */
    public static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    /**
     * Regular expression pattern for validating phone numbers
     * Supports formats like:
     * - (123) 456-7890
     * - 123-456-7890
     * - 123.456.7890
     * - 1234567890
     * - +1-123-456-7890
     */
    public static final String PHONE_REGEX = "^(\\+\\d{1,3}[- ]?)?(\\(\\d{3}\\)|\\d{3})[- .]?\\d{3}[- .]?\\d{4}$";

    /**
     * Maximum allowed length for customer name (first name and last name)
     * This ensures the database can store the name without truncation
     */
    public static final int CUSTOMER_NAME_MAX_LENGTH = 50;

    /**
     * Maximum allowed length for product name
     * This ensures consistent product display and storage in the database
     */
    public static final int PRODUCT_NAME_MAX_LENGTH = 100;

    /**
     * Error message displayed when an email address does not match the required format
     */
    public static final String INVALID_EMAIL_MESSAGE = "Invalid email format. Please provide a valid email address.";

    /**
     * Error message displayed when a phone number does not match the required format
     */
    public static final String INVALID_PHONE_MESSAGE = "Invalid phone number format. Please provide a valid phone number.";
    
    // FIXME: Consider adding validation for international phone numbers with country codes
    
    // TODO: Add additional validation constants for address, zip code, and other customer information
    
    // TODO: Add validation constants for product-specific information like SKU format
}