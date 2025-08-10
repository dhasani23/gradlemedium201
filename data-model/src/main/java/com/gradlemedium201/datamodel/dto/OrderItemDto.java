package com.gradlemedium201.datamodel.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Data Transfer Object for OrderItem entity.
 */
public class OrderItemDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private ProductDto productDto;
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    public ProductDto getProductDto() {
        return productDto;
    }
    
    public void setProductDto(ProductDto productDto) {
        this.productDto = productDto;
    }
}