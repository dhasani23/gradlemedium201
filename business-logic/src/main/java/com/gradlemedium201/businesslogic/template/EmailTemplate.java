package com.gradlemedium201.businesslogic.template;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.gradlemedium201.datamodel.entity.Customer;
import com.gradlemedium201.datamodel.entity.Order;
import com.gradlemedium201.datamodel.entity.Product;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Service responsible for generating email content using templates.
 * Uses Thymeleaf as the templating engine to create consistent email messages.
 */
@Component
public class EmailTemplate {
    
    private final TemplateEngine templateEngine;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy");
    private final Map<String, String> defaultTemplateVariables;
    
    /**
     * Creates a new email template service with the specified template engine.
     * Initializes default template variables used across all emails.
     * 
     * @param templateEngine The Thymeleaf template engine for processing templates
     */
    @Autowired
    public EmailTemplate(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
        
        // Initialize default template variables used in all emails
        this.defaultTemplateVariables = new HashMap<>();
        this.defaultTemplateVariables.put("companyName", "GradleMedium201");
        this.defaultTemplateVariables.put("companyAddress", "123 E-Commerce Street, Gradle City");
        this.defaultTemplateVariables.put("supportEmail", "support@gradlemedium201.com");
        this.defaultTemplateVariables.put("supportPhone", "+1-555-GRADLE-201");
        this.defaultTemplateVariables.put("currentYear", String.valueOf(LocalDate.now().getYear()));
        this.defaultTemplateVariables.put("websiteUrl", "https://www.gradlemedium201.com");
    }
    
    // Simplified placeholder methods that would normally use Thymeleaf templates
    
    /**
     * Formats the order confirmation email
     *
     * @param customer The customer who placed the order
     * @param order The order that was placed
     * @return The formatted email content
     */
    public String formatOrderConfirmation(Customer customer, Order order) {
        return "Order confirmation placeholder for order " + order.getId();
    }
    
    /**
     * Formats the welcome email for new customers
     *
     * @param customer The newly registered customer
     * @return The formatted email content
     */
    public String formatWelcomeEmail(Customer customer) {
        return "Welcome email placeholder for " + customer.getEmail();
    }
    
    /**
     * Formats promotional emails
     *
     * @param customer The customer receiving the promotion
     * @param promotion The promotion details
     * @return The formatted email content
     */
    public String formatPromotionalEmail(Customer customer, Object promotion) {
        return "Promotional email placeholder for " + customer.getEmail();
    }
    
    /**
     * Formats password reset emails
     *
     * @param customer The customer who requested password reset
     * @param resetToken The password reset token
     * @return The formatted email content
     */
    public String formatPasswordResetEmail(Customer customer, String resetToken) {
        return "Password reset email placeholder for " + customer.getEmail();
    }
    
    /**
     * Formats shipping notification emails
     *
     * @param customer The customer receiving the shipment
     * @param order The order being shipped
     * @param trackingNumber The shipment tracking number
     * @return The formatted email content
     */
    public String formatShippingNotification(Customer customer, Order order, String trackingNumber) {
        return "Shipping notification placeholder for order " + order.getId();
    }
    
    /**
     * Formats low stock alert emails for admin users
     *
     * @param product The product with low stock
     * @return The formatted email content
     */
    public String formatLowStockAlert(Product product) {
        return "Low stock alert placeholder for product " + product.getName();
    }
}