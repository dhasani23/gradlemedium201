package com.gradlemedium201.businesslogic.repository;

import com.gradlemedium201.datamodel.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for audit log data access operations with audit trail queries.
 * 
 * Provides methods for querying audit logs by various criteria including entity type,
 * entity ID, user ID, operation type, and date ranges.
 */
@Repository
public interface AuditRepository extends JpaRepository<AuditLog, Long> {
    
    /**
     * Find audit logs by entity type and ID
     * 
     * @param entityType The type of entity (e.g., "Customer", "Order", "Product")
     * @param entityId The ID of the entity
     * @return List of audit logs for the specified entity
     */
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);
    
    /**
     * Find audit logs by entity type and ID ordered by timestamp descending
     * 
     * @param entityType The type of entity
     * @param entityId The ID of the entity
     * @return List of audit logs for the specified entity sorted by timestamp (newest first)
     */
    List<AuditLog> findByEntityTypeAndEntityIdOrderByTimestampDesc(String entityType, Long entityId);
    
    /**
     * Find audit logs by operation type
     * 
     * @param operation The operation type (e.g., "CREATE", "UPDATE", "DELETE")
     * @return List of audit logs for the specified operation
     */
    List<AuditLog> findByOperation(String operation);
    
    /**
     * Find audit logs within a date range
     * 
     * @param startDate The start date/time of the range
     * @param endDate The end date/time of the range
     * @return List of audit logs within the specified date range
     */
    List<AuditLog> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find audit logs within a date range ordered by timestamp descending
     * 
     * @param startDate The start date/time of the range
     * @param endDate The end date/time of the range
     * @return List of audit logs within the specified date range sorted by timestamp (newest first)
     */
    List<AuditLog> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find audit logs by user ID
     * 
     * @param userId The ID of the user who performed the operations
     * @return List of audit logs for the specified user
     */
    List<AuditLog> findByUserId(Long userId);
    
    /**
     * Find audit logs by date range and operation type
     * 
     * @param startDate The start date/time of the range
     * @param endDate The end date/time of the range
     * @param operation The operation type
     * @return List of audit logs matching the criteria
     */
    List<AuditLog> findByTimestampBetweenAndOperationOrderByTimestampDesc(
            LocalDateTime startDate, LocalDateTime endDate, String operation);
    
    /**
     * Find audit logs by entity type
     * 
     * @param entityType The type of entity
     * @return List of audit logs for the specified entity type
     */
    List<AuditLog> findByEntityType(String entityType);
    
    /**
     * Find audit logs by user ID and date range
     * 
     * @param userId The ID of the user
     * @param startDate The start date/time of the range
     * @param endDate The end date/time of the range
     * @return List of audit logs matching the criteria
     */
    List<AuditLog> findByUserIdAndTimestampBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Count audit logs by operation type
     * 
     * @param operation The operation type
     * @return Count of audit logs for the specified operation
     */
    long countByOperation(String operation);
    
    /**
     * Count audit logs by entity type and date range
     * 
     * @param entityType The type of entity
     * @param startDate The start date/time of the range
     * @param endDate The end date/time of the range
     * @return Count of audit logs matching the criteria
     */
    long countByEntityTypeAndTimestampBetween(String entityType, LocalDateTime startDate, LocalDateTime endDate);
}