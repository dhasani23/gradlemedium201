package com.gradlemedium201.datamodel.entity;

import java.time.LocalDateTime;
import javax.persistence.*;

/**
 * Abstract base entity class providing common audit fields for all entities in the system.
 * This class implements fields for tracking creation and modification information,
 * as well as optimistic locking via a version field.
 * 
 * All entities in the system should extend this class to inherit standard
 * auditing capabilities.
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;
    
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;
    
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
    
    @Version
    @Column(name = "version")
    private Long version;
    
    @Column(name = "created_by", length = 50, nullable = false, updatable = false)
    private String createdBy;
    
    @Column(name = "updated_by", length = 50)
    private String updatedBy;
    
    /**
     * Pre-persist lifecycle hook to automatically set created date and updated date
     * before entity is persisted for the first time.
     */
    @PrePersist
    protected void onCreate() {
        this.createdDate = LocalDateTime.now();
        this.updatedDate = this.createdDate;
        
        // FIXME: Replace with actual user from security context when security is implemented
        if (this.createdBy == null) {
            this.createdBy = "system";
        }
        this.updatedBy = this.createdBy;
    }
    
    /**
     * Pre-update lifecycle hook to automatically update the updated date
     * whenever the entity is updated.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = LocalDateTime.now();
        
        // FIXME: Replace with actual user from security context when security is implemented
        if (this.updatedBy == null) {
            this.updatedBy = "system";
        }
    }
    
    /**
     * Gets the entity identifier
     * 
     * @return the primary key id
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets the entity identifier
     * 
     * @param id the primary key id to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets the creation timestamp
     * 
     * @return timestamp when entity was created
     */
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
    /**
     * Sets the creation timestamp
     * 
     * @param createdDate timestamp to set as creation date
     */
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
    
    /**
     * Gets the last update timestamp
     * 
     * @return timestamp when entity was last updated
     */
    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }
    
    /**
     * Sets the last update timestamp
     * 
     * @param updatedDate timestamp to set as update date
     */
    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }
    
    /**
     * Gets the version used for optimistic locking
     * 
     * @return the version number
     */
    public Long getVersion() {
        return version;
    }
    
    /**
     * Sets the version used for optimistic locking
     * 
     * @param version the version number to set
     */
    public void setVersion(Long version) {
        this.version = version;
    }
    
    /**
     * Gets the username of the user who created the entity
     * 
     * @return the creator's username
     */
    public String getCreatedBy() {
        return createdBy;
    }
    
    /**
     * Sets the username of the user who created the entity
     * 
     * @param createdBy the creator's username to set
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    /**
     * Gets the username of the user who last updated the entity
     * 
     * @return the updater's username
     */
    public String getUpdatedBy() {
        return updatedBy;
    }
    
    /**
     * Sets the username of the user who last updated the entity
     * 
     * @param updatedBy the updater's username to set
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    /**
     * Checks if this entity is new (not yet persisted to database)
     * 
     * @return true if entity is new, false otherwise
     */
    public boolean isNew() {
        return this.id == null;
    }
    
    /**
     * Common toString method for all entities that provides standardized output
     * including essential base fields.
     * 
     * @return string representation of entity
     */
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "{" +
                "id=" + id +
                ", createdDate=" + createdDate +
                ", updatedDate=" + updatedDate +
                ", version=" + version +
                "}";
    }
    
    /**
     * Common hashCode implementation based on entity ID.
     * 
     * @return hash code for the entity
     */
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
    
    /**
     * Common equals implementation based on entity ID and class type.
     * 
     * @param obj object to compare with
     * @return true if objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        BaseEntity other = (BaseEntity) obj;
        return id != null && id.equals(other.getId());
    }
}