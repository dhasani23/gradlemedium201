package com.gradlemedium201.businesslogic.processor;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.Payment;
import com.gradlemedium201.datamodel.entity.Product;
import com.gradlemedium201.datamodel.entity.Promotion;
import com.gradlemedium201.businesslogic.service.EmailService;
import com.gradlemedium201.businesslogic.service.SMSService;

/**
 * Processor responsible for handling various types of customer notifications 
 * including email notifications, SMS alerts, and push notifications.
 * 
 * This class provides methods for sending different types of notifications
 * such as order confirmations, payment receipts, shipping updates, 
 * promotional alerts, and low stock alerts.
 */
@Component
public class NotificationProcessor {
    
    private static final Logger logger = Logger.getLogger(NotificationProcessor.class.getName());
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private SMSService smsService;
    
    /**
     * Sends order confirmation notification to customer.
     * 
     * @param customer The customer who placed the order
     * @param order The order details
     */
    public void sendOrderConfirmation(Customer customer, Order order) {
        if (customer == null || order == null) {
            logger.warning("Cannot send order confirmation: customer or order is null");
            return;
        }
        
        try {
            // Send email confirmation
            emailService.sendOrderConfirmation(customer, order);
            
            // Send SMS notification if customer has a phone number
            if (customer.getPhoneNumber() != null && !customer.getPhoneNumber().isEmpty()) {
                String message = String.format("Your order #%s has been confirmed. Total amount: $%.2f",
                        order.getOrderNumber(), order.getTotalAmount());
                smsService.sendSMS(customer.getPhoneNumber(), message);
            }
            
            logger.info("Order confirmation sent successfully for order: " + order.getOrderNumber());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to send order confirmation", e);
            // FIXME: Implement retry mechanism for failed notifications
        }
    }
    
    /**
     * Sends payment receipt notification to customer.
     * 
     * @param customer The customer who made the payment
     * @param payment The payment details
     */
    public void sendPaymentReceipt(Customer customer, Payment payment) {
        if (customer == null || payment == null) {
            logger.warning("Cannot send payment receipt: customer or payment is null");
            return;
        }
        
        try {
            // Send email receipt
            emailService.sendPaymentConfirmation(customer, payment);
            
            // Send SMS notification for payment confirmation
            if (customer.getPhoneNumber() != null && !customer.getPhoneNumber().isEmpty()) {
                String message = String.format("Payment of $%.2f received for order #%s. Thank you!",
                        payment.getAmount(), payment.getOrder().getOrderNumber());
                smsService.sendSMS(customer.getPhoneNumber(), message);
            }
            
            logger.info("Payment receipt sent successfully for payment: " + payment.getTransactionId());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to send payment receipt", e);
        }
    }
    
    /**
     * Sends shipping update notification to customer.
     * 
     * @param customer The customer who placed the order
     * @param trackingInfo The shipping tracking information
     */
    public void sendShippingUpdate(Customer customer, String trackingInfo) {
        if (customer == null || trackingInfo == null || trackingInfo.isEmpty()) {
            logger.warning("Cannot send shipping update: customer or tracking info is null/empty");
            return;
        }
        
        try {
            // Send email with tracking details
            emailService.sendShippingUpdate(customer, trackingInfo);
            
            // Send SMS with tracking link
            if (customer.getPhoneNumber() != null && !customer.getPhoneNumber().isEmpty()) {
                String message = "Your order has shipped! Track it here: " + generateTrackingUrl(trackingInfo);
                smsService.sendSMS(customer.getPhoneNumber(), message);
            }
            
            logger.info("Shipping update sent successfully to customer: " + customer.getId());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to send shipping update", e);
        }
    }
    
    /**
     * Sends promotional alert notification to customer.
     * 
     * @param customer The target customer for the promotion
     * @param promotion The promotion details
     */
    public void sendPromotionalAlert(Customer customer, Promotion promotion) {
        if (customer == null || promotion == null) {
            logger.warning("Cannot send promotional alert: customer or promotion is null");
            return;
        }
        
        try {
            // Check if customer has opted for promotional emails
            if (isCustomerOptedInForPromotions(customer)) {
                // Send promotional email
                emailService.sendPromotionalEmail(customer, promotion);
                
                // Send SMS if opted in for promotional SMS and has phone number
                if (isCustomerOptedInForSms(customer) && customer.getPhoneNumber() != null 
                        && !customer.getPhoneNumber().isEmpty()) {
                    String message = String.format("Special offer: %s. Use code %s at checkout!",
                            promotion.getDescription(), promotion.getPromotionCode());
                    smsService.sendSMS(customer.getPhoneNumber(), message);
                }
                
                logger.info("Promotional alert sent to customer: " + customer.getId());
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to send promotional alert", e);
        }
    }
    
    /**
     * Sends low stock alert to administrators.
     * 
     * @param administrators List of administrator email addresses
     * @param product The product that is low in stock
     */
    public void sendLowStockAlert(List<String> administrators, Product product) {
        if (administrators == null || administrators.isEmpty() || product == null) {
            logger.warning("Cannot send low stock alert: administrators list is empty or product is null");
            return;
        }
        
        try {
            // Send email alerts to all administrators
            for (String adminEmail : administrators) {
                emailService.sendLowStockAlert(adminEmail, product);
            }
            
            // TODO: Implement SMS alerts for urgent low stock situations
            
            logger.info("Low stock alert sent for product: " + product.getSku());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to send low stock alert", e);
        }
    }
    
    /**
     * Generates a tracking URL from tracking information.
     * 
     * @param trackingInfo The tracking information
     * @return A URL for tracking the shipment
     */
    private String generateTrackingUrl(String trackingInfo) {
        // TODO: Implement proper tracking URL generation based on carrier
        return "https://tracking.example.com?number=" + trackingInfo;
    }
    
    /**
     * Checks if customer has opted in for promotional communications.
     * 
     * @param customer The customer to check
     * @return true if the customer has opted in, false otherwise
     */
    private boolean isCustomerOptedInForPromotions(Customer customer) {
        // TODO: Implement actual opt-in check from customer preferences
        return true; // Placeholder implementation
    }
    
    /**
     * Checks if customer has opted in for SMS communications.
     * 
     * @param customer The customer to check
     * @return true if the customer has opted in for SMS, false otherwise
     */
    /**
     * Sends inventory alert notification to administrators.
     * 
     * @param inventory The inventory that triggered the alert
     * @param alertMessage The message describing the alert
     */
    public void sendInventoryAlert(com.gradlemedium201.datamodel.entity.Inventory inventory, String alertMessage) {
        if (inventory == null || alertMessage == null || alertMessage.isEmpty()) {
            logger.warning("Cannot send inventory alert: inventory or alert message is null/empty");
            return;
        }
        
        try {
            // Get the product associated with the inventory
            Product product = inventory.getProduct();
            
            // Create a list of admin emails (in a real app, this would come from configuration)
            List<String> administrators = new ArrayList<>();
            administrators.add("admin@example.com");
            administrators.add("inventory@example.com");
            
            // Send email alerts to all administrators
            for (String adminEmail : administrators) {
                emailService.sendInventoryAlert(adminEmail, product, alertMessage);
            }
            
            logger.info("Inventory alert sent for product: " + product.getSku());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to send inventory alert", e);
        }
    }
    private boolean isCustomerOptedInForSms(Customer customer) {
        // TODO: Implement actual SMS opt-in check from customer preferences
        return true; // Placeholder implementation
    }
}