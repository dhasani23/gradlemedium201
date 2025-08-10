package com.gradlemedium201.webservices.controller;

import com.gradlemedium201.businesslogic.service.CustomerService;
import com.gradlemedium201.webservices.dto.ApiResponse;
import com.gradlemedium201.webservices.dto.customer.CustomerRegistrationRequest;
import com.gradlemedium201.webservices.dto.customer.CustomerResponse;
import com.gradlemedium201.webservices.dto.customer.CustomerUpdateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

/**
 * REST controller for customer-related operations including registration, 
 * profile management, and account deactivation.
 */
@RestController
@RequestMapping("/api/customers")
@Validated
public class CustomerController {

    private final CustomerService customerService;
    private final Logger logger;

    /**
     * Constructor for dependency injection
     * 
     * @param customerService Service for customer business logic
     */
    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
        this.logger = LoggerFactory.getLogger(CustomerController.class);
    }

    /**
     * Register a new customer account
     * 
     * @param request Customer registration data
     * @return ResponseEntity containing the registration result
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerCustomer(@Valid @RequestBody CustomerRegistrationRequest request) {
        logger.info("Processing customer registration request for email: {}", request.getEmail());
        
        try {
            // Map the request DTO to domain model
            // In a real implementation, this would typically be done with a mapper
            com.gradlemedium201.datamodel.entity.Customer customer = new com.gradlemedium201.datamodel.entity.Customer();
            customer.setFirstName(request.getFirstName());
            customer.setLastName(request.getLastName());
            customer.setEmail(request.getEmail());
            // customer.setPassword(request.getPassword()); // Password setter doesn't exist in our model, would be encrypted in real impl
            customer.setPhoneNumber(request.getPhoneNumber());
            customer.setDateOfBirth(request.getDateOfBirth());
            
            // Register the customer
            com.gradlemedium201.datamodel.entity.Customer registeredCustomer = customerService.registerCustomer(customer);
            
            // Create response DTO
            CustomerResponse response = mapToCustomerResponse(registeredCustomer);
            
            logger.info("Customer registration successful for email: {}", request.getEmail());
            
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setSuccess(true);
            apiResponse.setMessage("Customer registered successfully");
            apiResponse.setData(response);
            apiResponse.setTimestamp(LocalDateTime.now());
            
            return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("Error during customer registration: {}", e.getMessage(), e);
            
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setSuccess(false);
            apiResponse.setMessage("Registration failed: " + e.getMessage());
            apiResponse.setTimestamp(LocalDateTime.now());
            
            return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get customer profile information
     * 
     * @param customerId ID of the customer
     * @return ResponseEntity containing customer profile data
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse> getCustomerProfile(@PathVariable Long customerId) {
        logger.info("Fetching customer profile for ID: {}", customerId);
        
        try {
            com.gradlemedium201.datamodel.entity.Customer customer = customerService.getCustomerById(customerId);
            
            if (customer == null) {
                logger.warn("Customer not found for ID: {}", customerId);
                
                ApiResponse apiResponse = new ApiResponse();
                apiResponse.setSuccess(false);
                apiResponse.setMessage("Customer not found");
                apiResponse.setTimestamp(LocalDateTime.now());
                
                return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.NOT_FOUND);
            }
            
            CustomerResponse response = mapToCustomerResponse(customer);
            
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setSuccess(true);
            apiResponse.setMessage("Customer profile retrieved successfully");
            apiResponse.setData(response);
            apiResponse.setTimestamp(LocalDateTime.now());
            
            return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving customer profile: {}", e.getMessage(), e);
            
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setSuccess(false);
            apiResponse.setMessage("Error retrieving customer profile: " + e.getMessage());
            apiResponse.setTimestamp(LocalDateTime.now());
            
            return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Update customer profile information
     * 
     * @param customerId ID of the customer to update
     * @param request Updated customer data
     * @return ResponseEntity containing the update result
     */
    @PutMapping("/{customerId}")
    public ResponseEntity<ApiResponse> updateCustomerProfile(
            @PathVariable Long customerId,
            @Valid @RequestBody CustomerUpdateRequest request) {
        
        logger.info("Updating customer profile for ID: {}", customerId);
        
        try {
            // First check if customer exists
            com.gradlemedium201.datamodel.entity.Customer existingCustomer = customerService.getCustomerById(customerId);
            
            if (existingCustomer == null) {
                logger.warn("Customer not found for update, ID: {}", customerId);
                
                ApiResponse apiResponse = new ApiResponse();
                apiResponse.setSuccess(false);
                apiResponse.setMessage("Customer not found");
                apiResponse.setTimestamp(LocalDateTime.now());
                
                return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.NOT_FOUND);
            }
            
            // Map request to customer entity
            // In a real implementation, this would likely be done with a mapper
            existingCustomer.setFirstName(request.getFirstName());
            existingCustomer.setLastName(request.getLastName());
            existingCustomer.setPhoneNumber(request.getPhoneNumber());
            existingCustomer.setDateOfBirth(request.getDateOfBirth());
            
            // Update the customer
            com.gradlemedium201.datamodel.entity.Customer updatedCustomer = customerService.updateCustomerProfile(customerId, existingCustomer);
            
            // Map to response DTO
            CustomerResponse response = mapToCustomerResponse(updatedCustomer);
            
            logger.info("Customer profile updated successfully for ID: {}", customerId);
            
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setSuccess(true);
            apiResponse.setMessage("Customer profile updated successfully");
            apiResponse.setData(response);
            apiResponse.setTimestamp(LocalDateTime.now());
            
            return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error updating customer profile: {}", e.getMessage(), e);
            
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setSuccess(false);
            apiResponse.setMessage("Error updating customer profile: " + e.getMessage());
            apiResponse.setTimestamp(LocalDateTime.now());
            
            return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deactivate customer account
     * 
     * @param customerId ID of the customer to deactivate
     * @return ResponseEntity containing the deactivation result
     */
    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponse> deactivateCustomer(@PathVariable Long customerId) {
        logger.info("Deactivating customer account for ID: {}", customerId);
        
        try {
            // First check if customer exists
            com.gradlemedium201.datamodel.entity.Customer existingCustomer = customerService.getCustomerById(customerId);
            
            if (existingCustomer == null) {
                logger.warn("Customer not found for deactivation, ID: {}", customerId);
                
                ApiResponse apiResponse = new ApiResponse();
                apiResponse.setSuccess(false);
                apiResponse.setMessage("Customer not found");
                apiResponse.setTimestamp(LocalDateTime.now());
                
                return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.NOT_FOUND);
            }
            
            // Deactivate the customer
            customerService.deactivateCustomer(customerId);
            
            logger.info("Customer deactivated successfully for ID: {}", customerId);
            
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setSuccess(true);
            apiResponse.setMessage("Customer account deactivated successfully");
            apiResponse.setTimestamp(LocalDateTime.now());
            
            return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error deactivating customer: {}", e.getMessage(), e);
            
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setSuccess(false);
            apiResponse.setMessage("Error deactivating customer account: " + e.getMessage());
            apiResponse.setTimestamp(LocalDateTime.now());
            
            return new ResponseEntity<ApiResponse>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Maps a Customer entity to a CustomerResponse DTO
     * 
     * @param customer Customer entity to map
     * @return CustomerResponse DTO
     */
    private CustomerResponse mapToCustomerResponse(com.gradlemedium201.datamodel.entity.Customer customer) {
        // In a real implementation, this would likely be done with a mapper like MapStruct
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setFirstName(customer.getFirstName());
        response.setLastName(customer.getLastName());
        response.setEmail(customer.getEmail());
        response.setPhoneNumber(customer.getPhoneNumber());
        // response.setRegistrationDate(customer.getRegistrationDate()); // getRegistrationDate doesn't exist in our model
        response.setActive(customer.isActive());
        
        return response;
    }
}