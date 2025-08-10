package com.gradlemedium201.businesslogic.repository;

import com.gradlemedium201.businesslogic.enums.OrderStatus;
import com.gradlemedium201.datamodel.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for order data access operations with complex queries for order management.
 * Provides methods for finding orders by customer, status, date range, and special conditions.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Find all orders placed by a specific customer
     *
     * @param customerId the ID of the customer
     * @return list of orders for the customer
     */
    @Query("SELECT o FROM Order o WHERE o.customer.id = :customerId ORDER BY o.orderDate DESC")
    List<Order> findByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * Find orders by their current status
     *
     * @param status the order status to filter by
     * @return list of orders with the specified status
     */
    @Query("SELECT o FROM Order o WHERE o.status = :status ORDER BY o.orderDate DESC")
    List<Order> findByStatus(@Param("status") OrderStatus status);
    
    /**
     * Find orders placed within a specific date range
     *
     * @param startDate the start date of the range (inclusive)
     * @param endDate the end date of the range (inclusive)
     * @return list of orders within the date range
     */
    @Query("SELECT o FROM Order o WHERE CAST(o.orderDate AS LocalDate) BETWEEN :startDate AND :endDate ORDER BY o.orderDate DESC")
    List<Order> findByOrderDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    /**
     * Find all orders with PENDING status
     * 
     * @return list of pending orders ordered by date
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'PENDING' ORDER BY o.orderDate ASC")
    List<Order> findPendingOrders();
    
    /**
     * Find all pending orders older than a specified number of days
     * 
     * @param days number of days
     * @return list of stale pending orders
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'PENDING' AND o.orderDate < CURRENT_DATE - :days")
    List<Order> findStalePendingOrders(@Param("days") int days);
    
    /**
     * Find orders requiring follow-up (delivered but not reviewed within 7 days)
     * 
     * @return list of orders requiring follow-up
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'DELIVERED' AND o.orderDate < CURRENT_DATE - 7 AND NOT EXISTS " +
           "(SELECT r FROM Review r WHERE r.order = o)")
    List<Order> findOrdersRequiringFollowUp();
    
    /**
     * Calculate the total sales amount for orders in a specific status
     * 
     * @param status the order status
     * @return the total sales amount
     */
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = :status")
    Double calculateTotalSalesByStatus(@Param("status") OrderStatus status);
    
    /**
     * Find high-value orders (orders with total amount greater than specified value)
     * 
     * @param amount the minimum total amount
     * @return list of high-value orders
     */
    @Query("SELECT o FROM Order o WHERE o.totalAmount > :amount ORDER BY o.totalAmount DESC")
    List<Order> findHighValueOrders(@Param("amount") Double amount);
    
    /**
     * Find orders that were created within a specific datetime range
     *
     * @param startDateTime the start datetime of the range (inclusive)
     * @param endDateTime the end datetime of the range (inclusive)
     * @return list of orders within the datetime range
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDateTime AND :endDateTime ORDER BY o.createdAt DESC")
    List<Order> findByCreatedAtBetween(@Param("startDateTime") java.time.LocalDateTime startDateTime, @Param("endDateTime") java.time.LocalDateTime endDateTime);
    // TODO: Add method to find orders with specific product
    
    // FIXME: Optimize query for large result sets with pagination
}