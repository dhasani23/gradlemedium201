package com.gradlemedium201.businesslogic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/**
 * Repository interface for accessing shipping rate data.
 * Provides methods to retrieve shipping rates based on various parameters such as
 * weight, distance, and zip codes.
 */
@Repository
public interface ShippingRateRepository {

    /**
     * Find base shipping rate based on weight and distance.
     *
     * @param weight Weight of the package in kilograms
     * @param distance Distance for shipping in kilometers
     * @return Base shipping rate
     */
    BigDecimal findRateByWeightAndDistance(double weight, double distance);
    
    /**
     * Find shipping rate multiplier based on shipping zones determined by zip codes.
     *
     * @param originZip Origin zip code
     * @param destinationZip Destination zip code
     * @return Shipping rate multiplier for the given zone
     */
    BigDecimal findRateByZipCodes(String originZip, String destinationZip);
    
    /**
     * Find free shipping threshold amount for the given customer tier.
     *
     * @param customerTier Customer tier level (e.g. STANDARD, PREMIUM, VIP)
     * @return Minimum order amount required for free shipping
     */
    BigDecimal findFreeShippingThreshold(String customerTier);
    
    /**
     * Find express shipping surcharge based on the base shipping cost.
     *
     * @param baseShippingCost Base cost of shipping
     * @return Additional surcharge for express shipping
     */
    BigDecimal findExpressShippingSurcharge(BigDecimal baseShippingCost);
}