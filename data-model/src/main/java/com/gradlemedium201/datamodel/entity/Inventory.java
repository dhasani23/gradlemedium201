package com.gradlemedium201.datamodel.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * JPA entity representing product inventory levels with stock tracking and availability.
 * This class tracks inventory levels for products including quantities on hand,
 * reserved quantities for pending orders, and reorder thresholds.
 */
@Entity
@Table(name = "inventory")
public class Inventory extends BaseEntity {

    @NotNull(message = "Product is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotNull(message = "Quantity on hand is required")
    @Min(value = 0, message = "Quantity on hand must be non-negative")
    @Column(name = "quantity_on_hand", nullable = false)
    private Integer quantityOnHand;

    @NotNull(message = "Reserved quantity is required")
    @Min(value = 0, message = "Reserved quantity must be non-negative")
    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    @NotNull(message = "Reorder level is required")
    @Min(value = 0, message = "Reorder level must be non-negative")
    @Column(name = "reorder_level", nullable = false)
    private Integer reorderLevel;

    @Column(name = "max_quantity")
    private Integer maxQuantity;

    @Column(name = "last_restock_date")
    private LocalDateTime lastRestockDate;

    /**
     * Default constructor
     */
    public Inventory() {
        // Default values for new inventory records
        this.quantityOnHand = 0;
        this.reservedQuantity = 0;
        this.reorderLevel = 5;
    }

    /**
     * Constructor with product
     * 
     * @param product the product for which inventory is tracked
     */
    public Inventory(Product product) {
        this();
        this.product = product;
    }

    /**
     * Calculates the available quantity which is the quantity on hand minus
     * quantity reserved for pending orders.
     * 
     * @return the available quantity that can be ordered
     */
    @Transient
    public Integer getAvailableQuantity() {
        if (quantityOnHand == null || reservedQuantity == null) {
            return 0;
        }
        return Math.max(0, quantityOnHand - reservedQuantity);
    }

    /**
     * Attempts to reserve a specified quantity of this product for an order.
     * Reservation will only succeed if there is sufficient available inventory.
     * 
     * @param quantity the quantity to reserve
     * @return true if reservation was successful, false if insufficient stock
     */
    public boolean reserveQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reserve must be positive");
        }

        // Check if we have enough available quantity
        if (getAvailableQuantity() >= quantity) {
            this.reservedQuantity += quantity;
            return true;
        }
        
        // Not enough available quantity
        return false;
    }

    /**
     * Releases previously reserved quantity, making it available again.
     * This might be called when an order is canceled or if reserved items
     * are returned to inventory.
     * 
     * @param quantity the quantity to release from reservation
     */
    public void releaseReservedQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity to release must be positive");
        }

        // Don't allow releasing more than what's reserved
        this.reservedQuantity = Math.max(0, this.reservedQuantity - quantity);
    }

    /**
     * Checks if the inventory needs to be reordered based on available quantity
     * and configured reorder level.
     * 
     * @return true if reorder is needed, false otherwise
     */
    public boolean isReorderNeeded() {
        return getAvailableQuantity() <= reorderLevel;
    }

    /**
     * Gets the product for which this inventory record exists.
     * 
     * @return the associated product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Sets the product for which inventory is tracked.
     * 
     * @param product the product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Gets the current quantity in stock.
     * 
     * @return the quantity on hand
     */
    public Integer getQuantityOnHand() {
        return quantityOnHand;
    }

    /**
     * Sets the current quantity in stock.
     * 
     * @param quantityOnHand the quantity on hand to set
     */
    public void setQuantityOnHand(Integer quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    /**
     * Gets the quantity reserved for pending orders.
     * 
     * @return the reserved quantity
     */
    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    /**
     * Sets the quantity reserved for pending orders.
     * 
     * @param reservedQuantity the reserved quantity to set
     */
    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    /**
     * Gets the minimum quantity before reordering is needed.
     * 
     * @return the reorder level
     */
    public Integer getReorderLevel() {
        return reorderLevel;
    }

    /**
     * Sets the minimum quantity before reordering is needed.
     * 
     * @param reorderLevel the reorder level to set
     */
    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    /**
     * Gets the maximum inventory level.
     * 
     * @return the maximum quantity
     */
    public Integer getMaxQuantity() {
        return maxQuantity;
    }

    /**
     * Sets the maximum inventory level.
     * 
     * @param maxQuantity the maximum quantity to set
     */
    public void setMaxQuantity(Integer maxQuantity) {
        this.maxQuantity = maxQuantity;
    }

    /**
     * Gets the date of the last restock.
     * 
     * @return the last restock date
     */
    public LocalDateTime getLastRestockDate() {
        return lastRestockDate;
    }

    /**
     * Sets the date of the last restock.
     * 
     * @param lastRestockDate the last restock date to set
     */
    public void setLastRestockDate(LocalDateTime lastRestockDate) {
        this.lastRestockDate = lastRestockDate;
    }

    /**
     * Updates inventory after receiving new stock.
     * 
     * @param receivedQuantity the quantity received
     */
    public void receiveStock(Integer receivedQuantity) {
        if (receivedQuantity == null || receivedQuantity <= 0) {
            throw new IllegalArgumentException("Received quantity must be positive");
        }
        
        this.quantityOnHand += receivedQuantity;
        this.lastRestockDate = LocalDateTime.now();
        
        // FIXME: Add notification mechanism when max quantity is exceeded
        if (maxQuantity != null && quantityOnHand > maxQuantity) {
            // Log warning about exceeding max quantity
        }
    }
    
    /**
     * Reduces inventory after items are sold or removed.
     * 
     * @param quantity the quantity to reduce
     * @return true if reduction was successful, false if insufficient stock
     */
    /**
     * Alias for getQuantityOnHand() to maintain backward compatibility
     * 
     * @return the available quantity
     */
    @Transient
    public Integer getQuantityAvailable() {
        return getQuantityOnHand();
    }
    
    /**
     * Alias for setQuantityOnHand() to maintain backward compatibility
     * 
     * @param quantity the quantity to set
     */
    public void setQuantityAvailable(Integer quantity) {
        setQuantityOnHand(quantity);
    }
    
    /**
     * Alias for getReservedQuantity() to maintain backward compatibility
     * 
     * @return the reserved quantity
     */
    @Transient
    public Integer getQuantityReserved() {
        return getReservedQuantity();
    }
    
    /**
     * Alias for setReservedQuantity() to maintain backward compatibility
     * 
     * @param quantity the quantity to set
     */
    public void setQuantityReserved(Integer quantity) {
        setReservedQuantity(quantity);
    }
    public boolean reduceStock(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reduce must be positive");
        }
        
        if (quantityOnHand >= quantity) {
            quantityOnHand -= quantity;
            
            // TODO: Implement automatic reordering when below reorder level
            
            return true;
        }
        
        return false;
    }

    @Override
    public String toString() {
        return "Inventory [product=" + (product != null ? product.getName() : "null") + 
               ", quantityOnHand=" + quantityOnHand + 
               ", reservedQuantity=" + reservedQuantity + 
               ", available=" + getAvailableQuantity() + 
               ", reorderLevel=" + reorderLevel + "]";
    }
}