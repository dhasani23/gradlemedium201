package com.gradlemedium201.datamodel.repository;

import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository interface for Payment entity operations with transaction tracking.
 * Provides methods for finding payments related to orders, by status, transaction ID, and date range.
 * Also includes aggregate functions for payment amount calculations.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Finds all payments associated with a specific order
     *
     * @param order the order for which to find payments
     * @return list of payments for the specified order
     */
    List<Payment> findByOrder(Order order);
    
    /**
     * Finds all payments with a specific status
     *
     * @param status the payment status to search for
     * @return list of payments with the specified status
     */
    List<Payment> findByStatus(String status);
    
    /**
     * Finds a payment by its transaction ID
     *
     * @param transactionId the external transaction ID to search for
     * @return an Optional containing the payment if found, or empty if not found
     */
    Optional<Payment> findByTransactionId(String transactionId);
    
    /**
     * Finds all payments with payment dates within the specified range
     *
     * @param startDate the beginning of the date range (inclusive)
     * @param endDate the end of the date range (inclusive)
     * @return list of payments within the date range
     */
    List<Payment> findByPaymentDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Calculates the sum of payment amounts for a specific status
     *
     * @param status the payment status to filter by
     * @return the total sum of payment amounts for the specified status
     */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") String status);
    
    /**
     * Finds all payments for a specific order sorted by payment date in descending order
     *
     * @param order the order for which to find payments
     * @return list of payments sorted by payment date (newest first)
     */
    List<Payment> findByOrderOrderByPaymentDateDesc(Order order);
    
    /**
     * Finds all payments with a specific payment method
     *
     * @param paymentMethod the payment method to search for
     * @return list of payments with the specified payment method
     */
    List<Payment> findByPaymentMethod(String paymentMethod);
    
    /**
     * Counts the number of payments with a specific status
     *
     * @param status the payment status to count
     * @return the count of payments with the specified status
     */
    long countByStatus(String status);
    
    /**
     * Finds all payments with amount greater than or equal to the specified value
     *
     * @param amount the minimum payment amount to search for
     * @return list of payments with amount greater than or equal to the specified value
     */
    List<Payment> findByAmountGreaterThanEqual(BigDecimal amount);
    
    /**
     * Finds all payments associated with a specific order and having a specific status
     * 
     * @param order the order for which to find payments
     * @param status the payment status to filter by
     * @return list of payments for the specified order with the specified status
     */
    List<Payment> findByOrderAndStatus(Order order, String status);
    
    /**
     * Calculates the average payment amount for a specific status
     * 
     * @param status the payment status to filter by
     * @return the average payment amount for the specified status
     */
    @Query("SELECT AVG(p.amount) FROM Payment p WHERE p.status = :status")
    BigDecimal calculateAverageAmountByStatus(@Param("status") String status);
    
    // TODO: Add method to find payments by reference code pattern
    
    // FIXME: The query for finding payments by multiple statuses needs optimization
}