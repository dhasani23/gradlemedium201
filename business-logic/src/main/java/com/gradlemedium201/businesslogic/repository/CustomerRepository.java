package com.gradlemedium201.businesslogic.repository;

import com.gradlemedium201.datamodel.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for customer data access operations extending JPA repository 
 * with custom query methods for searching and filtering customers.
 * 
 * This repository provides operations to find customers by various criteria such as
 * email, phone number, active status, and registration date range.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    /**
     * Find a customer by their email address.
     * 
     * @param email The email address to search for
     * @return The customer with the given email or null if not found
     */
    Customer findByEmail(String email);
    
    /**
     * Find a customer by their phone number.
     * 
     * @param phoneNumber The phone number to search for
     * @return The customer with the given phone number or null if not found
     */
    Customer findByPhoneNumber(String phoneNumber);
    
    /**
     * Find all active customers.
     * 
     * @return A list of all customers with active status set to true
     */
    @Query("SELECT c FROM Customer c WHERE c.active = true")
    List<Customer> findActiveCustomers();
    
    /**
     * Find all active customers (Spring Data derived method).
     * 
     * @return A list of all customers with active status set to true
     */
    List<Customer> findByActiveTrue();
    
    /**
     * Find customers by registration date range.
     * 
     * @param startDate The start date of the range (inclusive)
     * @param endDate The end date of the range (inclusive)
     * @return A list of customers registered within the specified date range
     */
    @Query("SELECT c FROM Customer c WHERE c.createdDate BETWEEN :startDate AND :endDate")
    List<Customer> findCustomersByRegistrationDate(
            @Param("startDate") LocalDate startDate, 
            @Param("endDate") LocalDate endDate);
    
    // TODO: Add method to find customers by state or zip code for regional marketing
    
    // TODO: Add method to find premium customers (those with order totals above threshold)
    
    // FIXME: Registration date query doesn't account for time component in createdDate field
}