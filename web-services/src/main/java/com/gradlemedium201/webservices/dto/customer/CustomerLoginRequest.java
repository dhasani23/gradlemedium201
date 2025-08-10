package com.gradlemedium201.webservices.dto.customer;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Email;

/**
 * Request DTO for customer login credentials.
 * This class encapsulates the data required for customer authentication,
 * including email and password validation.
 */
public class CustomerLoginRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
    
    // Flag to remember user session
    private boolean rememberMe;

    /**
     * Default constructor
     */
    public CustomerLoginRequest() {
        // Default constructor required for JSON deserialization
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param email Customer email for login
     * @param password Customer password for login
     * @param rememberMe Flag to remember user session
     */
    public CustomerLoginRequest(String email, String password, boolean rememberMe) {
        this.email = email;
        this.password = password;
        this.rememberMe = rememberMe;
    }

    /**
     * Get login email
     * 
     * @return The customer's email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Set login email
     * 
     * @param email The customer's email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Get login password
     * 
     * @return The customer's password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Set login password
     * 
     * @param password The customer's password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * Get remember me flag
     * 
     * @return True if the user session should be remembered, false otherwise
     */
    public boolean isRememberMe() {
        return rememberMe;
    }
    
    /**
     * Set remember me flag
     * 
     * @param rememberMe True if the user session should be remembered, false otherwise
     */
    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
    
    @Override
    public String toString() {
        // Security best practice: don't include password in toString
        return "CustomerLoginRequest{" +
               "email='" + email + '\'' +
               ", rememberMe=" + rememberMe +
               '}';
    }
}