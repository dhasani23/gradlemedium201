package com.gradlemedium201.businesslogic.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for the business logic module.
 * Contains settings for email notifications, order processing,
 * inventory thresholds, and other business rule parameters.
 */
@Component
@ConfigurationProperties(prefix = "business.logic")
public class BusinessLogicProperties {

    private Email email = new Email();
    private Order order = new Order();
    private Inventory inventory = new Inventory();
    private Payment payment = new Payment();
    private Scheduler scheduler = new Scheduler();

    /**
     * Email notification settings
     */
    public static class Email {
        private boolean sendOrderConfirmations = true;
        private boolean sendShipmentNotifications = true;
        private boolean sendPromotionalEmails = false;
        private int maxRetries = 3;
        private String fromAddress = "orders@gradlemedium201.com";

        public boolean isSendOrderConfirmations() {
            return sendOrderConfirmations;
        }

        public void setSendOrderConfirmations(boolean sendOrderConfirmations) {
            this.sendOrderConfirmations = sendOrderConfirmations;
        }

        public boolean isSendShipmentNotifications() {
            return sendShipmentNotifications;
        }

        public void setSendShipmentNotifications(boolean sendShipmentNotifications) {
            this.sendShipmentNotifications = sendShipmentNotifications;
        }

        public boolean isSendPromotionalEmails() {
            return sendPromotionalEmails;
        }

        public void setSendPromotionalEmails(boolean sendPromotionalEmails) {
            this.sendPromotionalEmails = sendPromotionalEmails;
        }

        public int getMaxRetries() {
            return maxRetries;
        }

        public void setMaxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
        }

        public String getFromAddress() {
            return fromAddress;
        }

        public void setFromAddress(String fromAddress) {
            this.fromAddress = fromAddress;
        }
    }

    /**
     * Order processing settings
     */
    public static class Order {
        private int processingTimeoutMinutes = 30;
        private boolean autoApproveOrders = false;
        private double minimumOrderValue = 10.0;
        private double freeShippingThreshold = 50.0;
        private boolean enableOrderHistory = true;

        public int getProcessingTimeoutMinutes() {
            return processingTimeoutMinutes;
        }

        public void setProcessingTimeoutMinutes(int processingTimeoutMinutes) {
            this.processingTimeoutMinutes = processingTimeoutMinutes;
        }

        public boolean isAutoApproveOrders() {
            return autoApproveOrders;
        }

        public void setAutoApproveOrders(boolean autoApproveOrders) {
            this.autoApproveOrders = autoApproveOrders;
        }

        public double getMinimumOrderValue() {
            return minimumOrderValue;
        }

        public void setMinimumOrderValue(double minimumOrderValue) {
            this.minimumOrderValue = minimumOrderValue;
        }

        public double getFreeShippingThreshold() {
            return freeShippingThreshold;
        }

        public void setFreeShippingThreshold(double freeShippingThreshold) {
            this.freeShippingThreshold = freeShippingThreshold;
        }

        public boolean isEnableOrderHistory() {
            return enableOrderHistory;
        }

        public void setEnableOrderHistory(boolean enableOrderHistory) {
            this.enableOrderHistory = enableOrderHistory;
        }
    }

    /**
     * Inventory management settings
     */
    public static class Inventory {
        private int lowStockThreshold = 5;
        private boolean enableAutomaticReorders = false;
        private int reorderQuantity = 20;
        private boolean trackInventoryChanges = true;
        private boolean allowBackorders = false;

        public int getLowStockThreshold() {
            return lowStockThreshold;
        }

        public void setLowStockThreshold(int lowStockThreshold) {
            this.lowStockThreshold = lowStockThreshold;
        }

        public boolean isEnableAutomaticReorders() {
            return enableAutomaticReorders;
        }

        public void setEnableAutomaticReorders(boolean enableAutomaticReorders) {
            this.enableAutomaticReorders = enableAutomaticReorders;
        }

        public int getReorderQuantity() {
            return reorderQuantity;
        }

        public void setReorderQuantity(int reorderQuantity) {
            this.reorderQuantity = reorderQuantity;
        }

        public boolean isTrackInventoryChanges() {
            return trackInventoryChanges;
        }

        public void setTrackInventoryChanges(boolean trackInventoryChanges) {
            this.trackInventoryChanges = trackInventoryChanges;
        }

        public boolean isAllowBackorders() {
            return allowBackorders;
        }

        public void setAllowBackorders(boolean allowBackorders) {
            this.allowBackorders = allowBackorders;
        }
    }

    /**
     * Payment processing settings
     */
    public static class Payment {
        private int authorizationTimeoutSeconds = 30;
        private boolean requireCvv = true;
        private boolean enableFraudDetection = true;
        private double maxTransactionAmount = 5000.0;
        private String[] supportedPaymentMethods = {"CREDIT_CARD", "PAYPAL", "BANK_TRANSFER"};

        public int getAuthorizationTimeoutSeconds() {
            return authorizationTimeoutSeconds;
        }

        public void setAuthorizationTimeoutSeconds(int authorizationTimeoutSeconds) {
            this.authorizationTimeoutSeconds = authorizationTimeoutSeconds;
        }

        public boolean isRequireCvv() {
            return requireCvv;
        }

        public void setRequireCvv(boolean requireCvv) {
            this.requireCvv = requireCvv;
        }

        public boolean isEnableFraudDetection() {
            return enableFraudDetection;
        }

        public void setEnableFraudDetection(boolean enableFraudDetection) {
            this.enableFraudDetection = enableFraudDetection;
        }

        public double getMaxTransactionAmount() {
            return maxTransactionAmount;
        }

        public void setMaxTransactionAmount(double maxTransactionAmount) {
            this.maxTransactionAmount = maxTransactionAmount;
        }

        public String[] getSupportedPaymentMethods() {
            return supportedPaymentMethods;
        }

        public void setSupportedPaymentMethods(String[] supportedPaymentMethods) {
            this.supportedPaymentMethods = supportedPaymentMethods;
        }
    }

    /**
     * Scheduler configuration settings
     */
    public static class Scheduler {
        private int poolSize = 5;
        private boolean enableScheduling = true;
        private String inventoryCheckCron = "0 0 * * * *";  // Every hour
        private String orderProcessingCron = "0 */15 * * * *";  // Every 15 minutes
        private String reportGenerationCron = "0 0 1 * * *";  // 1:00 AM every day

        public int getPoolSize() {
            return poolSize;
        }

        public void setPoolSize(int poolSize) {
            this.poolSize = poolSize;
        }

        public boolean isEnableScheduling() {
            return enableScheduling;
        }

        public void setEnableScheduling(boolean enableScheduling) {
            this.enableScheduling = enableScheduling;
        }

        public String getInventoryCheckCron() {
            return inventoryCheckCron;
        }

        public void setInventoryCheckCron(String inventoryCheckCron) {
            this.inventoryCheckCron = inventoryCheckCron;
        }

        public String getOrderProcessingCron() {
            return orderProcessingCron;
        }

        public void setOrderProcessingCron(String orderProcessingCron) {
            this.orderProcessingCron = orderProcessingCron;
        }

        public String getReportGenerationCron() {
            return reportGenerationCron;
        }

        public void setReportGenerationCron(String reportGenerationCron) {
            this.reportGenerationCron = reportGenerationCron;
        }
    }

    public Email getEmail() {
        return email;
    }

    public void setEmail(Email email) {
        this.email = email;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public Scheduler getScheduler() {
        return scheduler;
    }

    public void setScheduler(Scheduler scheduler) {
        this.scheduler = scheduler;
    }
}