package com.gradlemedium201.commonutils.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import com.gradlemedium201.commonutils.constants.ApplicationConstants;

/**
 * BaseDTO
 * 
 * Base data transfer object providing common fields and methods for all DTOs in the application.
 * This class serves as the foundation for all data transfer objects within the system,
 * providing standardized attributes for identification, auditing, and versioning.
 * 
 * @version 1.0
 * @since Java 8
 */
public class BaseDTO implements Serializable {
    
    /** Serial version UID for serialization */
    private static final long serialVersionUID = 1L;
    
    /**
     * Unique identifier for the entity
     */
    private Long id;
    
    /**
     * Timestamp when the entity was created
     */
    private LocalDateTime createdDate;
    
    /**
     * Timestamp when the entity was last modified
     */
    private LocalDateTime lastModifiedDate;
    
    /**
     * Version number for optimistic locking
     */
    private Integer version;
    
    /**
     * Default constructor
     */
    public BaseDTO() {
        // Initialize version to 0 for new instances
        this.version = 0;
        
        // Set created and modified dates to current time
        LocalDateTime now = LocalDateTime.now();
        this.createdDate = now;
        this.lastModifiedDate = now;
    }
    
    /**
     * Parameterized constructor
     * 
     * @param id The unique identifier
     */
    public BaseDTO(Long id) {
        this();
        this.id = id;
    }
    
    /**
     * Full parameterized constructor
     * 
     * @param id The unique identifier
     * @param createdDate Creation timestamp
     * @param lastModifiedDate Last modification timestamp
     * @param version Version for optimistic locking
     */
    public BaseDTO(Long id, LocalDateTime createdDate, LocalDateTime lastModifiedDate, Integer version) {
        this.id = id;
        this.createdDate = createdDate;
        this.lastModifiedDate = lastModifiedDate;
        this.version = version;
    }

    /**
     * Get the unique identifier
     * 
     * @return The unique identifier
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the unique identifier
     * 
     * @param id The unique identifier
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the creation date
     * 
     * @return The creation date
     */
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    /**
     * Set the creation date
     * 
     * @param createdDate The creation date
     */
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    /**
     * Get the last modified date
     * 
     * @return The last modified date
     */
    public LocalDateTime getLastModifiedDate() {
        return lastModifiedDate;
    }

    /**
     * Set the last modified date
     * 
     * @param lastModifiedDate The last modified date
     */
    public void setLastModifiedDate(LocalDateTime lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }

    /**
     * Get the version
     * 
     * @return The version number
     */
    public Integer getVersion() {
        return version;
    }

    /**
     * Set the version
     * 
     * @param version The version number
     */
    public void setVersion(Integer version) {
        this.version = version;
    }
    
    /**
     * Update the last modified date to the current time
     */
    public void updateLastModifiedDate() {
        this.lastModifiedDate = LocalDateTime.now();
    }
    
    /**
     * Increment the version number
     */
    public void incrementVersion() {
        if (this.version == null) {
            this.version = 1;
        } else {
            this.version++;
        }
    }

    /**
     * Check if two DTOs are equal based on their IDs
     * 
     * @param obj The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        
        BaseDTO other = (BaseDTO) obj;
        return Objects.equals(id, other.id);
    }

    /**
     * Generate hash code based on ID
     * 
     * @return The hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Generate string representation of the DTO
     * 
     * @return String representation with all fields
     */
    @Override
    public String toString() {
        return "BaseDTO [" +
                "id=" + id +
                ", createdDate=" + createdDate +
                ", lastModifiedDate=" + lastModifiedDate +
                ", version=" + version +
                ']';
    }
    
    // TODO: Consider adding serialization/deserialization helpers for common date formats
    
    // FIXME: The equals method only compares IDs which might not be sufficient for all use cases
}