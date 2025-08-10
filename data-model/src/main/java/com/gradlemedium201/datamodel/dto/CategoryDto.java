package com.gradlemedium201.datamodel.dto;

import java.io.Serializable;

/**
 * Data transfer object for Category entity with hierarchical structure representation.
 * This DTO is used for transferring category data across application layers
 * without exposing the persistence layer implementation details.
 */
public class CategoryDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String description;
    private Long parentCategoryId;
    private boolean active;
    private Integer sortOrder;

    /**
     * Default no-args constructor
     */
    public CategoryDto() {
        // Default constructor required for serialization
    }

    /**
     * Constructor with essential fields
     * 
     * @param id the category identifier
     * @param name the category name
     */
    public CategoryDto(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Full constructor with all fields
     * 
     * @param id the category identifier
     * @param name the category name
     * @param description the category description
     * @param parentCategoryId the parent category identifier
     * @param active whether the category is active
     * @param sortOrder the display order
     */
    public CategoryDto(Long id, String name, String description, Long parentCategoryId, boolean active, Integer sortOrder) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.parentCategoryId = parentCategoryId;
        this.active = active;
        this.sortOrder = sortOrder;
    }

    /**
     * Gets category ID
     * 
     * @return the category identifier
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets category ID
     * 
     * @param id the category identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets category name
     * 
     * @return the category name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets category name
     * 
     * @param name the category name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets category description
     * 
     * @return the category description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets category description
     * 
     * @param description the category description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets parent category identifier
     * 
     * @return the parent category identifier, or null if this is a root category
     */
    public Long getParentCategoryId() {
        return parentCategoryId;
    }

    /**
     * Sets parent category identifier
     * 
     * @param parentCategoryId the parent category identifier to set
     */
    public void setParentCategoryId(Long parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }

    /**
     * Checks if category is active
     * 
     * @return true if the category is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets category active status
     * 
     * @param active whether the category is active
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Gets category display order
     * 
     * @return the display order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * Sets category display order
     * 
     * @param sortOrder the display order to set
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * Determines if this is a root category (has no parent)
     * 
     * @return true if this is a root category, false otherwise
     */
    public boolean isRootCategory() {
        return parentCategoryId == null;
    }

    /**
     * Custom toString implementation that provides a string representation of this DTO
     * 
     * @return string representation of this category DTO
     */
    @Override
    public String toString() {
        return "CategoryDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + (description != null ? (description.length() > 20 ? description.substring(0, 20) + "..." : description) : null) + '\'' +
                ", parentCategoryId=" + parentCategoryId +
                ", active=" + active +
                ", sortOrder=" + sortOrder +
                '}';
    }

    /**
     * Custom equals implementation based on the category ID and name
     * 
     * @param o object to compare with
     * @return true if objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CategoryDto that = (CategoryDto) o;

        // If IDs are available, compare them
        if (id != null && that.id != null) {
            return id.equals(that.id);
        }
        
        // For non-persisted DTOs, compare by name
        return name != null && name.equals(that.name);
    }

    /**
     * Custom hashCode implementation based on the category ID and name
     * 
     * @return hash code for this category DTO
     */
    @Override
    public int hashCode() {
        // Use ID if available, otherwise use name
        return id != null ? id.hashCode() : (name != null ? name.hashCode() : 0);
    }

    /**
     * Builder class for fluent CategoryDto creation
     */
    public static class Builder {
        private Long id;
        private String name;
        private String description;
        private Long parentCategoryId;
        private boolean active = true; // Default value
        private Integer sortOrder;

        public Builder() {
            // Default constructor
        }

        public Builder withId(Long id) {
            this.id = id;
            return this;
        }

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withDescription(String description) {
            this.description = description;
            return this;
        }

        public Builder withParentCategoryId(Long parentCategoryId) {
            this.parentCategoryId = parentCategoryId;
            return this;
        }

        public Builder withActive(boolean active) {
            this.active = active;
            return this;
        }

        public Builder withSortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
            return this;
        }

        public CategoryDto build() {
            // TODO: Add validation for required fields before building
            return new CategoryDto(id, name, description, parentCategoryId, active, sortOrder);
        }
    }
}