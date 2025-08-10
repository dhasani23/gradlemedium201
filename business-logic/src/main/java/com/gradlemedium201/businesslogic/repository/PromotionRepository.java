package com.gradlemedium201.businesslogic.repository;

import com.gradlemedium201.datamodel.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for promotion data access operations with active promotion queries.
 * Handles data operations for promotional campaigns, discounts, and special offers.
 */
@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    /**
     * Find promotion by its unique promotion code.
     * 
     * @param promotionCode The unique code identifying the promotion
     * @return The promotion with the specified code or null if not found
     */
    Promotion findByPromotionCode(String promotionCode);
    
    /**
     * Find all currently active promotions for the given date.
     * Active promotions have startDate <= currentDate and endDate >= currentDate.
     * 
     * @param currentDate The current date to check against promotion validity period
     * @return List of active promotions valid for the specified date
     */
    @Query("SELECT p FROM Promotion p WHERE p.startDate <= :currentDate AND p.endDate >= :currentDate AND p.active = true")
    List<Promotion> findActivePromotions(@Param("currentDate") LocalDate currentDate);
    
    /**
     * Find promotions by product category.
     * Retrieves promotions applicable to a specific product category.
     * 
     * @param category The product category name
     * @return List of promotions applicable to the specified category
     */
    List<Promotion> findByCategory(String category);
    
    /**
     * Find expired promotions that are no longer active.
     * Expired promotions have endDate < currentDate.
     * 
     * @param currentDate The current date to check against promotion end date
     * @return List of promotions that have expired
     */
    @Query("SELECT p FROM Promotion p WHERE p.endDate < :currentDate")
    List<Promotion> findExpiredPromotions(@Param("currentDate") LocalDate currentDate);
    
    // TODO: Add method to find promotions by discount amount range
    
    // FIXME: Optimize query performance for large promotion datasets
}