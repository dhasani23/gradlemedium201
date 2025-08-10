package com.gradlemedium201.datamodel.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Objects;
import java.util.Set;

/**
 * Utility class providing helper methods for building dynamic queries and handling pagination.
 * This class contains methods that assist in constructing database queries with proper formatting
 * and validation, as well as utilities for pagination and sorting.
 */
public class QueryUtils {
    
    /**
     * Default page size for pagination if not specified otherwise.
     */
    public static final int DEFAULT_PAGE_SIZE = 20;
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private QueryUtils() {
        throw new IllegalStateException("Utility class - do not instantiate");
    }
    
    /**
     * Builds a LIKE expression suitable for database queries.
     * The method adds % wildcards to the beginning and end of the provided value
     * to enable partial matching in database queries.
     *
     * @param value The string value to convert to a LIKE expression
     * @return String with wildcards added for LIKE query usage
     * @throws IllegalArgumentException if value is null or empty
     */
    public static String buildLikeExpression(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Search value cannot be null or empty");
        }
        
        // Escape any special characters that might interfere with the LIKE operator
        String escaped = value.replace("%", "\\%").replace("_", "\\_");
        
        // FIXME: Consider adding more escape handling for database-specific characters
        
        return "%" + escaped + "%";
    }
    
    /**
     * Creates a Pageable object for pagination with the specified parameters.
     * If the page number is less than 0, it will default to 0.
     * If the size is less than 1, it will use the DEFAULT_PAGE_SIZE.
     *
     * @param page The page number (zero-based)
     * @param size The page size
     * @param sort The sort specification
     * @return Pageable object for use in repository methods
     */
    public static Pageable createPageRequest(int page, int size, Sort sort) {
        // Validate and adjust page number if needed
        int validPage = Math.max(0, page);
        
        // Validate and adjust page size if needed
        int validSize = size < 1 ? DEFAULT_PAGE_SIZE : size;
        
        // TODO: Add upper limit for page size to prevent performance issues with very large requests
        
        return PageRequest.of(validPage, validSize, sort != null ? sort : Sort.unsorted());
    }
    
    /**
     * Validates if a sort field is allowed based on a set of permitted field names.
     * This prevents sorting by unauthorized or non-existent columns.
     *
     * @param field The field name to validate
     * @param allowedFields Set of permitted field names
     * @return true if the field is allowed, false otherwise
     */
    public static boolean isValidSortField(String field, Set<String> allowedFields) {
        if (field == null || field.trim().isEmpty()) {
            return false;
        }
        
        // Check if the field is in the allowed fields set
        // Note: we trim and convert to lowercase for case-insensitive comparison
        String normalizedField = field.trim().toLowerCase();
        
        for (String allowedField : allowedFields) {
            if (allowedField.toLowerCase().equals(normalizedField)) {
                return true;
            }
        }
        
        return false;
    }
}