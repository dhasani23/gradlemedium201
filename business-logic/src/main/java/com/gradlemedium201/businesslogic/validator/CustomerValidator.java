package com.gradlemedium201.businesslogic.validator;

import com.gradlemedium201.commonutils.exception.ValidationException;
import com.gradlemedium201.commonutils.validation.ValidationUtils;
import com.gradlemedium201.datamodel.constants.ValidationConstants;
import com.gradlemedium201.datamodel.entity.Customer;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.Period;

/**
 * Validator class for customer data validation including email format,
 * phone number validation, and business rules.
 * 
 * This class provides comprehensive validation for all customer-related data
 * including personal information, contact details, and address validation.
 */
@Component
public class CustomerValidator {
    
    private final ValidationUtils validationUtils;
    
    /**
     * Constructor for CustomerValidator
     * 
     * @param validationUtils Utility class for common validation operations
     */
    public CustomerValidator(ValidationUtils validationUtils) {
        this.validationUtils = validationUtils;
    }
    
    /**
     * Validates complete customer data including personal information,
     * contact details, and address.
     * 
     * @param customer The customer entity to validate
     * @return true if all validations pass
     * @throws ValidationException if validation fails
     */
    public boolean validateCustomerData(Customer customer) {
        if (customer == null) {
            throw new ValidationException("Customer data cannot be null");
        }
        
        // Validate required fields
        if (!StringUtils.hasText(customer.getFirstName())) {
            throw new ValidationException("First name is required", "firstName");
        }
        
        if (!StringUtils.hasText(customer.getLastName())) {
            throw new ValidationException("Last name is required", "lastName");
        }
        
        // Validate email
        if (!validateEmail(customer.getEmail())) {
            throw new ValidationException(ValidationConstants.INVALID_EMAIL_MESSAGE, "email", customer.getEmail());
        }
        
        // Validate phone number if provided
        if (StringUtils.hasText(customer.getPhoneNumber()) && !validatePhoneNumber(customer.getPhoneNumber())) {
            throw new ValidationException(ValidationConstants.INVALID_PHONE_MESSAGE, "phoneNumber", customer.getPhoneNumber());
        }
        
        // Validate date of birth if provided
        if (customer.getDateOfBirth() != null && !validateAge(customer.getDateOfBirth())) {
            throw new ValidationException("Customer must be at least 18 years old", "dateOfBirth");
        }
        
        // Create an address object for validation using customer fields
        Address address = new Address(customer.getAddress(), customer.getCity(), 
                                     customer.getState(), customer.getZipCode());
        
        // Validate address
        validateAddress(address);
        
        return true;
    }
    
    /**
     * Validates email format and ensures it is properly formatted
     * 
     * @param email The email address to validate
     * @return true if email is valid
     */
    public boolean validateEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return false;
        }
        
        // Use validation utility for standard email format validation
        return validationUtils.isValidEmail(email);
    }
    
    /**
     * Validates phone number format based on standard patterns
     * 
     * @param phoneNumber The phone number to validate
     * @return true if phone number is valid
     */
    public boolean validatePhoneNumber(String phoneNumber) {
        if (!StringUtils.hasText(phoneNumber)) {
            return false;
        }
        
        // Use validation utility for phone number validation
        return validationUtils.isValidPhoneNumber(phoneNumber);
    }
    
    /**
     * Validates customer age requirements (must be at least 18 years old)
     * 
     * @param birthDate The birth date to validate
     * @return true if age is valid
     */
    public boolean validateAge(LocalDate birthDate) {
        if (birthDate == null) {
            return false;
        }
        
        // Calculate age
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        
        // Business rule: Customer must be at least 18 years old
        return age >= 18;
    }
    
    /**
     * Validates customer address information including street, city, state and zip code
     * 
     * @param address The address to validate
     * @return true if address is valid
     * @throws ValidationException if validation fails
     */
    public boolean validateAddress(Address address) {
        if (address == null) {
            throw new ValidationException("Address cannot be null");
        }
        
        // Street address validation - optional but if provided, must not be too short
        if (StringUtils.hasText(address.getStreet()) && address.getStreet().length() < 5) {
            throw new ValidationException("Street address is too short", "address");
        }
        
        // City validation - required if any address parts are present
        if (addressPartsPresent(address) && !StringUtils.hasText(address.getCity())) {
            throw new ValidationException("City is required when address is provided", "city");
        }
        
        // State validation - required if any address parts are present
        if (addressPartsPresent(address) && !StringUtils.hasText(address.getState())) {
            throw new ValidationException("State is required when address is provided", "state");
        }
        
        // Zip code validation if provided
        if (StringUtils.hasText(address.getZipCode()) && !validationUtils.isValidZipCode(address.getZipCode())) {
            throw new ValidationException("Invalid zip code format", "zipCode", address.getZipCode());
        }
        
        return true;
    }
    
    /**
     * Checks if any address parts are present
     * 
     * @param address The address to check
     * @return true if any address parts are present
     */
    private boolean addressPartsPresent(Address address) {
        return StringUtils.hasText(address.getStreet()) || 
               StringUtils.hasText(address.getCity()) ||
               StringUtils.hasText(address.getState()) ||
               StringUtils.hasText(address.getZipCode());
    }
    
    /**
     * Inner class representing an address for validation purposes.
     * This is used internally to bundle address information for validation.
     */
    private static class Address {
        private final String street;
        private final String city;
        private final String state;
        private final String zipCode;
        
        public Address(String street, String city, String state, String zipCode) {
            this.street = street;
            this.city = city;
            this.state = state;
            this.zipCode = zipCode;
        }
        
        public String getStreet() {
            return street;
        }
        
        public String getCity() {
            return city;
        }
        
        public String getState() {
            return state;
        }
        
        public String getZipCode() {
            return zipCode;
        }
    }
}