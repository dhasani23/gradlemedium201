package com.gradlemedium201.datamodel.repository;

import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository interface for Order entity operations with status and date filtering.
 * Provides methods to query orders by customer, status, date range, and order number.
 * 
 * @author Gradle Medium Project
 * @version 1.0
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Finds all orders placed by a specific customer.
     * 
     * @param customer the customer whose orders to find
     * @return a list of orders for the given customer
     */
    List<Order> findByCustomer(Customer customer);
    
    /**
     * Finds all orders with a specific status.
     * 
     * @param status the order status to search for (e.g., "PENDING", "SHIPPED", "DELIVERED")
     * @return a list of orders with the given status
     */
    List<Order> findByStatus(String status);
    
    /**
     * Finds all orders placed within a specific date range.
     * 
     * @param startDate the start date and time of the range (inclusive)
     * @param endDate the end date and time of the range (inclusive)
     * @return a list of orders placed within the given date range
     */
    List<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Finds an order by its unique order number.
     * 
     * @param orderNumber the order number to search for
     * @return an Optional containing the order if found, or empty if not found
     * @see com.gradlemedium201.datamodel.entity.Order#orderNumber
     */
    Optional<Order> findByOrderNumber(String orderNumber);
    
    /**
     * Counts the number of orders with a specific status.
     * 
     * @param status the order status to count
     * @return the number of orders with the given status
     */
    long countByStatus(String status);
    
    /**
     * Finds all orders for a customer with a specific status.
     * 
     * @param customer the customer whose orders to find
     * @param status the order status to filter by
     * @return a list of orders for the given customer with the specified status
     * @see Order#getStatus()
     */
    List<Order> findByCustomerAndStatus(Customer customer, String status);
    
    /**
     * Finds all orders with a total amount greater than the specified value.
     * 
     * @param amount the minimum total amount
     * @return a list of orders with total amount greater than the specified value
     * @see Order#getTotalAmount()
     * @todo Implement currency conversion for multi-currency support
     */
    List<Order> findByTotalAmountGreaterThan(java.math.BigDecimal amount);
    
    /**
     * Finds all orders placed by a specific customer within a date range.
     * 
     * @param customer the customer whose orders to find
     * @param startDate the start date and time of the range (inclusive)
     * @param endDate the end date and time of the range (inclusive)
     * @return a list of orders for the given customer within the specified date range
     * @todo Add pagination support for large result sets
     * @fixme Handle timezone differences correctly between database and application
     */
    List<Order> findByCustomerAndOrderDateBetween(
            Customer customer, 
            LocalDateTime startDate, 
            LocalDateTime endDate);
}