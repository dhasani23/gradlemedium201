package com.gradlemedium201.configuration.notification;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for sending notifications about system events.
 * Used by event listeners to notify relevant components about configuration changes.
 */
@Service
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    /**
     * Sends a notification with the specified level and message.
     * 
     * @param level the notification level (INFO, WARN, ERROR)
     * @param message the notification message
     */
    public void sendNotification(NotificationLevel level, String message) {
        // Log the notification
        switch (level) {
            case INFO:
                logger.info("NOTIFICATION: {}", message);
                break;
            case WARN:
                logger.warn("NOTIFICATION: {}", message);
                break;
            case ERROR:
                logger.error("NOTIFICATION: {}", message);
                break;
            default:
                logger.info("NOTIFICATION: {}", message);
        }
        
        // In a real implementation, this might:
        // - Send emails to administrators
        // - Push to a message queue
        // - Update a notification dashboard
        // - Trigger webhooks
    }
    
    /**
     * Sends an info-level notification.
     * 
     * @param message the notification message
     */
    public void sendInfoNotification(String message) {
        sendNotification(NotificationLevel.INFO, message);
    }
    
    /**
     * Sends a warning-level notification.
     * 
     * @param message the notification message
     */
    public void sendWarningNotification(String message) {
        sendNotification(NotificationLevel.WARN, message);
    }
    
    /**
     * Sends an error-level notification.
     * 
     * @param message the notification message
     */
    public void sendErrorNotification(String message) {
        sendNotification(NotificationLevel.ERROR, message);
    }
    
    /**
     * Notification levels for determining severity.
     */
    public enum NotificationLevel {
        INFO,
        WARN,
        ERROR
    }
}