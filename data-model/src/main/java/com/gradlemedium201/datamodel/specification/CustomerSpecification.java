package com.gradlemedium201.datamodel.specification;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import com.gradlemedium201.datamodel.entity.Customer;

/**
 * JPA Criteria API specification builder for dynamic Customer entity queries and filtering.
 * This class provides methods for creating specifications that can be used for filtering
 * Customer entities based on different criteria.
 * 
 * Each method returns a Specification that can be composed with others using and/or/not operations.
 */
public class CustomerSpecification {
    
    private CustomerSpecification() {
        // Private constructor to prevent instantiation
        // This class should be used with static methods only
    }
    
    /**
     * Creates a specification for filtering customers by first name.
     * Uses case-insensitive 'like' comparison with wildcard matching.
     * 
     * @param firstName the first name to filter by (can be partial)
     * @return a specification for first name filtering, or null if input is empty
     */
    public static Specification<Customer> hasFirstName(String firstName) {
        return (Root<Customer> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (firstName == null || !StringUtils.hasText(firstName)) {
                return null;
            }
            
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("firstName")),
                "%" + firstName.toLowerCase() + "%"
            );
        };
    }
    
    /**
     * Creates a specification for filtering customers by last name.
     * Uses case-insensitive 'like' comparison with wildcard matching.
     * 
     * @param lastName the last name to filter by (can be partial)
     * @return a specification for last name filtering, or null if input is empty
     */
    public static Specification<Customer> hasLastName(String lastName) {
        return (Root<Customer> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (lastName == null || !StringUtils.hasText(lastName)) {
                return null;
            }
            
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("lastName")),
                "%" + lastName.toLowerCase() + "%"
            );
        };
    }
    
    /**
     * Creates a specification for filtering customers by email address.
     * Uses case-insensitive 'like' comparison with wildcard matching.
     * 
     * @param email the email to filter by (can be partial)
     * @return a specification for email filtering, or null if input is empty
     */
    public static Specification<Customer> hasEmail(String email) {
        return (Root<Customer> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (email == null || !StringUtils.hasText(email)) {
                return null;
            }
            
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("email")),
                "%" + email.toLowerCase() + "%"
            );
        };
    }
    
    /**
     * Creates a specification for filtering customers by active status.
     * Exact boolean matching is used.
     * 
     * @param active the active status to filter by
     * @return a specification for active status filtering
     */
    public static Specification<Customer> isActive(boolean active) {
        return (Root<Customer> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            return criteriaBuilder.equal(root.get("active"), active);
        };
    }
    
    /**
     * Creates a specification for filtering customers by city.
     * Uses case-insensitive 'like' comparison with wildcard matching.
     * 
     * @param city the city to filter by (can be partial)
     * @return a specification for city filtering, or null if input is empty
     */
    public static Specification<Customer> hasCity(String city) {
        return (Root<Customer> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (city == null || !StringUtils.hasText(city)) {
                return null;
            }
            
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("city")),
                "%" + city.toLowerCase() + "%"
            );
        };
    }
    
    /**
     * Helper method to create a combined specification with multiple filters.
     * 
     * Example usage:
     * <pre>
     * Specification<Customer> spec = CustomerSpecification.where(
     *     CustomerSpecification.hasFirstName("John"),
     *     CustomerSpecification.isActive(true)
     * );
     * List<Customer> customers = customerRepository.findAll(spec);
     * </pre>
     * 
     * @param specifications the specifications to combine with AND operator
     * @return a combined specification
     */
    @SafeVarargs
    public static Specification<Customer> where(Specification<Customer>... specifications) {
        if (specifications == null || specifications.length == 0) {
            return null;
        }
        
        Specification<Customer> result = specifications[0];
        
        for (int i = 1; i < specifications.length; i++) {
            if (specifications[i] != null) {
                result = result != null ? Specification.where(result).and(specifications[i]) : specifications[i];
            }
        }
        
        return result;
    }
    
    // TODO: Add more specialized filter methods for advanced search scenarios
    
    // FIXME: Consider adding performance optimization for complex queries
}