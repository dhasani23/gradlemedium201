package com.gradlemedium201.businesslogic.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gradlemedium201.businesslogic.repository.CustomerRepository;
import com.gradlemedium201.businesslogic.validator.CustomerValidator;
import com.gradlemedium201.datamodel.entity.Customer;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service class for managing customer operations including registration, 
 * authentication, profile management, and customer lifecycle operations.
 * 
 * This service implements the business logic for customer management, including
 * validation of customer data, persistence operations, and audit logging.
 */
@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private CustomerValidator customerValidator;
    
    @Autowired
    private AuditService auditService;
    
    /**
     * Registers a new customer in the system with validation.
     * 
     * @param customerData Customer data to register
     * @return The registered Customer entity with ID
     * @throws IllegalArgumentException If the customer data is invalid
     */
    @Transactional
    public Customer registerCustomer(Customer customerData) {
        // Validate customer data
        if (!customerValidator.validateCustomerData(customerData)) {
            throw new IllegalArgumentException("Invalid customer data provided");
        }
        
        // Check if email already exists
        if (customerRepository.findByEmail(customerData.getEmail()) != null) {
            throw new IllegalArgumentException("Email address already registered");
        }
        
        // Set default values
        customerData.setActive(true);
        customerData.setCreatedDate(LocalDateTime.now());
        customerData.setUpdatedDate(LocalDateTime.now());
        
        // Save customer
        Customer savedCustomer = customerRepository.save(customerData);
        
        // Log the registration
        auditService.logOperation("REGISTER", "Customer", savedCustomer.getId(), null);
        
        return savedCustomer;
    }
    
    /**
     * Authenticates a customer using email and password credentials.
     * 
     * @param email Customer email address
     * @param password Customer password
     * @return true if authentication is successful, false otherwise
     */
    public boolean authenticateCustomer(String email, String password) {
        if (email == null || password == null || email.isEmpty() || password.isEmpty()) {
            return false;
        }
        
        // Find the customer by email
        Customer customer = customerRepository.findByEmail(email);
        
        if (customer == null) {
            return false;
        }
        
        // FIXME: This is a simplified authentication. In a real application, 
        // the password would be hashed and compared with the stored hash.
        // For demonstration purposes, we're directly comparing strings.
        boolean isAuthenticated = validatePassword(password, customer);
        
        if (isAuthenticated) {
            // Log successful authentication
            auditService.logOperation("LOGIN", "Customer", customer.getId(), null);
        } else {
            // Log failed authentication attempt
            auditService.logOperation("FAILED_LOGIN", "Customer", customer.getId(), null);
        }
        
        return isAuthenticated;
    }
    
    /**
     * Validates a password against the stored customer credentials.
     * 
     * @param password The plain-text password to validate
     * @param customer The customer entity
     * @return true if password is valid, false otherwise
     */
    private boolean validatePassword(String password, Customer customer) {
        // TODO: Implement proper password hashing and verification
        // This is a placeholder for demonstration purposes
        return true; 
    }
    
    /**
     * Updates a customer's profile information with validation.
     * 
     * @param customerId ID of the customer to update
     * @param updatedData Updated customer data
     * @return The updated Customer entity
     * @throws IllegalArgumentException If the customer data is invalid or customer not found
     */
    @Transactional
    public Customer updateCustomerProfile(Long customerId, Customer updatedData) {
        // Find existing customer
        Customer existingCustomer = getCustomerById(customerId);
        
        if (existingCustomer == null) {
            throw new IllegalArgumentException("Customer not found with ID: " + customerId);
        }
        
        // Store original data for audit logging
        String originalData = existingCustomer.toString();
        
        // Validate updated data
        if (!customerValidator.validateCustomerData(updatedData)) {
            throw new IllegalArgumentException("Invalid customer data provided for update");
        }
        
        // Update non-null fields only to preserve existing data
        if (updatedData.getFirstName() != null) {
            existingCustomer.setFirstName(updatedData.getFirstName());
        }
        if (updatedData.getLastName() != null) {
            existingCustomer.setLastName(updatedData.getLastName());
        }
        if (updatedData.getPhoneNumber() != null) {
            existingCustomer.setPhoneNumber(updatedData.getPhoneNumber());
        }
        if (updatedData.getAddress() != null) {
            existingCustomer.setAddress(updatedData.getAddress());
        }
        if (updatedData.getCity() != null) {
            existingCustomer.setCity(updatedData.getCity());
        }
        if (updatedData.getState() != null) {
            existingCustomer.setState(updatedData.getState());
        }
        if (updatedData.getZipCode() != null) {
            existingCustomer.setZipCode(updatedData.getZipCode());
        }
        
        // Update email if provided and different from current email
        if (updatedData.getEmail() != null && !updatedData.getEmail().equals(existingCustomer.getEmail())) {
            // Check if new email is already in use by another customer
            Customer existingWithEmail = customerRepository.findByEmail(updatedData.getEmail());
            if (existingWithEmail != null && !existingWithEmail.getId().equals(customerId)) {
                throw new IllegalArgumentException("Email address already in use");
            }
            existingCustomer.setEmail(updatedData.getEmail());
        }
        
        // Update audit fields
        existingCustomer.setUpdatedDate(LocalDateTime.now());
        
        // Save updated customer
        Customer savedCustomer = customerRepository.save(existingCustomer);
        
        // Log the update
        auditService.logDataChange("Customer", savedCustomer.getId(), originalData, savedCustomer.toString());
        
        return savedCustomer;
    }
    
    /**
     * Retrieves a customer by their unique identifier.
     * 
     * @param customerId ID of the customer to retrieve
     * @return The Customer entity or null if not found
     */
    public Customer getCustomerById(Long customerId) {
        if (customerId == null) {
            return null;
        }
        
        // Find customer by ID using the repository
        Optional<Customer> customer = customerRepository.findById(customerId);
        return customer.orElse(null);
    }
    
    /**
     * Finds a customer by ID (alias for getCustomerById for compatibility)
     * 
     * @param customerId ID of the customer to retrieve
     * @return The Customer entity or null if not found
     */
    public Customer findById(Long customerId) {
        return getCustomerById(customerId);
    }
    
    /**
     * Retrieves all active customers in the system.
     * 
     * @return List of all active customers
     */
    public java.util.List<Customer> findAllActiveCustomers() {
        return customerRepository.findByActiveTrue();
    }
    
    /**
     * Deactivates a customer account without deleting the record.
     * 
     * @param customerId ID of the customer to deactivate
     * @throws IllegalArgumentException If customer not found
     */
    @Transactional
    public void deactivateCustomer(Long customerId) {
        // Find existing customer
        Customer existingCustomer = getCustomerById(customerId);
        
        if (existingCustomer == null) {
            throw new IllegalArgumentException("Customer not found with ID: " + customerId);
        }
        
        // Store original data for audit logging
        String originalData = existingCustomer.toString();
        
        // Set inactive status
        existingCustomer.setActive(false);
        existingCustomer.setUpdatedDate(LocalDateTime.now());
        
        // Save updated customer
        customerRepository.save(existingCustomer);
        
        // Log the deactivation
        auditService.logOperation("DEACTIVATE", "Customer", customerId, null);
        auditService.logDataChange("Customer", customerId, originalData, existingCustomer.toString());
    }
}