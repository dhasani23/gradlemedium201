package com.gradlemedium201.businesslogic.service;

import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.businesslogic.repository.OrderRepository;
import com.gradlemedium201.businesslogic.workflow.OrderWorkflow;
import com.gradlemedium201.businesslogic.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * Service class for order processing including order creation, status updates, 
 * order fulfillment, and order history management.
 */
@Service
public class OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    private final OrderRepository orderRepository;
    private final OrderWorkflow orderWorkflow;
    private final InventoryService inventoryService;
    
    /**
     * Order status enumeration representing the various states an order can be in
     * throughout its lifecycle.
     */
    public enum OrderStatus {
        CREATED,
        PENDING_PAYMENT,
        PAYMENT_RECEIVED,
        PROCESSING,
        SHIPPED,
        DELIVERED,
        CANCELLED,
        REFUNDED,
        ON_HOLD
    }
    
    @Autowired
    public OrderService(OrderRepository orderRepository, 
                       OrderWorkflow orderWorkflow,
                       InventoryService inventoryService) {
        this.orderRepository = orderRepository;
        this.orderWorkflow = orderWorkflow;
        this.inventoryService = inventoryService;
    }
    
    /**
     * Create a new order with workflow processing.
     * 
     * @param orderData The order data to create
     * @return The created order
     */
    @Transactional
    public Order createOrder(Order orderData) {
        logger.info("Creating new order for customer: {}", orderData.getCustomer().getId());
        
        // Validate order data and check inventory availability
        if (!validateOrder(orderData)) {
            logger.error("Order validation failed for customer: {}", orderData.getCustomer().getId());
            throw new IllegalArgumentException("Invalid order data");
        }
        
        // Generate unique order number
        orderData.setOrderNumber(generateOrderNumber());
        
        // Set initial status
        orderData.setStatus(OrderStatus.CREATED.name());
        
        // Save the order
        Order savedOrder = orderRepository.save(orderData);
        
        try {
            // Process the order through workflow
            orderWorkflow.processNewOrder(savedOrder);
            logger.info("Order created successfully with ID: {}", savedOrder.getId());
            return savedOrder;
        } catch (Exception e) {
            logger.error("Error in order workflow processing: {}", e.getMessage());
            // Handle workflow failure - revert to appropriate state
            savedOrder.setStatus(OrderStatus.ON_HOLD.name());
            orderRepository.save(savedOrder);
            throw new RuntimeException("Order creation failed in workflow", e);
        }
    }
    
    /**
     * Update the status of an existing order.
     * 
     * @param orderId The ID of the order to update
     * @param status The new status to set
     */
    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        logger.info("Updating order status for order ID: {} to {}", orderId, status);
        
        Order order = findOrderById(orderId);
        OrderStatus currentStatus = OrderStatus.valueOf(order.getStatus());
        
        // Validate status transition
        if (!isValidStatusTransition(currentStatus, status)) {
            logger.warn("Invalid order status transition from {} to {} for order: {}", 
                currentStatus, status, orderId);
            throw new IllegalStateException("Invalid order status transition");
        }
        
        // Update order status
        order.setStatus(status.name());
        orderRepository.save(order);
        
        // Execute workflow actions for the new status
        orderWorkflow.processStatusChange(order, status);
        
        logger.info("Order status updated successfully for order ID: {}", orderId);
    }
    
    /**
     * Get order history for a specific customer.
     * 
     * @param customerId The ID of the customer
     * @return List of orders for the customer
     */
    public List<Order> getOrderHistory(Long customerId) {
        logger.info("Retrieving order history for customer ID: {}", customerId);
        return orderRepository.findByCustomerId(customerId);
    }
    
    /**
     * Find orders by date range.
     * 
     * @param startDate The start date
     * @param endDate The end date
     * @return List of orders within the date range
     */
    public List<Order> findOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Retrieving orders between {} and {}", startDate, endDate);
        return orderRepository.findByCreatedAtBetween(startDate, endDate);
    }
    
    /**
     * Update the total amount for an order.
     * 
     * @param order The order to update
     */
    public void updateOrderTotal(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        
        // Calculate total from order items
        BigDecimal total = BigDecimal.ZERO;
        for (com.gradlemedium201.datamodel.entity.OrderItem item : order.getOrderItems()) {
            total = total.add(item.getSubtotal());
        }
        
        order.setTotal(total);
        orderRepository.save(order);
    }
    
    /**
     * Cancel an existing order if it's in a cancellable state.
     * 
     * @param orderId The ID of the order to cancel
     * @return true if order was cancelled, false otherwise
     */
    @Transactional
    public boolean cancelOrder(Long orderId) {
        logger.info("Attempting to cancel order with ID: {}", orderId);
        
        Order order = findOrderById(orderId);
        OrderStatus currentStatus = OrderStatus.valueOf(order.getStatus());
        
        // Check if order can be cancelled
        if (!canCancelOrder(currentStatus)) {
            logger.warn("Cannot cancel order with status {} for order ID: {}", 
                currentStatus, orderId);
            return false;
        }
        
        try {
            // Release reserved inventory
            releaseInventory(order);
            
            // Update order status
            order.setStatus(OrderStatus.CANCELLED.name());
            orderRepository.save(order);
            
            // Process cancellation in workflow
            orderWorkflow.processCancellation(order);
            
            logger.info("Order successfully cancelled for order ID: {}", orderId);
            return true;
        } catch (Exception e) {
            logger.error("Error cancelling order: {}", e.getMessage());
            throw new RuntimeException("Order cancellation failed", e);
        }
    }
    
    /**
     * Mark an order as fulfilled, typically called when items have been shipped.
     * 
     * @param orderId The ID of the order to fulfill
     */
    @Transactional
    public void fulfillOrder(Long orderId) {
        logger.info("Fulfilling order with ID: {}", orderId);
        
        Order order = findOrderById(orderId);
        OrderStatus currentStatus = OrderStatus.valueOf(order.getStatus());
        
        // Check if order can be fulfilled
        if (currentStatus != OrderStatus.PROCESSING && currentStatus != OrderStatus.PAYMENT_RECEIVED) {
            logger.warn("Cannot fulfill order with status {} for order ID: {}", 
                currentStatus, orderId);
            throw new IllegalStateException("Order cannot be fulfilled from current status");
        }
        
        try {
            // Update order status
            order.setStatus(OrderStatus.SHIPPED.name());
            orderRepository.save(order);
            
            // Process fulfillment in workflow
            orderWorkflow.processFulfillment(order);
            
            logger.info("Order successfully fulfilled for order ID: {}", orderId);
        } catch (Exception e) {
            logger.error("Error fulfilling order: {}", e.getMessage());
            throw new RuntimeException("Order fulfillment failed", e);
        }
    }
    
    /**
     * Mark an order as fulfilled, overloaded version accepting Order object.
     * 
     * @param order The order to fulfill
     * @return true if fulfillment was successful, false otherwise
     */
    @Transactional
    public boolean fulfillOrder(Order order) {
        try {
            logger.info("Fulfilling order: {}", order.getOrderNumber());
            
            // Update order status
            order.setStatus(OrderStatus.SHIPPED.name());
            orderRepository.save(order);
            
            // Process fulfillment in workflow
            orderWorkflow.processFulfillment(order);
            
            logger.info("Order successfully fulfilled: {}", order.getOrderNumber());
            return true;
        } catch (Exception e) {
            logger.error("Error fulfilling order: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Find an order by ID or throw an exception if not found.
     * 
     * @param orderId The ID of the order to find
     * @return The found order
     * @throws IllegalArgumentException if order not found
     */
    public Order findOrderById(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (!orderOpt.isPresent()) {
            logger.warn("Order not found with ID: {}", orderId);
            throw new IllegalArgumentException("Order not found with ID: " + orderId);
        }
        return orderOpt.get();
    }
    
    /**
     * Validate order data before processing.
     * 
     * @param orderData The order data to validate
     * @return true if valid, false otherwise
     */
    public boolean validateOrder(Order orderData) {
        // FIXME: Implement comprehensive order validation logic
        if (orderData == null || orderData.getCustomer() == null || 
            orderData.getOrderItems() == null || orderData.getOrderItems().isEmpty()) {
            return false;
        }
        
        // Check inventory availability for all items
        // TODO: Implement inventory check for all order items
        
        return true;
    }
    
    /**
     * Generate a unique order number.
     * 
     * @return A unique order number
     */
    private String generateOrderNumber() {
        // TODO: Implement more sophisticated order number generation
        return "ORD-" + System.currentTimeMillis();
    }
    
    /**
     * Validate if the requested status transition is allowed.
     * 
     * @param currentStatus The current order status
     * @param newStatus The requested new status
     * @return true if transition is valid, false otherwise
     */
    private boolean isValidStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Implement order state machine logic
        switch (currentStatus) {
            case CREATED:
                return newStatus == OrderStatus.PENDING_PAYMENT || 
                       newStatus == OrderStatus.CANCELLED;
                       
            case PENDING_PAYMENT:
                return newStatus == OrderStatus.PAYMENT_RECEIVED || 
                       newStatus == OrderStatus.CANCELLED;
                       
            case PAYMENT_RECEIVED:
                return newStatus == OrderStatus.PROCESSING || 
                       newStatus == OrderStatus.CANCELLED || 
                       newStatus == OrderStatus.REFUNDED;
                       
            case PROCESSING:
                return newStatus == OrderStatus.SHIPPED || 
                       newStatus == OrderStatus.ON_HOLD || 
                       newStatus == OrderStatus.CANCELLED;
                       
            case SHIPPED:
                return newStatus == OrderStatus.DELIVERED || 
                       newStatus == OrderStatus.ON_HOLD;
                       
            case ON_HOLD:
                return newStatus == OrderStatus.PROCESSING || 
                       newStatus == OrderStatus.CANCELLED || 
                       newStatus == OrderStatus.SHIPPED;
                       
            case DELIVERED:
                return newStatus == OrderStatus.REFUNDED;
                
            default:
                return false;
        }
    }
    
    /**
     * Check if an order can be cancelled based on its current status.
     * 
     * @param currentStatus The current order status
     * @return true if order can be cancelled, false otherwise
     */
    private boolean canCancelOrder(OrderStatus currentStatus) {
        return currentStatus == OrderStatus.CREATED || 
               currentStatus == OrderStatus.PENDING_PAYMENT ||
               currentStatus == OrderStatus.PAYMENT_RECEIVED ||
               currentStatus == OrderStatus.PROCESSING;
    }
    
    /**
     * Release inventory that was reserved for an order.
     * 
     * @param order The order containing items to release
     */
    private void releaseInventory(Order order) {
        // TODO: Implement inventory release logic for all order items
        order.getOrderItems().forEach(item -> {
            try {
                inventoryService.releaseReservedStock(
                    item.getProduct().getId(), 
                    item.getQuantity()
                );
            } catch (Exception e) {
                logger.error("Error releasing inventory for product {}: {}", 
                    item.getProduct().getId(), e.getMessage());
            }
        });
    }
}