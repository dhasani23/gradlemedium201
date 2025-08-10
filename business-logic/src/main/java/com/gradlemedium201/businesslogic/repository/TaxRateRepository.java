package com.gradlemedium201.businesslogic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gradlemedium201.datamodel.entity.TaxRate;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Repository interface for tax rate data access operations
 */
@Repository
public interface TaxRateRepository extends JpaRepository<TaxRate, Long> {
    
    /**
     * Find tax rate by state code
     * 
     * @param stateCode the state code
     * @return optional tax rate
     */
    Optional<TaxRate> findByStateCode(String stateCode);
    
    /**
     * Find tax rate by state code and product category
     * 
     * @param stateCode the state code
     * @param productCategory the product category
     * @return optional tax rate
     */
    @Query("SELECT t FROM TaxRate t WHERE t.stateCode = :stateCode AND t.productCategory = :productCategory")
    Optional<TaxRate> findByStateCodeAndProductCategory(
        @Param("stateCode") String stateCode, 
        @Param("productCategory") String productCategory
    );
    
    /**
     * Find local tax rate by zip code
     * 
     * @param zipCode the zip code
     * @return optional tax rate value
     */
    @Query("SELECT t.localRate FROM TaxRate t WHERE t.zipCode = :zipCode")
    Optional<BigDecimal> findLocalRateByZipCode(@Param("zipCode") String zipCode);
}