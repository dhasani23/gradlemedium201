package com.gradlemedium201.configuration.validation;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.validation.Validation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import org.springframework.validation.beanvalidation.OptionalValidatorFactoryBean;

/**
 * ValidationConfiguration class for bean validation, custom validators, and validation groups.
 * 
 * This configuration class sets up:
 * - Bean validation using JSR-380 (Bean Validation 2.0)
 * - Method validation through AOP
 * - Custom validation constraints
 * - Validation groups for different validation scenarios
 */
@Configuration
public class ValidationConfiguration {

    /**
     * Bean validator instance
     */
    private Validator validator;
    
    /**
     * List of validation groups to be used in the application
     */
    private List<Class<?>> validationGroups;
    
    /**
     * Default constructor initializing validation groups
     */
    public ValidationConfiguration() {
        this.validationGroups = new ArrayList<>();
        // TODO: Add default validation groups when they are defined
    }

    /**
     * Creates and configures the bean validator.
     * 
     * @return A configured Validator instance
     */
    @Bean
    public Validator validator() {
        LocalValidatorFactoryBean validatorFactoryBean = new LocalValidatorFactoryBean();
        
        // Use the default validator factory for bean validation
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        
        // Configure message interpolation for validation messages
        validatorFactoryBean.afterPropertiesSet();
        
        // FIXME: Consider custom MessageInterpolator for more complex message resolution
        
        return validatorFactoryBean.getValidator();
    }

    /**
     * Creates a method validation post processor for validating method parameters and return values.
     * This enables validation annotations on method parameters using JSR-380 annotations.
     * 
     * @return A configured MethodValidationPostProcessor
     */
    @Bean
    public MethodValidationPostProcessor methodValidationPostProcessor() {
        MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
        processor.setValidator(validator());
        
        // Configure proxy target class for method validation
        processor.setProxyTargetClass(true);
        
        return processor;
    }
    
    /**
     * Configures custom validation constraints specific to the application.
     * This method registers any custom validators and validation constraints.
     */
    public void configureCustomValidators() {
        // TODO: Register custom validators when they are implemented
        
        // Example of how to register a custom constraint validator:
        // ValidatorFactory validatorFactory = Validation.byDefaultProvider()
        //     .configure()
        //     .constraintValidatorFactory(new CustomConstraintValidatorFactory())
        //     .buildValidatorFactory();
        
        // FIXME: Need to integrate with Spring's validation infrastructure properly
    }
    
    /**
     * Adds a validation group to the list of available validation groups.
     * Validation groups allow for contextual validation of beans.
     * 
     * @param validationGroup The validation group class to add
     */
    public void addValidationGroup(Class<?> validationGroup) {
        if (validationGroup != null && !validationGroups.contains(validationGroup)) {
            validationGroups.add(validationGroup);
        }
    }
    
    /**
     * Gets the list of registered validation groups.
     * 
     * @return List of validation group classes
     */
    public List<Class<?>> getValidationGroups() {
        return new ArrayList<>(validationGroups);
    }
    
    /**
     * Optional validator bean that can handle null inputs gracefully.
     * Useful for validation scenarios where the input might be null.
     * 
     * @return An OptionalValidatorFactoryBean instance
     */
    @Bean
    public OptionalValidatorFactoryBean optionalValidator() {
        OptionalValidatorFactoryBean validatorFactoryBean = new OptionalValidatorFactoryBean();
        validatorFactoryBean.afterPropertiesSet();
        return validatorFactoryBean;
    }
}