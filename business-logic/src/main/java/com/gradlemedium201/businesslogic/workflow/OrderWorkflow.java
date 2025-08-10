package com.gradlemedium201.businesslogic.workflow;

import com.gradlemedium201.businesslogic.service.OrderService;
import com.gradlemedium201.businesslogic.service.PaymentService;
import com.gradlemedium201.businesslogic.service.InventoryService;
import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Workflow manager for order processing including order validation, payment processing, 
 * inventory allocation, and fulfillment.
 * 
 * This class coordinates the complete order processing flow through its various steps:
 * 1. Order validation
 * 2. Inventory allocation
 * 3. Payment processing
 * 4. Order fulfillment
 */
@Component
public class OrderWorkflow {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderWorkflow.class);
    
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final InventoryService inventoryService;
    
    /**
     * Constructor for dependency injection.
     *
     * @param orderService Service for order operations
     * @param paymentService Service for payment processing
     * @param inventoryService Service for inventory management
     */
    @Autowired
    public OrderWorkflow(OrderService orderService, PaymentService paymentService, InventoryService inventoryService) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.inventoryService = inventoryService;
    }
    
    /**
     * Process complete order workflow from validation to fulfillment.
     * Coordinates the sequential execution of all order processing steps.
     *
     * @param order The order to process
     * @return OrderProcessResult containing the result of the workflow execution
     */
    @Transactional
    public OrderProcessResult processOrder(Order order) {
        logger.info("Starting order workflow processing for order: {}", order.getOrderNumber());
        OrderProcessResult result = new OrderProcessResult(order.getId());
        
        try {
            // Step 1: Validate the order
            if (!validateOrderStep(order)) {
                result.setStatus(OrderProcessResult.Status.VALIDATION_FAILED);
                result.addMessage("Order validation failed");
                return result;
            }
            
            // Step 2: Allocate inventory
            if (!allocateInventoryStep(order)) {
                result.setStatus(OrderProcessResult.Status.INVENTORY_ALLOCATION_FAILED);
                result.addMessage("Inventory allocation failed - some items may be out of stock");
                return result;
            }
            
            // Step 3: Process payment
            if (!processPaymentStep(order)) {
                // Release the allocated inventory since payment failed
                inventoryService.releaseAllocatedInventory(order);
                result.setStatus(OrderProcessResult.Status.PAYMENT_FAILED);
                result.addMessage("Payment processing failed");
                return result;
            }
            
            // Step 4: Fulfill order
            if (!fulfillOrderStep(order)) {
                // Payment was successful but fulfillment failed
                // Note: We don't reverse the payment here as it requires manual intervention
                result.setStatus(OrderProcessResult.Status.FULFILLMENT_FAILED);
                result.addMessage("Order fulfillment failed - requires manual intervention");
                return result;
            }
            
            // Order successfully processed
            result.setStatus(OrderProcessResult.Status.SUCCESS);
            result.addMessage("Order processed successfully");
            logger.info("Order workflow completed successfully for order: {}", order.getOrderNumber());
            return result;
            
        } catch (Exception e) {
            logger.error("Error processing order workflow for order: " + order.getOrderNumber(), e);
            result.setStatus(OrderProcessResult.Status.ERROR);
            result.addMessage("Unexpected error: " + e.getMessage());
            
            // FIXME: Add better error handling with specific recovery mechanisms for different exception types
            return result;
        }
    }
    
    /**
     * Validates order data and business constraints.
     *
     * @param order The order to validate
     * @return true if order is valid, false otherwise
     */
    public boolean validateOrderStep(Order order) {
        logger.debug("Validating order: {}", order.getOrderNumber());
        
        // Validate order has items
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            logger.warn("Order {} has no items", order.getOrderNumber());
            return false;
        }
        
        // Validate customer information
        if (order.getCustomer() == null || order.getCustomer().getId() == null) {
            logger.warn("Order {} has invalid customer information", order.getOrderNumber());
            return false;
        }
        
        // Validate shipping address
        if (order.getShippingAddress() == null) {
            logger.warn("Order {} has no shipping address", order.getOrderNumber());
            return false;
        }
        
        // TODO: Add validation for minimum order amount
        // TODO: Add validation for maximum order quantity per item
        
        // Delegate to order service for additional business validations
        return orderService.validateOrder(order);
    }
    
    /**
     * Allocates inventory for all items in the order.
     *
     * @param order The order to allocate inventory for
     * @return true if all inventory was successfully allocated, false otherwise
     */
    public boolean allocateInventoryStep(Order order) {
        logger.debug("Allocating inventory for order: {}", order.getOrderNumber());
        
        try {
            // Delegate to inventory service to handle the allocation
            return inventoryService.allocateInventoryForOrder(order);
        } catch (Exception e) {
            logger.error("Error allocating inventory for order: " + order.getOrderNumber(), e);
            return false;
        }
    }
    
    /**
     * Processes payment for the order.
     *
     * @param order The order to process payment for
     * @return true if payment was successful, false otherwise
     */
    public boolean processPaymentStep(Order order) {
        logger.debug("Processing payment for order: {}", order.getOrderNumber());
        
        try {
            // Calculate final order total including tax and shipping
            order.calculateTotalAmount();
            
            // Update the order with calculated total
            orderService.updateOrderTotal(order);
            
            // Process payment through payment service
            Payment payment = paymentService.processPaymentForOrder(order);
            return payment != null && payment.isSuccessful();
        } catch (Exception e) {
            logger.error("Error processing payment for order: " + order.getOrderNumber(), e);
            return false;
        }
    }
    
    /**
     * Marks order as fulfilled and ready for shipping.
     *
     * @param order The order to fulfill
     * @return true if fulfillment was successful, false otherwise
     */
    public boolean fulfillOrderStep(Order order) {
        logger.debug("Fulfilling order: {}", order.getOrderNumber());
        
        try {
            // Update order status to fulfilled
            order.setStatus("FULFILLED");
            
            // Delegate to order service to handle fulfillment process
            return orderService.fulfillOrder(order);
        } catch (Exception e) {
            logger.error("Error fulfilling order: " + order.getOrderNumber(), e);
            return false;
        }
    }
    
    /**
     * Process a new order through the workflow.
     *
     * @param order The order to process
     */
    @Transactional
    public void processNewOrder(Order order) {
        logger.info("Processing new order: {}", order.getOrderNumber());
        OrderProcessResult result = processOrder(order);
        
        if (!result.isSuccessful()) {
            logger.warn("New order processing failed: {}", result.getMessages());
        } else {
            logger.info("New order processed successfully: {}", order.getOrderNumber());
        }
    }
    
    /**
     * Process order status change with appropriate actions.
     *
     * @param order The order being changed
     * @param status The new status
     */
    @Transactional
    public void processStatusChange(Order order, OrderService.OrderStatus status) {
        logger.info("Processing status change for order: {} to {}", order.getOrderNumber(), status);
        
        switch (status) {
            case PENDING_PAYMENT:
                // Nothing special to do here
                break;
                
            case PAYMENT_RECEIVED:
                // Trigger inventory allocation if not already done
                if (!order.isInventoryAllocated()) {
                    allocateInventoryStep(order);
                }
                break;
                
            case PROCESSING:
                // Prepare order for fulfillment
                // This might involve notifying warehouse system, etc.
                break;
                
            case SHIPPED:
                // Track shipment, send notification
                break;
                
            case DELIVERED:
                // Complete the order lifecycle
                // This might involve customer satisfaction surveys
                break;
                
            case CANCELLED:
                // Handle cancellation - release inventory, refund if needed
                processCancellation(order);
                break;
                
            case REFUNDED:
                // Handle refund processing
                break;
                
            default:
                logger.warn("Unhandled status change for order: {} to {}", order.getOrderNumber(), status);
                break;
        }
    }
    
    /**
     * Process order cancellation with inventory release and payment refund if needed.
     *
     * @param order The order to cancel
     */
    @Transactional
    public void processCancellation(Order order) {
        logger.info("Processing cancellation for order: {}", order.getOrderNumber());
        
        try {
            // Release allocated inventory
            inventoryService.releaseAllocatedInventory(order);
            
            // Refund payment if already processed
            if (order.isPaid()) {
                // This is simplified - in real app would check payment status
                // and possibly only refund if within a certain timeframe
                logger.info("Initiating refund for cancelled order: {}", order.getOrderNumber());
                // paymentService.refundOrderPayment(order);
            }
            
            logger.info("Order cancellation processed successfully: {}", order.getOrderNumber());
        } catch (Exception e) {
            logger.error("Error processing order cancellation: " + e.getMessage(), e);
            throw new RuntimeException("Order cancellation processing failed", e);
        }
    }
    
    /**
     * Process order fulfillment including shipment preparation.
     *
     * @param order The order to fulfill
     */
    @Transactional
    public void processFulfillment(Order order) {
        logger.info("Processing fulfillment for order: {}", order.getOrderNumber());
        
        try {
            // Convert allocated inventory to consumed
            inventoryService.confirmInventoryConsumption(order);
            
            // Prepare shipment information
            // This might involve generating shipping labels, etc.
            
            logger.info("Order fulfillment processed successfully: {}", order.getOrderNumber());
        } catch (Exception e) {
            logger.error("Error processing order fulfillment: " + e.getMessage(), e);
            throw new RuntimeException("Order fulfillment processing failed", e);
        }
    }
    
    /**
     * Result class for order processing workflow.
     * Encapsulates the outcome of the order processing workflow.
     */
    public static class OrderProcessResult {
        
        /**
         * Enum representing different status outcomes of the order processing workflow
         */
        public enum Status {
            SUCCESS,
            VALIDATION_FAILED,
            INVENTORY_ALLOCATION_FAILED,
            PAYMENT_FAILED,
            FULFILLMENT_FAILED,
            ERROR
        }
        
        private final Long orderId;
        private Status status;
        private final java.util.List<String> messages;
        
        /**
         * Constructor with order ID.
         * 
         * @param orderId The ID of the order being processed
         */
        public OrderProcessResult(Long orderId) {
            this.orderId = orderId;
            this.messages = new java.util.ArrayList<>();
            this.status = Status.ERROR; // Default to error until success is confirmed
        }
        
        /**
         * Get the order ID.
         * 
         * @return the order ID
         */
        public Long getOrderId() {
            return orderId;
        }
        
        /**
         * Get the processing status.
         * 
         * @return the status
         */
        public Status getStatus() {
            return status;
        }
        
        /**
         * Set the processing status.
         * 
         * @param status the status to set
         */
        public void setStatus(Status status) {
            this.status = status;
        }
        
        /**
         * Get the processing messages.
         * 
         * @return the list of messages
         */
        public java.util.List<String> getMessages() {
            return new java.util.ArrayList<>(messages);
        }
        
        /**
         * Add a processing message.
         * 
         * @param message the message to add
         */
        public void addMessage(String message) {
            this.messages.add(message);
        }
        
        /**
         * Check if processing was successful.
         * 
         * @return true if status is SUCCESS, false otherwise
         */
        public boolean isSuccessful() {
            return status == Status.SUCCESS;
        }
    }
}