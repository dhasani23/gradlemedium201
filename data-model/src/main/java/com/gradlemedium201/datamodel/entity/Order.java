package com.gradlemedium201.datamodel.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order entity for customer orders.
 */
@Entity
@Table(name = "orders") // 'order' is a reserved SQL keyword
public class Order {
    
    @Id
    @GeneratedValue
    private Long id;
    
    private String orderNumber;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal shippingCost;
    private BigDecimal tax;
    private BigDecimal total;
    private String shippingMethod;
    private boolean inventoryAllocated = false;
    private boolean paid = false;
    private LocalDateTime updatedDate;
    
    @ManyToOne
    private Customer customer;
    
    @OneToOne(cascade = CascadeType.ALL)
    private Address shippingAddress;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems = new ArrayList<>();
    
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getOrderNumber() {
        return orderNumber;
    }
    
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public BigDecimal getShippingCost() {
        return shippingCost;
    }
    
    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }
    
    public List<OrderItem> getOrderItems() {
        return orderItems;
    }
    
    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }
    
    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.setOrder(this);
    }
    
    public BigDecimal getTax() {
        return tax;
    }
    
    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }
    
    public BigDecimal getTotal() {
        return total;
    }
    
    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    
    public String getShippingMethod() {
        return shippingMethod;
    }
    
    public void setShippingMethod(String shippingMethod) {
        this.shippingMethod = shippingMethod;
    }
    
    public Address getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(Address shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    public boolean isInventoryAllocated() {
        return inventoryAllocated;
    }
    
    public void setInventoryAllocated(boolean inventoryAllocated) {
        this.inventoryAllocated = inventoryAllocated;
    }
    
    public boolean isPaid() {
        return paid;
    }
    
    public void setPaid(boolean paid) {
        this.paid = paid;
    }
    
    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }
    
    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }
    
    /**
     * Helper method to calculate the total amount of the order
     * based on order items, tax, and shipping cost.
     */
    public void calculateTotalAmount() {
        BigDecimal calculatedTotal = BigDecimal.ZERO;
        
        for (OrderItem item : orderItems) {
            if (item.getTotalPrice() != null) {
                calculatedTotal = calculatedTotal.add(item.getTotalPrice());
            }
        }
        
        if (tax != null) {
            calculatedTotal = calculatedTotal.add(tax);
        }
        
        if (shippingCost != null) {
            calculatedTotal = calculatedTotal.add(shippingCost);
        }
        
        this.total = calculatedTotal;
    }
}