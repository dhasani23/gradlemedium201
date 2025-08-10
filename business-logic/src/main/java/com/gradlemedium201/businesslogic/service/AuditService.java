package com.gradlemedium201.businesslogic.service;

import com.gradlemedium201.datamodel.entity.AuditLog;
import com.gradlemedium201.businesslogic.repository.AuditRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service class for audit trail management including logging business operations,
 * tracking changes, and maintaining audit history.
 */
@Service
public class AuditService {

    private static final Logger LOGGER = Logger.getLogger(AuditService.class.getName());
    
    private final AuditRepository auditRepository;

    /**
     * Constructor for dependency injection
     * 
     * @param auditRepository Repository for audit log data
     */
    @Autowired
    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    /**
     * Logs a business operation for audit trail
     * 
     * @param operation The business operation performed (e.g., "CREATE", "UPDATE", "DELETE")
     * @param entityType Type of entity (e.g., "Customer", "Order", "Product")
     * @param entityId ID of the affected entity
     * @param userId ID of the user performing the operation
     */
    @Transactional
    public void logOperation(String operation, String entityType, Long entityId, Long userId) {
        LOGGER.info(String.format("Logging operation: %s on %s (ID: %d) by user %d", 
                operation, entityType, entityId, userId));
        
        AuditLog auditLog = new AuditLog();
        auditLog.setOperation(operation);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setUserId(userId);
        auditLog.setTimestamp(LocalDateTime.now());
        auditLog.setDetails("Operation: " + operation);
        
        auditRepository.save(auditLog);
    }

    /**
     * Logs data changes for audit trail
     * 
     * @param entityType Type of entity (e.g., "Customer", "Order", "Product")
     * @param entityId ID of the affected entity
     * @param oldValue The original value before change
     * @param newValue The new value after change
     */
    @Transactional
    public void logDataChange(String entityType, Long entityId, String oldValue, String newValue) {
        LOGGER.info(String.format("Logging data change on %s (ID: %d)", entityType, entityId));
        
        AuditLog auditLog = new AuditLog();
        auditLog.setOperation("DATA_CHANGE");
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setTimestamp(LocalDateTime.now());
        
        // Build detailed description of the change
        StringBuilder details = new StringBuilder();
        details.append("Data change: ")
               .append("\nOld value: ").append(oldValue)
               .append("\nNew value: ").append(newValue);
        
        auditLog.setDetails(details.toString());
        
        // TODO: Add user context to track who made the change
        auditLog.setUserId(0L); // Default system user until context is implemented
        
        auditRepository.save(auditLog);
    }

    /**
     * Retrieves audit history for a specific entity
     * 
     * @param entityType Type of entity (e.g., "Customer", "Order", "Product")
     * @param entityId ID of the entity
     * @return List of audit log entries for the entity
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditHistory(String entityType, Long entityId) {
        LOGGER.info(String.format("Retrieving audit history for %s (ID: %d)", entityType, entityId));
        
        return auditRepository.findByEntityTypeAndEntityIdOrderByTimestampDesc(entityType, entityId);
    }

    /**
     * Searches audit logs by date range and operation type
     * 
     * @param startDate Starting date for search range
     * @param endDate Ending date for search range
     * @param operation Type of operation to filter by (nullable for all operations)
     * @return List of matching audit log entries
     */
    @Transactional(readOnly = true)
    public List<AuditLog> searchAuditLogs(LocalDate startDate, LocalDate endDate, String operation) {
        LOGGER.info(String.format("Searching audit logs from %s to %s with operation filter: %s", 
                startDate, endDate, operation != null ? operation : "ALL"));
        
        // Convert LocalDate to LocalDateTime for timestamp range
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay().minusNanos(1);
        
        if (operation != null && !operation.isEmpty()) {
            return auditRepository.findByTimestampBetweenAndOperationOrderByTimestampDesc(
                    startDateTime, endDateTime, operation);
        } else {
            return auditRepository.findByTimestampBetweenOrderByTimestampDesc(
                    startDateTime, endDateTime);
        }
    }

