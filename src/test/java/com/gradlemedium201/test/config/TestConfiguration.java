package com.gradlemedium201.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Test-specific configuration for integration tests.
 * This class provides configuration beans and settings specific to the testing environment.
 * It includes configuration for test data sources, transaction managers, and environment settings.
 */
@Configuration
@Profile("test")
public class TestConfiguration {

    /**
     * List of active test profiles.
     * These profiles determine which test configurations are active during test execution.
     */
    private List<String> testProfiles;
    
    /**
     * Test-specific properties.
     * Contains configuration properties used specifically during test execution.
     */
    private Properties testProperties;
    
    /**
     * Constructor that initializes test profiles and properties.
     */
    public TestConfiguration() {
        this.testProfiles = new ArrayList<>();
        // Default test profiles
        testProfiles.add("test");
        testProfiles.add("h2");
        
        this.testProperties = new Properties();
        // Default test properties
        testProperties.setProperty("test.timeout", "30000");
        testProperties.setProperty("test.data.load", "true");
        testProperties.setProperty("test.cleanup.auto", "true");
    }
    
    /**
     * Creates an in-memory datasource for testing.
     * This datasource is used for test execution instead of the production database.
     * 
     * @return A configured in-memory H2 datasource for testing
     */
    @Bean
    public DataSource testDataSource() {
        // Create an embedded in-memory database for testing purposes
        return new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .setName("test_db")
                .addScript("classpath:schema-test.sql")
                .addScript("classpath:data-test.sql")
                .build();
    }
    
    /**
     * Creates a transaction manager for test transactions.
     * This ensures proper transaction management during test execution.
     * 
     * @return A configured transaction manager for tests
     */
    @Bean
    public PlatformTransactionManager testTransactionManager() {
        // Create a transaction manager using the test datasource
        return new DataSourceTransactionManager(testDataSource());
    }
    
    /**
     * Configures test environment settings.
     * Sets up any necessary environment-specific configurations for tests.
     * 
     * TODO: Add support for custom test environment initialization
     */
    public void configureTestEnvironment() {
        // Set system properties for testing
        System.setProperty("spring.profiles.active", String.join(",", testProfiles));
        
        // Configure test properties
        for (String propertyName : testProperties.stringPropertyNames()) {
            System.setProperty(propertyName, testProperties.getProperty(propertyName));
        }
        
        // FIXME: There's a potential issue with test cleanup not being executed in some edge cases
        // when the test process terminates abnormally. Add a shutdown hook to ensure cleanup.
        
        // Initialize additional test settings
        initializeTestLogging();
        disableCertainFeaturesForTesting();
    }
    
    /**
     * Initializes test-specific logging configuration.
     */
    private void initializeTestLogging() {
        // Set test-specific logging levels
        System.setProperty("logging.level.root", "WARN");
        System.setProperty("logging.level.com.gradlemedium201", "DEBUG");
        System.setProperty("logging.level.org.hibernate.SQL", "DEBUG");
    }
    
    /**
     * Disables certain features that should not be active during testing.
     */
    private void disableCertainFeaturesForTesting() {
        // Disable scheduled tasks
        System.setProperty("test.tasks.scheduled.enabled", "false");
        
        // Disable external service calls
        System.setProperty("test.external.services.enabled", "false");
        
        // Disable email sending
        System.setProperty("test.email.sending.enabled", "false");
    }
}