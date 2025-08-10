package com.gradlemedium201.webservices.dto.customer;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Email;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Request DTO for customer registration with validation annotations.
 * This class encapsulates all the information required for registering a new customer
 * in the e-commerce system and includes validation constraints.
 */
public class CustomerRegistrationRequest {
    
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String password;
    
    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phoneNumber;
    
    private LocalDate dateOfBirth;
    
    /**
     * Default constructor
     */
    public CustomerRegistrationRequest() {
        // Default constructor required for JSON deserialization
    }
    
    /**
     * Parameterized constructor for creating a complete registration request
     * 
     * @param firstName Customer's first name
     * @param lastName Customer's last name
     * @param email Customer's email address
     * @param password Customer's password
     * @param phoneNumber Customer's phone number
     * @param dateOfBirth Customer's date of birth
     */
    public CustomerRegistrationRequest(String firstName, String lastName, String email, 
                                      String password, String phoneNumber, LocalDate dateOfBirth) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
    }
    
    /**
     * Get customer first name
     * 
     * @return Customer's first name
     */
    public String getFirstName() {
        return firstName;
    }
    
    /**
     * Set customer first name
     * 
     * @param firstName Customer's first name
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    /**
     * Get customer last name
     * 
     * @return Customer's last name
     */
    public String getLastName() {
        return lastName;
    }
    
    /**
     * Set customer last name
     * 
     * @param lastName Customer's last name
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    /**
     * Get customer email
     * 
     * @return Customer's email address
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Set customer email
     * 
     * @param email Customer's email address
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Get customer password
     * 
     * @return Customer's password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Set customer password
     * 
     * @param password Customer's password
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * Get customer phone number
     * 
     * @return Customer's phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    /**
     * Set customer phone number
     * 
     * @param phoneNumber Customer's phone number
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    /**
     * Get customer date of birth
     * 
     * @return Customer's date of birth
     */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    /**
     * Set customer date of birth
     * 
     * @param dateOfBirth Customer's date of birth
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    @Override
    public String toString() {
        // Exclude password from toString for security purposes
        return "CustomerRegistrationRequest{" +
               "firstName='" + firstName + '\'' +
               ", lastName='" + lastName + '\'' +
               ", email='" + email + '\'' +
               ", phoneNumber='" + phoneNumber + '\'' +
               ", dateOfBirth=" + dateOfBirth +
               '}';
    }
    
    // TODO: Add additional validations for complex password requirements if needed
    // FIXME: Consider implementing additional validation for date of birth to ensure customer is of legal age
}