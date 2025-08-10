package com.gradlemedium201.datamodel.specification;

import com.gradlemedium201.datamodel.entity.Product;
import com.gradlemedium201.datamodel.entity.Category;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import java.math.BigDecimal;

/**
 * JPA Criteria API specification builder for dynamic Product entity queries with complex filtering.
 * This class provides static methods to create specifications for filtering products based on
 * different criteria such as name, category, price range, featured status, and active status.
 *
 * These specifications can be combined using and() and or() methods to create complex queries.
 */
public class ProductSpecification {

    /**
     * Creates a specification for filtering products by name.
     * The search is case-insensitive and matches products where the name contains the given string.
     *
     * @param name the product name to search for
     * @return a specification that filters products by name
     */
    public static Specification<Product> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || !StringUtils.hasText(name)) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")),
                    "%" + name.toLowerCase() + "%"
            );
        };
    }

    /**
     * Creates a specification for filtering products by category ID.
     * Matches products that belong to the specified category.
     *
     * @param categoryId the ID of the category to filter by
     * @return a specification that filters products by category
     */
    public static Specification<Product> hasCategory(Long categoryId) {
        return (root, query, criteriaBuilder) -> {
            if (categoryId == null) {
                return criteriaBuilder.conjunction();
            }
            
            // Join with Category entity
            Join<Product, Category> categoryJoin = root.join("category");
            return criteriaBuilder.equal(categoryJoin.get("id"), categoryId);
        };
    }

    /**
     * Creates a specification for filtering products by price range.
     * Matches products with price between minPrice and maxPrice (inclusive).
     * If minPrice is null, only the upper bound is applied.
     * If maxPrice is null, only the lower bound is applied.
     * If both are null, no filtering is applied.
     *
     * @param minPrice the minimum price (inclusive), can be null
     * @param maxPrice the maximum price (inclusive), can be null
     * @return a specification that filters products by price range
     */
    public static Specification<Product> hasPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return (root, query, criteriaBuilder) -> {
            // If both prices are null, return a predicate that is always true
            if (minPrice == null && maxPrice == null) {
                return criteriaBuilder.conjunction();
            }
            
            Predicate predicate = criteriaBuilder.conjunction();
            
            // Apply minimum price filter if provided
            if (minPrice != null) {
                predicate = criteriaBuilder.and(
                        predicate, 
                        criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice)
                );
            }
            
            // Apply maximum price filter if provided
            if (maxPrice != null) {
                predicate = criteriaBuilder.and(
                        predicate, 
                        criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice)
                );
            }
            
            return predicate;
        };
    }

    /**
     * Creates a specification for filtering products by featured status.
     * Matches products that are featured or not featured based on the parameter.
     *
     * @param featured true to get featured products, false to get non-featured products
     * @return a specification that filters products by featured status
     */
    public static Specification<Product> isFeatured(boolean featured) {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("featured"), featured);
    }

    /**
     * Creates a specification for filtering products by active status.
     * Matches products that are active or inactive based on the parameter.
     *
     * @param active true to get active products, false to get inactive products
     * @return a specification that filters products by active status
     */
    public static Specification<Product> isActive(boolean active) {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("active"), active);
    }

    /**
     * Utility method to combine multiple specifications with AND operator.
     * This can be used to create complex queries with multiple filters.
     *
     * Example:
     * <pre>
     * Specification<Product> spec = combineSpecifications(
     *     hasName("phone"),
     *     hasPriceRange(new BigDecimal("100"), new BigDecimal("500")),
     *     isActive(true)
     * );
     * </pre>
     *
     * @param specifications the specifications to combine
     * @return a combined specification
     */
    @SafeVarargs
    public static Specification<Product> combineSpecifications(Specification<Product>... specifications) {
        if (specifications == null || specifications.length == 0) {
            return null;
        }
        
        Specification<Product> result = specifications[0];
        for (int i = 1; i < specifications.length; i++) {
            result = result.and(specifications[i]);
        }
        
        return result;
    }

    // Private constructor to prevent instantiation
    private ProductSpecification() {
        // This constructor is intentionally empty. Nothing special is needed here.
    }
}