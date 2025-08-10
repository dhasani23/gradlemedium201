package com.gradlemedium201.commonutils.dto;

/**
 * Pagination information object containing page number, size, total elements, and sorting details.
 * This class is used for handling pagination across the application.
 */
public class PaginationDTO extends BaseDTO {

    // Current page number (zero-based)
    private int pageNumber;
    
    // Number of elements per page
    private int pageSize;
    
    // Total number of elements
    private long totalElements;
    
    // Total number of pages
    private int totalPages;
    
    // Field to sort by
    private String sortBy;
    
    // Sort direction (ASC/DESC)
    private String sortDirection;
    
    // Whether there is a next page
    private boolean hasNext;
    
    // Whether there is a previous page
    private boolean hasPrevious;

    /**
     * Default constructor
     */
    public PaginationDTO() {
        this.pageNumber = 0;
        this.pageSize = 10; // Default page size
        this.sortDirection = "ASC"; // Default sort direction
    }

    /**
     * Constructor with page number and size
     * 
     * @param pageNumber Current page number (zero-based)
     * @param pageSize   Number of elements per page
     */
    public PaginationDTO(int pageNumber, int pageSize) {
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.sortDirection = "ASC"; // Default sort direction
    }

    /**
     * Constructor with pagination details
     * 
     * @param pageNumber     Current page number (zero-based)
     * @param pageSize       Number of elements per page
     * @param totalElements  Total number of elements
     */
    public PaginationDTO(int pageNumber, int pageSize, long totalElements) {
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.totalElements = totalElements;
        this.sortDirection = "ASC"; // Default sort direction
        
        calculateTotalPages();
        updateNavigationFlags();
    }

    /**
     * Calculate total pages based on total elements and page size
     */
    public void calculateTotalPages() {
        if (pageSize > 0) {
            this.totalPages = (int) Math.ceil((double) totalElements / (double) pageSize);
        } else {
            // FIXME: Handle case when page size is 0 or negative
            this.totalPages = 0;
        }
    }

    /**
     * Update hasNext and hasPrevious flags based on current page number and total pages
     */
    public void updateNavigationFlags() {
        this.hasNext = (pageNumber < totalPages - 1) && (totalPages > 0);
        this.hasPrevious = (pageNumber > 0);
    }

    /**
     * Get the current page number
     * 
     * @return Current page number (zero-based)
     */
    public int getPageNumber() {
        return pageNumber;
    }

    /**
     * Set the current page number
     * 
     * @param pageNumber Current page number (zero-based)
     */
    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
        // Update navigation flags whenever page number changes
        updateNavigationFlags();
    }

    /**
     * Get the page size
     * 
     * @return Number of elements per page
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * Set the page size
     * 
     * @param pageSize Number of elements per page
     */
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
        // Recalculate total pages whenever page size changes
        calculateTotalPages();
        updateNavigationFlags();
    }

    /**
     * Get the total number of elements
     * 
     * @return Total number of elements
     */
    public long getTotalElements() {
        return totalElements;
    }

    /**
     * Set the total number of elements
     * 
     * @param totalElements Total number of elements
     */
    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
        // Recalculate total pages whenever total elements changes
        calculateTotalPages();
        updateNavigationFlags();
    }

    /**
     * Get the total number of pages
     * 
     * @return Total number of pages
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * Set the total number of pages
     * 
     * @param totalPages Total number of pages
     */
    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    /**
     * Get the sort field
     * 
     * @return Field to sort by
     */
    public String getSortBy() {
        return sortBy;
    }

    /**
     * Set the sort field
     * 
     * @param sortBy Field to sort by
     */
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    /**
     * Get the sort direction
     * 
     * @return Sort direction (ASC/DESC)
     */
    public String getSortDirection() {
        return sortDirection;
    }

    /**
     * Set the sort direction
     * 
     * @param sortDirection Sort direction (ASC/DESC)
     */
    public void setSortDirection(String sortDirection) {
        // TODO: Validate that sortDirection is either "ASC" or "DESC"
        this.sortDirection = sortDirection;
    }

    /**
     * Check if there is a next page
     * 
     * @return true if there is a next page, false otherwise
     */
    public boolean isHasNext() {
        return hasNext;
    }

    /**
     * Set the hasNext flag
     * 
     * @param hasNext Whether there is a next page
     */
    public void setHasNext(boolean hasNext) {
        this.hasNext = hasNext;
    }

    /**
     * Check if there is a previous page
     * 
     * @return true if there is a previous page, false otherwise
     */
    public boolean isHasPrevious() {
        return hasPrevious;
    }

    /**
     * Set the hasPrevious flag
     * 
     * @param hasPrevious Whether there is a previous page
     */
    public void setHasPrevious(boolean hasPrevious) {
        this.hasPrevious = hasPrevious;
    }

    @Override
    public String toString() {
        return "PaginationDTO{" +
                "pageNumber=" + pageNumber +
                ", pageSize=" + pageSize +
                ", totalElements=" + totalElements +
                ", totalPages=" + totalPages +
                ", sortBy='" + sortBy + '\'' +
                ", sortDirection='" + sortDirection + '\'' +
                ", hasNext=" + hasNext +
                ", hasPrevious=" + hasPrevious +
                '}';
    }
}