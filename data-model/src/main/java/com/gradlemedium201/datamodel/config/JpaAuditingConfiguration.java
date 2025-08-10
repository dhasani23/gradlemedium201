package com.gradlemedium201.datamodel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Spring configuration class enabling JPA auditing for automatic timestamp and user tracking.
 * 
 * This configuration enables automatic population of auditing fields in entities extending BaseEntity,
 * such as createdBy, updatedBy, createdDate, and updatedDate.
 * 
 * The configuration provides:
 * - Custom auditor provider that retrieves the current user from the application context
 * - Custom date time provider that supplies current timestamps for audit fields
 * 
 * @author gradlemedium201
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider", dateTimeProviderRef = "dateTimeProvider")
public class JpaAuditingConfiguration {
    
    /**
     * Provides the current auditor (user) for JPA auditing.
     * 
     * This implementation returns a default system user.
     * In a real application, this would be integrated with the security system.
     * 
     * @return AuditorAware implementation that provides the current user's username
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // FIXME: In a real application, integrate with security context
            return Optional.of("system");
        };
    }
    
    /**
     * Provides current date time for JPA auditing.
     * 
     * This implementation supplies the current date and time for automatic population of
     * timestamp fields in auditable entities.
     * 
     * @return DateTimeProvider implementation that provides the current LocalDateTime
     */
    @Bean
    public DateTimeProvider dateTimeProvider() {
        return () -> Optional.of(LocalDateTime.now());
    }
    
    /**
     * Returns the auditor (username) outside the context of JPA auditing.
     * 
     * This is a utility method that can be used by non-JPA components to maintain
     * consistent auditing information.
     * 
     * @return the current auditor username or "system" if not available
     */
    public static String getCurrentAuditor() {
        // FIXME: In a real application, integrate with security context
        return "system";
    }
}