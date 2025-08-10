package com.gradlemedium201.datamodel.specification;

import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.Customer;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Criteria API specification builder for dynamic Order entity queries.
 * This class provides methods to create specifications for filtering orders based on
 * various criteria like customer, status, date range, total amount range, etc.
 */
public class OrderSpecification {

    /**
     * Creates specification for filtering orders by customer ID.
     *
     * @param customerId the ID of the customer
     * @return Specification to filter orders by customer
     */
    public static Specification<Order> hasCustomer(Long customerId) {
        return (root, query, criteriaBuilder) -> {
            if (customerId == null) {
                return criteriaBuilder.conjunction();
            }
            
            Join<Order, Customer> customerJoin = root.join("customer");
            return criteriaBuilder.equal(customerJoin.get("id"), customerId);
        };
    }

    /**
     * Creates specification for filtering orders by status.
     *
     * @param status the order status to filter by
     * @return Specification to filter orders by status
     */
    public static Specification<Order> hasStatus(String status) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(status)) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.equal(
                criteriaBuilder.upper(root.get("status")), 
                status.toUpperCase()
            );
        };
    }

    /**
     * Creates specification for filtering orders by date range.
     *
     * @param startDate the start date of the range (inclusive)
     * @param endDate the end date of the range (inclusive)
     * @return Specification to filter orders by date range
     */
    public static Specification<Order> hasOrderDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (startDate != null) {
                predicates.add(
                    criteriaBuilder.greaterThanOrEqualTo(root.get("orderDate"), startDate)
                );
            }
            
            if (endDate != null) {
                predicates.add(
                    criteriaBuilder.lessThanOrEqualTo(root.get("orderDate"), endDate)
                );
            }
            
            if (predicates.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Creates specification for filtering orders by total amount range.
     *
     * @param minAmount the minimum total amount (inclusive)
     * @param maxAmount the maximum total amount (inclusive)
     * @return Specification to filter orders by total amount range
     */
    public static Specification<Order> hasTotalAmountRange(BigDecimal minAmount, BigDecimal maxAmount) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (minAmount != null) {
                predicates.add(
                    criteriaBuilder.greaterThanOrEqualTo(root.get("totalAmount"), minAmount)
                );
            }
            
            if (maxAmount != null) {
                predicates.add(
                    criteriaBuilder.lessThanOrEqualTo(root.get("totalAmount"), maxAmount)
                );
            }
            
            if (predicates.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Creates specification for filtering orders by order number.
     * Supports partial matching using LIKE operation.
     *
     * @param orderNumber the order number to search for (can be partial)
     * @return Specification to filter orders by order number
     */
    public static Specification<Order> hasOrderNumber(String orderNumber) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(orderNumber)) {
                return criteriaBuilder.conjunction();
            }
            
            // Using LIKE for partial matches with wildcards
            String pattern = "%" + orderNumber.toLowerCase() + "%";
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("orderNumber")),
                pattern
            );
        };
    }
    
    /**
     * Combines multiple specifications with AND operator.
     * This utility method allows chaining multiple specifications together.
     *
     * @param specs array of specifications to combine
     * @return combined specification
     */
    @SafeVarargs
    public static Specification<Order> and(Specification<Order>... specs) {
        Specification<Order> result = Specification.where(null);
        
        for (Specification<Order> spec : specs) {
            if (spec != null) {
                result = result.and(spec);
            }
        }
        
        return result;
    }
    
    /**
     * Combines multiple specifications with OR operator.
     * This utility method allows combining multiple specifications with OR logic.
     *
     * @param specs array of specifications to combine
     * @return combined specification
     */
    @SafeVarargs
    public static Specification<Order> or(Specification<Order>... specs) {
        Specification<Order> result = Specification.where(null);
        
        for (Specification<Order> spec : specs) {
            if (spec != null) {
                result = result.or(spec);
            }
        }
        
        return result;
    }
    
    /**
     * Creates a negated specification.
     * Useful for creating "not equals" or "not in" conditions.
     *
     * @param spec the specification to negate
     * @return negated specification
     */
    public static Specification<Order> not(Specification<Order> spec) {
        return Specification.not(spec);
    }

    // Private constructor to prevent instantiation
    private OrderSpecification() {
        // This is a utility class with static methods only
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}