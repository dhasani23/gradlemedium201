package com.gradlemedium201.datamodel.entity;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * JPA entity representing tax rates for different states and product categories
 */
@Entity
@Table(name = "tax_rates")
public class TaxRate extends BaseEntity {

    @Column(name = "state_code", nullable = false, length = 2)
    private String stateCode;
    
    @Column(name = "state_name", length = 50)
    private String stateName;
    
    @Column(name = "zip_code", length = 10)
    private String zipCode;
    
    @Column(name = "product_category", length = 50)
    private String productCategory;
    
    @Column(name = "rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal rate;
    
    @Column(name = "local_rate", precision = 5, scale = 4)
    private BigDecimal localRate;
    
    @Column(name = "active")
    private boolean active = true;

    public String getStateCode() {
        return stateCode;
    }

    public void setStateCode(String stateCode) {
        this.stateCode = stateCode;
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public BigDecimal getLocalRate() {
        return localRate;
    }

    public void setLocalRate(BigDecimal localRate) {
        this.localRate = localRate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}