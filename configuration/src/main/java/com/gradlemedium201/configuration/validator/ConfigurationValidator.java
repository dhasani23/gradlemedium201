package com.gradlemedium201.configuration.validator;

import com.gradlemedium201.configuration.properties.ApplicationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import javax.annotation.PostConstruct;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Configuration validation service class that validates configuration properties and settings.
 * This service is responsible for ensuring that all application configuration values
 * meet their respective validation rules.
 */
@Service
public class ConfigurationValidator {

    private static final Logger logger = LoggerFactory.getLogger(ConfigurationValidator.class);
    
    /**
     * Application properties to validate
     */
    private final ApplicationProperties applicationProperties;
    
    /**
     * Map of validation rules where key is the property name and value is the validation rule
     */
    private final Map<String, ValidationRule> validationRules;

    /**
     * Constructor for ConfigurationValidator
     *
     * @param applicationProperties application properties to validate
     */
    @Autowired
    public ConfigurationValidator(ApplicationProperties applicationProperties) {
        this.applicationProperties = applicationProperties;
        this.validationRules = new ConcurrentHashMap<>();
        
        // Default initialization will be done in init() method
    }
    
    /**
     * Initialize default validation rules
     */
    @PostConstruct
    public void init() {
        // Add some default validation rules
        addValidationRule("application.name", new ValidationRule() {
            @Override
            public boolean validate(Object value) {
                if (!(value instanceof String)) return false;
                String nameValue = (String) value;
                return nameValue != null && !nameValue.trim().isEmpty();
            }
            
            @Override
            public String getErrorMessage() {
                return "Application name must not be empty";
            }
        });
        
        addValidationRule("application.version", new ValidationRule() {
            @Override
            public boolean validate(Object value) {
                if (!(value instanceof String)) return false;
                String version = (String) value;
                return version != null && version.matches("^\\d+\\.\\d+(\\.\\d+)?(-[a-zA-Z0-9]+)?$");
            }
            
            @Override
            public String getErrorMessage() {
                return "Application version must follow semantic versioning format (e.g., 1.0.0)";
            }
        });
        
        addValidationRule("application.environment", new ValidationRule() {
            @Override
            public boolean validate(Object value) {
                if (!(value instanceof String)) return false;
                String env = (String) value;
                return env != null && env.matches("(?i)dev|test|prod");
            }
            
            @Override
            public String getErrorMessage() {
                return "Environment must be one of: dev, test, prod";
            }
        });
        
        logger.debug("ConfigurationValidator initialized with {} default validation rules", validationRules.size());
    }

    /**
     * Validates all configuration properties according to their validation rules.
     * For each property with a validation rule, the rule is applied and any errors
     * are collected into a list.
     *
     * @return list of validation errors, empty if all properties are valid
     */
    public List<ValidationError> validateConfiguration() {
        logger.debug("Validating all configuration properties");
        
        List<ValidationError> errors = new ArrayList<>();
        
        // Validate properties using reflection to get all property values
        Field[] fields = ApplicationProperties.class.getDeclaredFields();
        
        for (Field field : fields) {
            String propertyName = "application." + field.getName();
            
            if (validationRules.containsKey(propertyName)) {
                try {
                    // Make field accessible
                    field.setAccessible(true);
                    Object value = field.get(applicationProperties);
                    
                    boolean isValid = validateProperty(propertyName, value);
                    if (!isValid) {
                        ValidationRule rule = validationRules.get(propertyName);
                        errors.add(new ValidationError(propertyName, value, rule.getErrorMessage()));
                    }
                } catch (IllegalAccessException e) {
                    logger.error("Failed to access property: {}", propertyName, e);
                    errors.add(new ValidationError(propertyName, null, 
                            "Failed to access property: " + e.getMessage()));
                }
            } else {
                logger.trace("No validation rule for property: {}", propertyName);
            }
        }
        
        // You can also validate other property objects here by adding more validation code
        
        logger.info("Configuration validation completed with {} errors", errors.size());
        return errors;
    }

    /**
     * Validates a specific property value according to its validation rule.
     * If no validation rule exists for the property, it's considered valid.
     *
     * @param propertyName the name of the property to validate
     * @param value the value to validate
     * @return true if the property is valid, false otherwise
     */
    public boolean validateProperty(String propertyName, Object value) {
        logger.debug("Validating property: {} = {}", propertyName, value);
        
        if (!validationRules.containsKey(propertyName)) {
            // No validation rule for this property, consider it valid
            logger.trace("No validation rule for property: {}", propertyName);
            return true;
        }
        
        ValidationRule rule = validationRules.get(propertyName);
        boolean isValid = rule.validate(value);
        
        if (!isValid) {
            logger.warn("Validation failed for property: {} = {}, Error: {}", 
                    propertyName, value, rule.getErrorMessage());
        }
        
        return isValid;
    }
    
    /**
     * Adds a validation rule for a property.
     * If a rule already exists for the property, it will be replaced.
     *
     * @param propertyName the name of the property to add a rule for
     * @param rule the validation rule to add
     */
    public void addValidationRule(String propertyName, ValidationRule rule) {
        logger.debug("Adding validation rule for property: {}", propertyName);
        
        if (propertyName == null || propertyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Property name cannot be null or empty");
        }
        
        if (rule == null) {
            throw new IllegalArgumentException("Validation rule cannot be null");
        }
        
        validationRules.put(propertyName, rule);
    }
    
    /**
     * Gets a read-only view of all validation rules
     * 
     * @return map of property names to validation rules
     */
    public Map<String, ValidationRule> getValidationRules() {
        return Collections.unmodifiableMap(validationRules);
    }
    
    /**
     * Removes a validation rule for a property
     * 
     * @param propertyName the name of the property to remove the rule for
     * @return true if a rule was removed, false otherwise
     */
    public boolean removeValidationRule(String propertyName) {
        logger.debug("Removing validation rule for property: {}", propertyName);
        return validationRules.remove(propertyName) != null;
    }
    
    /**
     * Validates a specific property using Java Bean property conventions.
     * This method uses the getter method for the property.
     * 
     * @param propertyName the name of the property to validate (without "application." prefix)
     * @return true if valid, false otherwise
     */
    public boolean validatePropertyByName(String propertyName) {
        // Handle property names with or without prefix
        String fullPropertyName = propertyName.startsWith("application.") 
                ? propertyName 
                : "application." + propertyName;
                
        // Get property value using getter method
        String getterMethodName = "get" + 
                propertyName.substring(0, 1).toUpperCase() + 
                propertyName.substring(1);
        
        try {
            Method getterMethod = ReflectionUtils.findMethod(ApplicationProperties.class, getterMethodName);
            if (getterMethod == null) {
                // Try isXxx for boolean properties
                getterMethodName = "is" + 
                        propertyName.substring(0, 1).toUpperCase() + 
                        propertyName.substring(1);
                getterMethod = ReflectionUtils.findMethod(ApplicationProperties.class, getterMethodName);
            }
            
            if (getterMethod != null) {
                Object value = getterMethod.invoke(applicationProperties);
                return validateProperty(fullPropertyName, value);
            } else {
                logger.warn("No getter method found for property: {}", propertyName);
                return false;
            }
        } catch (Exception e) {
            logger.error("Failed to validate property by name: {}", propertyName, e);
            return false;
        }
    }
    
    /**
     * Clears all validation rules
     */
    public void clearValidationRules() {
        logger.debug("Clearing all validation rules");
        validationRules.clear();
    }
    
    // TODO: Add support for validating nested properties
    // TODO: Add support for custom validation annotations on properties
    // FIXME: Consider using bean validation (JSR-380) instead of custom validation
}