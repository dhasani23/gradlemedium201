package com.gradlemedium201.datamodel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.gradlemedium201.datamodel.entity.Customer;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository interface for Customer entity operations.
 * This interface provides standard CRUD operations inherited from JpaRepository
 * along with custom query methods for Customer-specific operations.
 * 
 * The repository allows searching for customers by various criteria like email,
 * phone number, name, and activity status.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Finds a customer by their email address.
     * Email addresses are unique within the system.
     * 
     * @param email the email address to search for
     * @return an Optional containing the customer if found, empty otherwise
     */
    Optional<Customer> findByEmail(String email);
    
    /**
     * Finds a customer by their phone number.
     * 
     * @param phoneNumber the phone number to search for
     * @return an Optional containing the customer if found, empty otherwise
     */
    Optional<Customer> findByPhoneNumber(String phoneNumber);
    
    /**
     * Finds customers by matching both first name and last name.
     * This may return multiple results if more than one customer has the same name.
     * 
     * @param firstName the first name to search for
     * @param lastName the last name to search for
     * @return a List of customers matching the given name
     */
    List<Customer> findByFirstNameAndLastName(String firstName, String lastName);
    
    /**
     * Finds all customers with active status set to true.
     * 
     * @return a List of all active customers
     */
    List<Customer> findByActiveTrue();
    
    /**
     * Counts the total number of customers with active status set to true.
     * 
     * @return the count of active customers
     */
    long countByActiveTrue();
    
    /**
     * Finds customers whose first name starts with the provided prefix.
     * This method uses case-insensitive comparison.
     * 
     * @param prefix the starting characters of first name to search for
     * @return a List of customers with matching first name prefix
     * 
     * TODO: Add pagination support for potentially large result sets
     */
    List<Customer> findByFirstNameStartingWithIgnoreCase(String prefix);
    
    /**
     * Finds customers from a specific city.
     * 
     * @param city the city to search for
     * @return a List of customers from the specified city
     */
    List<Customer> findByCity(String city);
    
    /**
     * Finds customers by state with custom query for optimization.
     * This demonstrates using JPQL for more complex queries.
     * 
     * @param state the state abbreviation to search for
     * @return a List of customers from the specified state
     * 
     * FIXME: Consider adding index on state column for performance
     */
    @Query("SELECT c FROM Customer c WHERE c.state = :state ORDER BY c.lastName, c.firstName")
    List<Customer> findByStateOrderByName(String state);
}