    /**
     * Generates an audit report for a specified period
     * 
     * @param startDate Starting date for the report period
     * @param endDate Ending date for the report period
     * @return AuditReport containing summary data and statistics
     */
    @Transactional(readOnly = true)
    public AuditReport generateAuditReport(LocalDate startDate, LocalDate endDate) {
        LOGGER.info(String.format("Generating audit report from %s to %s", startDate, endDate));
        
        // Convert LocalDate to LocalDateTime for timestamp range
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay().minusNanos(1);
        
        // Retrieve audit logs for the period
        List<AuditLog> auditLogs = auditRepository.findByTimestampBetweenOrderByTimestampDesc(
                startDateTime, endDateTime);
        
        // Create and populate the audit report
        AuditReport report = new AuditReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalRecords(auditLogs.size());
        
        // Process logs to extract summary statistics
        report.setOperationCounts(countOperationTypes(auditLogs));
        report.setEntityTypeCounts(countEntityTypes(auditLogs));
        
        // Calculate average operations per day
        long daysBetween = endDate.toEpochDay() - startDate.toEpochDay() + 1;
        report.setAverageOperationsPerDay((double) auditLogs.size() / daysBetween);
        
        return report;
    }
    
    /**
     * Helper method to count operations by type
     * 
     * @param auditLogs List of audit logs to analyze
     * @return Map of operation types to their counts
     */
    private java.util.Map<String, Integer> countOperationTypes(List<AuditLog> auditLogs) {
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        
        for (AuditLog log : auditLogs) {
            String operation = log.getOperation();
            counts.put(operation, counts.getOrDefault(operation, 0) + 1);
        }
        
        return counts;
    }
    
    /**
     * Helper method to count entity types
     * 
     * @param auditLogs List of audit logs to analyze
     * @return Map of entity types to their counts
     */
    private java.util.Map<String, Integer> countEntityTypes(List<AuditLog> auditLogs) {
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        
        for (AuditLog log : auditLogs) {
            String entityType = log.getEntityType();
            counts.put(entityType, counts.getOrDefault(entityType, 0) + 1);
        }
        
        return counts;
    }
    
    /**
     * Inner class representing an audit report with summary statistics
     */
    public static class AuditReport {
        private LocalDate startDate;
        private LocalDate endDate;
        private int totalRecords;
        private java.util.Map<String, Integer> operationCounts;
        private java.util.Map<String, Integer> entityTypeCounts;
        private double averageOperationsPerDay;
        
        // Getters and setters
        public LocalDate getStartDate() {
            return startDate;
        }
        
        public void setStartDate(LocalDate startDate) {
            this.startDate = startDate;
        }
        
        public LocalDate getEndDate() {
            return endDate;
        }
        
        public void setEndDate(LocalDate endDate) {
            this.endDate = endDate;
        }
        
        public int getTotalRecords() {
            return totalRecords;
        }
        
        public void setTotalRecords(int totalRecords) {
            this.totalRecords = totalRecords;
        }
        
        public java.util.Map<String, Integer> getOperationCounts() {
            return operationCounts;
        }
        
        public void setOperationCounts(java.util.Map<String, Integer> operationCounts) {
            this.operationCounts = operationCounts;
        }
        
        public java.util.Map<String, Integer> getEntityTypeCounts() {
            return entityTypeCounts;
        }
        
        public void setEntityTypeCounts(java.util.Map<String, Integer> entityTypeCounts) {
            this.entityTypeCounts = entityTypeCounts;
        }
        
        public double getAverageOperationsPerDay() {
            return averageOperationsPerDay;
        }
        
        public void setAverageOperationsPerDay(double averageOperationsPerDay) {
            this.averageOperationsPerDay = averageOperationsPerDay;
        }
    }
}