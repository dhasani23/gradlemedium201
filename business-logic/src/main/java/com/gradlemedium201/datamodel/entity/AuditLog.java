package com.gradlemedium201.datamodel.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

/**
 * JPA entity representing an audit log entry for tracking system operations and changes
 */
@Entity
@Table(name = "AUDIT_LOG")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "audit_seq")
    @SequenceGenerator(name = "audit_seq", sequenceName = "AUDIT_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "OPERATION", nullable = false)
    private String operation;
    
    @Column(name = "ENTITY_TYPE", nullable = false)
    private String entityType;
    
    @Column(name = "ENTITY_ID", nullable = false)
    private Long entityId;
    
    @Column(name = "USER_ID")
    private Long userId;
    
    @Column(name = "TIMESTAMP", nullable = false)
    private LocalDateTime timestamp;
    
    @Lob
    @Column(name = "DETAILS")
    private String details;

    /**
     * Default constructor
     */
    public AuditLog() {
        // Default constructor required by JPA
    }
    
    /**
     * Creates an audit log entry with required fields
     * 
     * @param operation The operation performed
     * @param entityType The type of entity affected
     * @param entityId The ID of the entity affected
     * @param userId The user who performed the operation
     */
    public AuditLog(String operation, String entityType, Long entityId, Long userId) {
        this.operation = operation;
        this.entityType = entityType;
        this.entityId = entityId;
        this.userId = userId;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the operation
     */
    public String getOperation() {
        return operation;
    }

    /**
     * @param operation the operation to set
     */
    public void setOperation(String operation) {
        this.operation = operation;
    }

    /**
     * @return the entityType
     */
    public String getEntityType() {
        return entityType;
    }

    /**
     * @param entityType the entityType to set
     */
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    /**
     * @return the entityId
     */
    public Long getEntityId() {
        return entityId;
    }

    /**
     * @param entityId the entityId to set
     */
    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    /**
     * @return the userId
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * @param userId the userId to set
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * @return the details
     */
    public String getDetails() {
        return details;
    }

    /**
     * @param details the details to set
     */
    public void setDetails(String details) {
        this.details = details;
    }

    @Override
    public String toString() {
        return "AuditLog [id=" + id + 
               ", operation=" + operation + 
               ", entityType=" + entityType + 
               ", entityId=" + entityId + 
               ", userId=" + userId + 
               ", timestamp=" + timestamp + "]";
    }
}