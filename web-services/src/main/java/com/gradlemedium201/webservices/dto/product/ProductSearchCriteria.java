package com.gradlemedium201.webservices.dto.product;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Data Transfer Object for product search parameters including filters and sorting options.
 * Used for filtering and pagination in product search API.
 */
public class ProductSearchCriteria {
    
    // Search fields
    private String keyword;        // Search keyword for product name or description
    private String category;       // Product category filter
    private BigDecimal minPrice;   // Minimum price filter
    private BigDecimal maxPrice;   // Maximum price filter
    
    // Sorting fields
    private String sortBy;         // Field to sort by (price, name, rating)
    private String sortDirection;  // Sort direction (ASC, DESC)
    
    // Pagination fields
    private int page;              // Page number for pagination
    private int size;              // Page size for pagination
    
    /**
     * Default constructor with default pagination values.
     */
    public ProductSearchCriteria() {
        // Default pagination values
        this.page = 0;
        this.size = 10;
        this.sortDirection = "ASC";
        this.sortBy = "name";
    }
    
    /**
     * Check if keyword search is specified.
     * 
     * @return true if keyword is not null and not empty
     */
    public boolean hasKeyword() {
        return keyword != null && !keyword.trim().isEmpty();
    }
    
    /**
     * Check if price range filter is specified.
     * 
     * @return true if either minPrice or maxPrice is not null
     */
    public boolean hasPriceRange() {
        return minPrice != null || maxPrice != null;
    }
    
    /**
     * Get search keyword.
     * 
     * @return the search keyword
     */
    public String getKeyword() {
        return keyword;
    }
    
    /**
     * Set search keyword.
     * 
     * @param keyword the search keyword to set
     */
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
    
    /**
     * Get product category filter.
     * 
     * @return the category
     */
    public String getCategory() {
        return category;
    }
    
    /**
     * Set product category filter.
     * 
     * @param category the category to set
     */
    public void setCategory(String category) {
        this.category = category;
    }
    
    /**
     * Get minimum price filter.
     * 
     * @return the minimum price
     */
    public BigDecimal getMinPrice() {
        return minPrice;
    }
    
    /**
     * Set minimum price filter.
     * 
     * @param minPrice the minimum price to set
     */
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }
    
    /**
     * Get maximum price filter.
     * 
     * @return the maximum price
     */
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }
    
    /**
     * Set maximum price filter.
     * 
     * @param maxPrice the maximum price to set
     */
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }
    
    /**
     * Get field to sort by.
     * 
     * @return the sort field
     */
    public String getSortBy() {
        return sortBy;
    }
    
    /**
     * Set field to sort by.
     * 
     * @param sortBy the sort field to set
     */
    public void setSortBy(String sortBy) {
        // TODO: Validate that sortBy is one of the allowed values (price, name, rating)
        this.sortBy = sortBy;
    }
    
    /**
     * Get sort direction.
     * 
     * @return the sort direction
     */
    public String getSortDirection() {
        return sortDirection;
    }
    
    /**
     * Set sort direction.
     * 
     * @param sortDirection the sort direction to set
     */
    public void setSortDirection(String sortDirection) {
        // FIXME: Enforce that sortDirection is either "ASC" or "DESC"
        this.sortDirection = sortDirection;
    }
    
    /**
     * Get page number for pagination.
     * 
     * @return the page number
     */
    public int getPage() {
        return page;
    }
    
    /**
     * Set page number for pagination.
     * 
     * @param page the page number to set
     */
    public void setPage(int page) {
        if (page < 0) {
            // Handle invalid page number
            // TODO: Consider throwing IllegalArgumentException for negative page numbers
            this.page = 0;
        } else {
            this.page = page;
        }
    }
    
    /**
     * Get page size for pagination.
     * 
     * @return the page size
     */
    public int getSize() {
        return size;
    }
    
    /**
     * Set page size for pagination.
     * 
     * @param size the page size to set
     */
    public void setSize(int size) {
        if (size <= 0) {
            // Handle invalid size
            // TODO: Consider throwing IllegalArgumentException for invalid size
            this.size = 10; // Default size
        } else if (size > 100) {
            // Limit maximum page size to prevent performance issues
            this.size = 100;
        } else {
            this.size = size;
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductSearchCriteria that = (ProductSearchCriteria) o;
        return page == that.page && 
               size == that.size && 
               Objects.equals(keyword, that.keyword) && 
               Objects.equals(category, that.category) && 
               Objects.equals(minPrice, that.minPrice) && 
               Objects.equals(maxPrice, that.maxPrice) && 
               Objects.equals(sortBy, that.sortBy) && 
               Objects.equals(sortDirection, that.sortDirection);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(keyword, category, minPrice, maxPrice, sortBy, sortDirection, page, size);
    }
    
    @Override
    public String toString() {
        return "ProductSearchCriteria{" +
                "keyword='" + keyword + '\'' +
                ", category='" + category + '\'' +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", sortBy='" + sortBy + '\'' +
                ", sortDirection='" + sortDirection + '\'' +
                ", page=" + page +
                ", size=" + size +
                '}';
    }
}