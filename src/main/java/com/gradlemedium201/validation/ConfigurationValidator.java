package com.gradlemedium201.validation;

import com.gradlemedium201.configuration.properties.DatabaseProperties;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Component for validating application configuration settings.
 * This class provides validation functionality for various configuration properties
 * including required property checking and database configuration validation.
 */
public class ConfigurationValidator {

    /**
     * Set of required configuration properties that must be present
     */
    private final Set<String> requiredProperties;

    /**
     * Map of validators for specific properties
     * Each validator is a predicate that returns true if the property is valid
     */
    private final Map<String, Predicate<Object>> propertyValidators;

    /**
     * Default constructor initializing required properties and validators
     */
    public ConfigurationValidator() {
        this.requiredProperties = new HashSet<>();
        this.propertyValidators = new HashMap<>();
        initializeDefaultValidators();
    }

    /**
     * Constructor with custom required properties
     * 
     * @param requiredProperties set of property names that are required
     */
    public ConfigurationValidator(Set<String> requiredProperties) {
        this.requiredProperties = new HashSet<>(requiredProperties);
        this.propertyValidators = new HashMap<>();
        initializeDefaultValidators();
    }

    /**
     * Initialize default validators for common properties
     */
    private void initializeDefaultValidators() {
        // Add common validators
        propertyValidators.put("app.name", value -> value != null && !((String) value).isEmpty());
        propertyValidators.put("app.version", value -> value != null && !((String) value).isEmpty());
        
        // Add numeric validators
        propertyValidators.put("server.port", value -> {
            try {
                int port = Integer.parseInt(value.toString());
                return port > 0 && port <= 65535;
            } catch (NumberFormatException e) {
                return false;
            }
        });
        
        // Add boolean validators
        propertyValidators.put("app.debug", value -> {
            if (value instanceof Boolean) {
                return true;
            } else if (value instanceof String) {
                String strValue = ((String) value).toLowerCase();
                return strValue.equals("true") || strValue.equals("false");
            }
            return false;
        });
    }

    /**
     * Validates configuration properties
     *
     * @param properties the properties to validate
     * @return true if all required properties are present and valid, false otherwise
     */
    public boolean validateProperties(Properties properties) {
        if (properties == null) {
            return false;
        }
        
        // First check if all required properties are present
        List<String> missing = getMissingProperties(properties);
        if (!missing.isEmpty()) {
            // TODO: Add logging for missing properties
            return false;
        }
        
        // Then validate all properties with specific validators
        for (Map.Entry<String, Predicate<Object>> entry : propertyValidators.entrySet()) {
            String key = entry.getKey();
            if (properties.containsKey(key)) {
                Object value = properties.get(key);
                if (!entry.getValue().test(value)) {
                    // FIXME: Consider throwing specific validation exceptions instead of returning false
                    return false;
                }
            }
        }
        
        return true;
    }

    /**
     * Validates database configuration
     *
     * @param dbConfig the database properties to validate
     * @return true if the database configuration is valid, false otherwise
     */
    public boolean validateDatabaseConfig(DatabaseProperties dbConfig) {
        if (dbConfig == null) {
            return false;
        }
        
        // Check required database properties
        if (dbConfig.getUrl() == null || dbConfig.getUrl().trim().isEmpty()) {
            return false;
        }
        
        if (dbConfig.getUsername() == null || dbConfig.getUsername().trim().isEmpty()) {
            return false;
        }
        
        // Validate URL format
        String url = dbConfig.getUrl();
        if (!url.startsWith("jdbc:")) {
            // Invalid database URL format
            return false;
        }
        
        // Check connection pool configuration
        if (dbConfig.getMaxPoolSize() < dbConfig.getMinPoolSize()) {
            // Invalid pool configuration
            return false;
        }
        
        // Delegate to the DatabaseProperties' own validation if available
        try {
            return dbConfig.validateConnectionProperties();
        } catch (UnsupportedOperationException e) {
            // If the method is not implemented, continue with our validation
        }
        
        return true;
    }

    /**
     * Returns list of missing required properties
     *
     * @param properties the properties to check
     * @return list of property names that are required but missing
     */
    public List<String> getMissingProperties(Properties properties) {
        if (properties == null) {
            return new ArrayList<>(requiredProperties);
        }
        
        return requiredProperties.stream()
                .filter(propName -> !properties.containsKey(propName))
                .collect(Collectors.toList());
    }
    
    /**
     * Adds a required property
     *
     * @param propertyName the name of the required property
     */
    public void addRequiredProperty(String propertyName) {
        requiredProperties.add(propertyName);
    }
    
    /**
     * Adds a custom validator for a specific property
     *
     * @param propertyName the name of the property
     * @param validator    the predicate to validate the property value
     */
    public void addPropertyValidator(String propertyName, Predicate<Object> validator) {
        propertyValidators.put(propertyName, validator);
    }
    
    /**
     * Gets the set of required properties
     *
     * @return unmodifiable set of required property names
     */
    public Set<String> getRequiredProperties() {
        return Collections.unmodifiableSet(requiredProperties);
    }
    
    /**
     * Gets the map of property validators
     *
     * @return unmodifiable map of property validators
     */
    public Map<String, Predicate<Object>> getPropertyValidators() {
        return Collections.unmodifiableMap(propertyValidators);
    }
}