package com.gradlemedium201.test;

import com.gradlemedium201.test.mock.MockDataService;
import com.gradlemedium201.test.util.TestDataBuilder;

import org.junit.After;
import org.junit.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Base class for integration tests providing common test infrastructure.
 * This class serves as a foundation for all integration tests in the application,
 * providing shared functionality such as test data generation, mock services,
 * and common test environment setup/teardown.
 *
 * @author gradlemedium201
 */
@SpringBootTest
@ActiveProfiles("test")
public abstract class IntegrationTestBase {

    private static final Logger LOGGER = LoggerFactory.getLogger(IntegrationTestBase.class);
    
    /**
     * Builder for creating test data
     */
    @Autowired
    protected TestDataBuilder testDataBuilder;
    
    /**
     * Service for providing mock data
     */
    @Autowired
    protected MockDataService mockDataService;
    
    @Autowired
    protected Environment environment;
    
    @Autowired
    protected ApplicationContext applicationContext;
    
    private Properties testProperties;
    
    /**
     * Sets up test environment before each test.
     * This method is called before each test method to prepare the test environment.
     */
    @Before
    public void setUp() {
        LOGGER.info("Setting up test environment");
        
        // Initialize test properties
        testProperties = new Properties();
        
        try {
            loadTestConfiguration();
        } catch (Exception e) {
            LOGGER.error("Failed to load test configuration", e);
            throw new RuntimeException("Test setup failed", e);
        }
        
        // Clear any previously cached mock data
        mockDataService.clearMockData();
        
        // Initialize any other test resources here
        
        LOGGER.info("Test environment setup complete");
    }
    
    /**
     * Cleans up test environment after each test.
     * This method is called after each test method to clean up resources.
     */
    @After
    public void tearDown() {
        LOGGER.info("Tearing down test environment");
        
        // Clean up any resources that need explicit cleanup
        testProperties.clear();
        
        // Additional cleanup logic can be added here
        
        LOGGER.info("Test environment teardown complete");
    }
    
    /**
     * Creates test application context.
     * This method can be used to create a custom application context for specific test scenarios.
     *
     * @return the application context for testing
     */
    protected ApplicationContext createTestContext() {
        LOGGER.debug("Creating test application context");
        
        // This is a simplified implementation. In a real application,
        // you might create a custom application context with specific configurations.
        
        // FIXME: Implement proper test context creation with custom configurations
        
        return applicationContext;
    }
    
    /**
     * Loads test-specific configuration.
     * This method loads properties from test.properties file.
     */
    protected void loadTestConfiguration() {
        LOGGER.debug("Loading test configuration");
        
        try {
            ClassPathResource resource = new ClassPathResource("test.properties");
            if (resource.exists()) {
                try (InputStream is = resource.getInputStream()) {
                    testProperties.load(is);
                    LOGGER.debug("Loaded {} test properties", testProperties.size());
                }
            } else {
                LOGGER.warn("test.properties file not found. Using default test configuration.");
                // TODO: Set default test properties here
            }
        } catch (IOException e) {
            LOGGER.error("Error loading test configuration", e);
            throw new RuntimeException("Failed to load test configuration", e);
        }
    }
    
    /**
     * Get a test property value
     * 
     * @param key property key
     * @return property value or null if not found
     */
    protected String getTestProperty(String key) {
        return testProperties.getProperty(key);
    }
    
    /**
     * Get a test property value with default
     * 
     * @param key property key
     * @param defaultValue default value if property not found
     * @return property value or default if not found
     */
    protected String getTestProperty(String key, String defaultValue) {
        return testProperties.getProperty(key, defaultValue);
    }
    
    /**
     * Configuration class that provides test components
     */
    @Configuration
    public static class TestBaseConfiguration {
        
        @Bean
        public TestDataBuilder testDataBuilder() {
            return new TestDataBuilder();
        }
        
        @Bean
        public MockDataService mockDataService() {
            return new MockDataService();
        }
    }
}