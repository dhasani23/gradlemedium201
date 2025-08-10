package com.gradlemedium201.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Component for validating application state and configuration.
 * This class provides mechanisms to validate the overall application state
 * and specific configuration objects against defined validation rules.
 */
@Component
public class ApplicationValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(ApplicationValidator.class);
    
    /**
     * List of validation rules to apply during validation processes
     */
    private final List<ValidationRule> validationRules;
    
    /**
     * Map storing results of validation checks with rule names as keys and validation results as values
     */
    private final Map<String, Boolean> validationResults;
    
    /**
     * Constructs an ApplicationValidator with an empty list of validation rules.
     */
    public ApplicationValidator() {
        this.validationRules = new ArrayList<>();
        this.validationResults = new HashMap<>();
    }
    
    /**
     * Validates the overall application state by applying all registered validation rules.
     * The results are stored in the validationResults map.
     *
     * @return true if all validation rules pass, false otherwise
     */
    public boolean validateApplication() {
        logger.info("Starting application state validation with {} rules", validationRules.size());
        
        if (validationRules.isEmpty()) {
            logger.warn("No validation rules defined, validation will always succeed");
            return true;
        }
        
        validationResults.clear();
        
        // Apply each validation rule
        for (ValidationRule rule : validationRules) {
            try {
                boolean result = rule.validate(null);
                validationResults.put(rule.getName(), result);
                
                if (!result) {
                    logger.warn("Validation rule '{}' failed", rule.getName());
                }
            } catch (Exception e) {
                logger.error("Error executing validation rule '{}'", rule.getName(), e);
                validationResults.put(rule.getName(), false);
            }
        }
        
        // All validations need to be successful
        boolean overallResult = !validationResults.containsValue(false);
        logger.info("Application validation complete. Overall result: {}", overallResult);
        
        return overallResult;
    }
    
    /**
     * Validates a specific configuration object against all applicable validation rules.
     *
     * @param configObject the configuration object to validate
     * @return true if all applicable validation rules pass, false otherwise
     */
    public boolean validateConfiguration(Object configObject) {
        if (configObject == null) {
            logger.warn("Cannot validate null configuration object");
            return false;
        }
        
        logger.info("Validating configuration object of type: {}", configObject.getClass().getName());
        
        validationResults.clear();
        
        // Apply each validation rule that's applicable to the configuration object
        for (ValidationRule rule : validationRules) {
            if (rule.isApplicable(configObject)) {
                try {
                    boolean result = rule.validate(configObject);
                    validationResults.put(rule.getName(), result);
                    
                    if (!result) {
                        logger.warn("Configuration validation rule '{}' failed for object type: {}", 
                                rule.getName(), configObject.getClass().getSimpleName());
                    }
                } catch (Exception e) {
                    logger.error("Error executing validation rule '{}' on configuration object", 
                            rule.getName(), e);
                    validationResults.put(rule.getName(), false);
                }
            }
        }
        
        // All validations need to be successful
        boolean overallResult = !validationResults.containsValue(false);
        logger.info("Configuration validation complete for object type: {}. Overall result: {}", 
                configObject.getClass().getSimpleName(), overallResult);
        
        return overallResult;
    }
    
    /**
     * Returns a detailed validation report including all validation results and additional
     * information about failed validations.
     *
     * @return a map containing validation results and details
     */
    public Map<String, Object> getValidationReport() {
        Map<String, Object> report = new HashMap<>();
        
        // Overall status
        boolean overall = !validationResults.containsValue(false);
        report.put("overallStatus", overall);
        report.put("rulesExecuted", validationResults.size());
        report.put("timestamp", System.currentTimeMillis());
        
        // Add individual results
        report.put("results", validationResults);
        
        // Add details for failed validations
        List<Map<String, String>> failedDetails = validationResults.entrySet().stream()
            .filter(entry -> !entry.getValue()) // only failed validations
            .map(entry -> {
                Map<String, String> detail = new HashMap<>();
                ValidationRule rule = findRuleByName(entry.getKey());
                
                detail.put("ruleName", entry.getKey());
                detail.put("description", rule != null ? rule.getDescription() : "Unknown rule");
                detail.put("severity", rule != null ? rule.getSeverity().name() : "UNKNOWN");
                
                return detail;
            })
            .collect(Collectors.toList());
        
        report.put("failures", failedDetails);
        
        return report;
    }
    
    /**
     * Adds a new validation rule to the validator.
     *
     * @param rule the validation rule to add
     */
    public void addValidationRule(ValidationRule rule) {
        if (rule == null) {
            logger.warn("Attempted to add null validation rule");
            return;
        }
        
        // Check for duplicate rule names
        if (validationRules.stream().anyMatch(r -> r.getName().equals(rule.getName()))) {
            logger.warn("Validation rule with name '{}' already exists. Skipping.", rule.getName());
            return;
        }
        
        logger.info("Adding validation rule: {}", rule.getName());
        validationRules.add(rule);
    }
    
    /**
     * Returns the current list of validation rules.
     *
     * @return the list of validation rules
     */
    public List<ValidationRule> getValidationRules() {
        return new ArrayList<>(validationRules);
    }
    
    /**
     * Returns the current validation results.
     *
     * @return the map of validation results
     */
    public Map<String, Boolean> getValidationResults() {
        return new HashMap<>(validationResults);
    }
    
    /**
     * Finds a validation rule by name.
     * 
     * @param name the name of the rule to find
     * @return the ValidationRule or null if not found
     */
    private ValidationRule findRuleByName(String name) {
        if (name == null) {
            return null;
        }
        
        return validationRules.stream()
            .filter(rule -> name.equals(rule.getName()))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Clears all validation rules.
     * This is primarily useful for testing or resetting the validator.
     */
    public void clearValidationRules() {
        validationRules.clear();
        validationResults.clear();
        logger.info("All validation rules cleared");
    }
}