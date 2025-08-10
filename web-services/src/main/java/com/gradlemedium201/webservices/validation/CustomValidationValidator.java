package com.gradlemedium201.webservices.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * Validator implementation for the {@link CustomValidationAnnotation}.
 * This class contains the business logic to validate objects annotated
 * with the CustomValidationAnnotation.
 */
public class CustomValidationValidator implements ConstraintValidator<CustomValidationAnnotation, Object> {

    @Override
    public void initialize(CustomValidationAnnotation constraintAnnotation) {
        // Initialization logic if needed
        // This method is called when the validator instance is created
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            // Depending on your requirements, null values may be considered valid
            // and handled by @NotNull annotation instead
            return true;
        }
        
        // TODO: Implement domain-specific validation logic based on object type
        // Different validation strategies may be needed depending on the value's type
        
        if (value instanceof String) {
            return validateString((String) value, context);
        } else if (value instanceof Number) {
            return validateNumber((Number) value, context);
        } else {
            // FIXME: Add validation logic for other types or complex objects
            // For now, default to true for unsupported types
            return true;
        }
    }
    
    /**
     * Validates string values according to domain-specific rules.
     * 
     * @param value the string to validate
     * @param context validation context for custom error messages
     * @return true if valid, false otherwise
     */
    private boolean validateString(String value, ConstraintValidatorContext context) {
        // Example validation logic for strings
        // This should be customized based on actual requirements
        
        // Check if string contains only allowed characters
        if (!value.matches("[A-Za-z0-9\\s\\-_]+")) {
            customMessageForViolation(context, "Value contains invalid characters");
            return false;
        }
        
        return true;
    }
    
    /**
     * Validates numeric values according to domain-specific rules.
     * 
     * @param value the number to validate
     * @param context validation context for custom error messages
     * @return true if valid, false otherwise
     */
    private boolean validateNumber(Number value, ConstraintValidatorContext context) {
        // Example validation logic for numbers
        // This should be customized based on actual requirements
        
        double numericValue = value.doubleValue();
        
        // Example: Check if the number is within an allowed range
        if (numericValue < 0 || numericValue > 1000) {
            customMessageForViolation(context, "Value must be between 0 and 1000");
            return false;
        }
        
        return true;
    }
    
    /**
     * Helper method to create custom violation messages.
     * 
     * @param context the validator context
     * @param message the custom error message
     */
    private void customMessageForViolation(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
               .addConstraintViolation();
    }
}