package com.gradlemedium201.webservices.dto.customer;

import java.time.LocalDateTime;

/**
 * Response DTO for customer information without sensitive data.
 * Used for returning customer data to the frontend without exposing
 * sensitive information like passwords or internal system data.
 */
public class CustomerResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDateTime registrationDate;
    private boolean isActive;

    /**
     * Default constructor
     */
    public CustomerResponse() {
    }

    /**
     * Parameterized constructor for quick initialization
     * 
     * @param id Customer unique identifier
     * @param firstName Customer first name
     * @param lastName Customer last name
     * @param email Customer email address
     * @param phoneNumber Customer phone number
     * @param registrationDate Customer registration timestamp
     * @param isActive Customer account active status
     */
    public CustomerResponse(Long id, String firstName, String lastName, String email, 
                           String phoneNumber, LocalDateTime registrationDate, boolean isActive) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.registrationDate = registrationDate;
        this.isActive = isActive;
    }

    /**
     * Get customer full name by combining first and last name
     *
     * @return String containing the customer's full name
     */
    public String getFullName() {
        // Handles null values gracefully
        if (firstName == null && lastName == null) {
            return "";
        } else if (firstName == null) {
            return lastName;
        } else if (lastName == null) {
            return firstName;
        }
        return firstName + " " + lastName;
    }

    /**
     * Get customer ID
     *
     * @return Long customer ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set customer ID
     *
     * @param id customer ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get customer first name
     *
     * @return String customer first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Set customer first name
     *
     * @param firstName customer first name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Get customer last name
     *
     * @return String customer last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Set customer last name
     *
     * @param lastName customer last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Get customer email address
     *
     * @return String customer email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Set customer email address
     *
     * @param email customer email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Get customer phone number
     *
     * @return String customer phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Set customer phone number
     *
     * @param phoneNumber customer phone number to set
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Get customer registration timestamp
     *
     * @return LocalDateTime customer registration timestamp
     */
    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    /**
     * Set customer registration timestamp
     *
     * @param registrationDate customer registration timestamp to set
     */
    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    /**
     * Get customer account active status
     *
     * @return boolean customer account active status
     */
    public boolean isActive() {
        return isActive;
    }

    /**
     * Set customer account active status
     *
     * @param isActive customer account active status to set
     */
    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    @Override
    public String toString() {
        return "CustomerResponse{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", registrationDate=" + registrationDate +
                ", isActive=" + isActive +
                '}';
    }
}