package com.gradlemedium201.businesslogic.repository;

import com.gradlemedium201.datamodel.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for payment data access operations with transaction history management.
 * Provides methods to retrieve payment information based on different criteria such as customer ID,
 * payment status, and transaction ID.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Finds all payments associated with a specific customer.
     *
     * @param customerId the ID of the customer
     * @return list of payments for the given customer
     */
    @Query("SELECT p FROM Payment p WHERE p.order.customer.id = :customerId ORDER BY p.paymentDate DESC")
    List<Payment> findByCustomerId(@Param("customerId") Long customerId);

    /**
     * Finds all payments with a specific status.
     * 
     * @param status the payment status to filter by (e.g., "COMPLETED", "FAILED", "PENDING")
     * @return list of payments with the given status
     */
    @Query("SELECT p FROM Payment p WHERE p.status = :status")
    List<Payment> findByStatus(@Param("status") String status);

    /**
     * Finds a payment by its transaction ID.
     * The transaction ID is a unique identifier assigned by the payment processor.
     *
     * @param transactionId the transaction ID to search for
     * @return Optional containing the payment with the given transaction ID, or empty if not found
     */
    Optional<Payment> findByTransactionId(String transactionId);

    /**
     * Finds all payments that have failed.
     * This is a convenience method that calls findByStatus with "FAILED".
     *
     * @return list of failed payments
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'FAILED' ORDER BY p.paymentDate DESC")
    List<Payment> findFailedPayments();
    
    /**
     * Finds payments by order ID.
     * 
     * @param orderId the ID of the order
     * @return list of payments associated with the given order
     */
    @Query("SELECT p FROM Payment p WHERE p.order.id = :orderId")
    List<Payment> findByOrderId(@Param("orderId") Long orderId);
    
    /**
     * Finds recent payments for a customer within a specific timeframe.
     * 
     * @param customerId the ID of the customer
     * @param days the number of days to look back
     * @return list of recent payments for the customer
     */
    @Query("SELECT p FROM Payment p WHERE p.order.customer.id = :customerId AND p.paymentDate >= CURRENT_DATE - :days ORDER BY p.paymentDate DESC")
    List<Payment> findRecentPaymentsByCustomer(@Param("customerId") Long customerId, @Param("days") Integer days);
    
    /**
     * Finds payments with a specific payment method.
     * 
     * @param paymentMethod the payment method to filter by (e.g., "CREDIT_CARD", "PAYPAL")
     * @return list of payments made with the given payment method
     */
    List<Payment> findByPaymentMethod(String paymentMethod);
    
    /**
     * Finds payments with payment date greater than the specified date.
     * 
     * @param date the date to filter payments after
     * @return list of payments made after the specified date, ordered by payment date
     */
    List<Payment> findByPaymentDateGreaterThanOrderByPaymentDateDesc(java.time.LocalDateTime date);
    
    /**
     * Finds payments for a customer by order's customer ID.
     * 
     * @param customerId the ID of the customer
     * @return list of payments associated with the given customer
     */
    @Query("SELECT p FROM Payment p WHERE p.order.customer.id = :customerId")
    List<Payment> findByOrderCustomerId(@Param("customerId") Long customerId);
    
    /**
     * TODO: Add method to find payments by date range
     * This will allow for searching payments within a specific time period
     */
    
    /**
     * FIXME: The findByStatus method might need optimization for large result sets
     * Consider adding pagination support or limiting results
     */
}