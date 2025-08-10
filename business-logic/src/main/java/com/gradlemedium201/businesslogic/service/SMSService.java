package com.gradlemedium201.businesslogic.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service responsible for sending SMS notifications to customers.
 * This is a placeholder implementation that logs messages instead of actually sending them.
 */
@Service
public class SMSService {

    private static final Logger logger = LoggerFactory.getLogger(SMSService.class);

    /**
     * Sends an SMS message to the specified phone number.
     *
     * @param phoneNumber The recipient's phone number
     * @param message The message to send
     * @return true if the message was sent successfully
     */
    public boolean sendSMS(String phoneNumber, String message) {
        logger.info("SIMULATED SMS to {}: {}", phoneNumber, message);
        return true;
    }
}