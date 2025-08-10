package com.gradlemedium201.businesslogic.repository;

import com.gradlemedium201.datamodel.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for cart data access operations with session-based cart management.
 * Provides methods to find and manage shopping carts by customer ID, session ID and handle
 * expired carts for cleanup.
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /**
     * Find a shopping cart by customer ID
     *
     * @param customerId the customer identifier
     * @return the cart associated with the customer, or empty Optional if not found
     */
    Optional<Cart> findByCustomerId(Long customerId);
    
    /**
     * Find a shopping cart by session ID for non-authenticated users
     *
     * @param sessionId the unique session identifier
     * @return the cart associated with the session, or empty Optional if not found
     */
    Optional<Cart> findBySessionId(String sessionId);
    
    /**
     * Find expired carts that haven't been updated since the specified date
     * Used for cleanup processes to remove abandoned carts
     *
     * @param expirationDate the date before which carts are considered expired
     * @return a list of expired carts
     */
    @Query("SELECT c FROM Cart c WHERE c.updatedDate < :expirationDate")
    List<Cart> findExpiredCarts(@Param("expirationDate") LocalDateTime expirationDate);
    
    /**
     * Delete a cart by customer ID
     * Used when completing orders or when customer explicitly clears their cart
     *
     * @param customerId the customer identifier
     */
    void deleteByCustomerId(Long customerId);
    
    // TODO: Add method to merge anonymous cart (session-based) with customer cart after login
    
    // FIXME: Current implementation doesn't handle concurrent cart modifications properly
    // Consider adding optimistic locking for cart updates
}