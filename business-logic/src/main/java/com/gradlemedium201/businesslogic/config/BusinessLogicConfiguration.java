package com.gradlemedium201.businesslogic.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.Properties;

/**
 * Configuration class for business logic module including service configurations
 * and business rule settings.
 */
@Configuration
@EnableTransactionManagement
public class BusinessLogicConfiguration {

    /**
     * Configures the email sender for sending email notifications.
     * Sets up mail server properties from configuration.
     *
     * @return The configured JavaMailSender
     */
    @Bean
    public JavaMailSender emailConfiguration() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        
        // Configure mail server settings
        mailSender.setHost("localhost");
        mailSender.setPort(25);
        mailSender.setUsername("noreply@gradlemedium201.com");
        mailSender.setPassword("password");
        
        Properties mailProperties = new Properties();
        mailProperties.put("mail.transport.protocol", "smtp");
        mailProperties.put("mail.smtp.auth", "false");
        mailProperties.put("mail.debug", "true");
        
        mailSender.setJavaMailProperties(mailProperties);
        
        return mailSender;
    }
    
    /**
     * Configures the business logic properties bean.
     * This bean holds all configurable parameters for the business logic module.
     *
     * @return The business logic properties bean
     */
    @Bean
    public BusinessLogicProperties businessLogicProperties() {
        return new BusinessLogicProperties();
    }
}