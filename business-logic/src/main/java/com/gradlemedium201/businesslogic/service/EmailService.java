package com.gradlemedium201.businesslogic.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.gradlemedium201.businesslogic.template.EmailTemplate;
import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.Payment;
import com.gradlemedium201.datamodel.entity.Product;

/**
 * Service responsible for sending emails to customers and administrators.
 * Uses Spring's JavaMailSender for email delivery.
 */
@Service
public class EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    
    private final JavaMailSender mailSender;
    private final EmailTemplate emailTemplate;
    
    @Value("${app.email.from:noreply@gradlemedium201.com}")
    private String fromEmail;
    
    /**
     * Creates a new email service with the specified dependencies.
     * 
     * @param mailSender The JavaMailSender for email delivery
     * @param emailTemplate The email template service for generating content
     */
    @Autowired
    public EmailService(JavaMailSender mailSender, EmailTemplate emailTemplate) {
        this.mailSender = mailSender;
        this.emailTemplate = emailTemplate;
    }
    
    /**
     * Sends an order confirmation email to a customer.
     * 
     * @param customer The customer who placed the order
     * @param order The order that was placed
     * @return true if the email was sent successfully
     */
    public boolean sendOrderConfirmation(Customer customer, Order order) {
        try {
            String subject = "Order Confirmation - Order #" + order.getId();
            String content = emailTemplate.formatOrderConfirmation(customer, order);
            sendEmail(customer.getEmail(), subject, content);
            logger.info("Sent order confirmation email for order {}", order.getId());
            return true;
        } catch (Exception e) {
            logger.error("Failed to send order confirmation email", e);
            return false;
        }
    }
    
    /**
     * Sends a welcome email to a newly registered customer.
     * 
     * @param customer The newly registered customer
     * @return true if the email was sent successfully
     */
    public boolean sendWelcomeEmail(Customer customer) {
        try {
            String subject = "Welcome to GradleMedium201!";
            String content = emailTemplate.formatWelcomeEmail(customer);
            sendEmail(customer.getEmail(), subject, content);
            logger.info("Sent welcome email to {}", customer.getEmail());
            return true;
        } catch (Exception e) {
            logger.error("Failed to send welcome email", e);
            return false;
        }
    }
    
    /**
     * Sends a payment confirmation email to a customer.
     * 
     * @param customer The customer who made the payment
     * @param payment The payment details
     * @return true if the email was sent successfully
     */
    public boolean sendPaymentConfirmation(Customer customer, Payment payment) {
        try {
            String subject = "Payment Confirmation - Payment #" + payment.getId();
            String content = "Payment confirmed for the amount of " + payment.getAmount();
            sendEmail(customer.getEmail(), subject, content);
            logger.info("Sent payment confirmation email for payment {}", payment.getId());
            return true;
        } catch (Exception e) {
            logger.error("Failed to send payment confirmation email", e);
            return false;
        }
    }
    
    /**
     * Sends a shipping update email to a customer.
     * 
     * @param customer The customer who placed the order
     * @param trackingInfo The shipping tracking information
     * @return true if the email was sent successfully
     */
    public boolean sendShippingUpdate(Customer customer, String trackingInfo) {
        try {
            String subject = "Your Order Has Shipped";
            String content = "Your order has shipped. Tracking information: " + trackingInfo;
            sendEmail(customer.getEmail(), subject, content);
            logger.info("Sent shipping update email to {}", customer.getEmail());
            return true;
        } catch (Exception e) {
            logger.error("Failed to send shipping update email", e);
            return false;
        }
    }
    
    /**
     * Sends a promotional email to a customer.
     * 
     * @param customer The customer receiving the promotion
     * @param promotion The promotion details
     * @return true if the email was sent successfully
     */
    public boolean sendPromotionalEmail(Customer customer, Object promotion) {
        try {
            String subject = "Special Offer Just For You!";
            String content = emailTemplate.formatPromotionalEmail(customer, promotion);
            sendEmail(customer.getEmail(), subject, content);
            logger.info("Sent promotional email to {}", customer.getEmail());
            return true;
        } catch (Exception e) {
            logger.error("Failed to send promotional email", e);
            return false;
        }
    }
    
    /**
     * Sends a low stock alert to an administrator.
     * 
     * @param adminEmail The administrator's email address
     * @param product The product with low stock
     * @return true if the email was sent successfully
     */
    public boolean sendLowStockAlert(String adminEmail, Product product) {
        try {
            String subject = "Low Stock Alert: " + product.getName();
            String content = emailTemplate.formatLowStockAlert(product);
            sendEmail(adminEmail, subject, content);
            logger.info("Sent low stock alert for product {}", product.getId());
            return true;
        } catch (Exception e) {
            logger.error("Failed to send low stock alert", e);
            return false;
        }
    }
    
    /**
     * Sends an email with the specified subject and content.
     * 
     * @param recipientEmail The recipient's email address
     * @param subject The email subject
     * @param content The email content
     */
    /**
     * Sends an inventory alert to an administrator.
     * 
     * @param adminEmail The administrator's email address
     * @param product The product with inventory alert
     * @param alertMessage The message describing the alert
     * @return true if the email was sent successfully
     */
    public boolean sendInventoryAlert(String adminEmail, Product product, String alertMessage) {
        try {
            String subject = "Inventory Alert: " + product.getName();
            String content = "Inventory Alert for " + product.getName() + " (ID: " + product.getId() + "):\n\n" + 
                           alertMessage + "\n\n" +
                           "Please take appropriate action.";
            sendEmail(adminEmail, subject, content);
            logger.info("Sent inventory alert for product {}", product.getId());
            return true;
        } catch (Exception e) {
            logger.error("Failed to send inventory alert", e);
            return false;
        }
    }
    private void sendEmail(String recipientEmail, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(recipientEmail);
        message.setSubject(subject);
        message.setText(content);
        
        mailSender.send(message);
    }
}