package com.gradlemedium201.validation;

/**
 * Interface defining a validation rule that can be applied
 * to validate application state or configuration objects.
 */
public interface ValidationRule {

    /**
     * Severity levels for validation failures
     */
    enum Severity {
        INFO,       // Informational validation issues that don't affect functionality
        WARNING,    // Issues that might affect functionality but are not critical
        ERROR,      // Critical issues that will affect functionality
        FATAL       // Fatal issues that prevent the application from operating correctly
    }

    /**
     * Gets the name of the validation rule.
     * The name should be unique and descriptive.
     *
     * @return the name of this validation rule
     */
    String getName();

    /**
     * Gets a human-readable description of the validation rule.
     *
     * @return the description of this validation rule
     */
    String getDescription();

    /**
     * Gets the severity level of this validation rule.
     *
     * @return the severity level
     */
    Severity getSeverity();

    /**
     * Validates the provided object against this rule.
     * If the object is null, the rule should validate the application state.
     *
     * @param object the object to validate, or null to validate application state
     * @return true if the validation passes, false otherwise
     */
    boolean validate(Object object);

    /**
     * Determines if this rule is applicable to the given object type.
     * This allows rules to be selectively applied based on the object type.
     *
     * @param object the object to check
     * @return true if this rule can validate the given object, false otherwise
     */
    boolean isApplicable(Object object);
}