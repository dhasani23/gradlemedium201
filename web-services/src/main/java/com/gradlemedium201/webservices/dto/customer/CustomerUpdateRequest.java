package com.gradlemedium201.webservices.dto.customer;

import java.time.LocalDate;
import javax.validation.constraints.Size;

/**
 * Request DTO for updating customer profile information.
 * This class captures all the fields that can be updated in a customer profile.
 */
public class CustomerUpdateRequest {

    /**
     * Updated first name of the customer.
     * Maximum length is enforced through validation constraints.
     */
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    /**
     * Updated last name of the customer.
     * Maximum length is enforced through validation constraints.
     */
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    /**
     * Updated phone number of the customer.
     * Format validation can be added if specific patterns are required.
     */
    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phoneNumber;

    /**
     * Updated date of birth of the customer.
     * Additional validation could be added to ensure customer is of appropriate age.
     */
    private LocalDate dateOfBirth;

    /**
     * Default constructor
     */
    public CustomerUpdateRequest() {
        // Default constructor required for JSON deserialization
    }

    /**
     * Parameterized constructor for creating a fully populated update request
     *
     * @param firstName   Updated first name
     * @param lastName    Updated last name
     * @param phoneNumber Updated phone number
     * @param dateOfBirth Updated date of birth
     */
    public CustomerUpdateRequest(String firstName, String lastName, String phoneNumber, LocalDate dateOfBirth) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
    }

    /**
     * Get updated first name
     *
     * @return The updated first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Set updated first name
     *
     * @param firstName The updated first name
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Get updated last name
     *
     * @return The updated last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Set updated last name
     *
     * @param lastName The updated last name
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Get updated phone number
     * 
     * @return The updated phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Set updated phone number
     * 
     * @param phoneNumber The updated phone number
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Get updated date of birth
     * 
     * @return The updated date of birth
     */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    /**
     * Set updated date of birth
     * 
     * @param dateOfBirth The updated date of birth
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    /**
     * Returns string representation of CustomerUpdateRequest
     * 
     * @return String representation of this object
     */
    @Override
    public String toString() {
        return "CustomerUpdateRequest{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                '}';
    }

    // TODO: Add additional validation methods if complex validation is required
    // TODO: Consider adding custom validation annotations for specific business rules
}