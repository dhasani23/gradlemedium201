package com.gradlemedium201.webservices.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom validation annotation for domain-specific validation rules.
 * This annotation can be used on fields, methods, or classes that require
 * specific validation logic beyond standard bean validation.
 *
 * Usage example:
 * {@code @CustomValidationAnnotation(message = "Custom error message")}
 *
 * @see CustomValidationValidator
 */
@Documented
@Constraint(validatedBy = CustomValidationValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface CustomValidationAnnotation {

    /**
     * Returns the default error message to be used when validation fails.
     * This message can be localized by adding message keys in validation message bundles.
     *
     * @return the default validation error message
     */
    String message() default "Value does not meet custom validation requirements";

    /**
     * Returns the validation groups this constraint belongs to.
     * This allows for defining different validation steps or levels.
     *
     * @return the validation groups
     */
    Class<?>[] groups() default {};

    /**
     * Returns payload type that can be attached to a constraint declaration.
     * Payloads are typically used by validation clients to associate
     * metadata with a constraint.
     *
     * @return the payload associated with the constraint
     */
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Defines several {@code @CustomValidationAnnotation} annotations on the same element.
     */
    @Target({ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        CustomValidationAnnotation[] value();
    }
}