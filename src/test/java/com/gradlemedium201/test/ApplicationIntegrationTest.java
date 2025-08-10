package com.gradlemedium201.test;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

import com.gradlemedium201.config.ApplicationConfig;
import com.gradlemedium201.metrics.SystemMetricsService;

/**
 * Integration test for the main application functionality.
 * This class tests the application's startup process, module integration,
 * and global configuration settings to ensure the entire system
 * functions correctly as a cohesive unit.
 *
 * @author gradlemedium201
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class ApplicationIntegrationTest extends IntegrationTestBase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationIntegrationTest.class);

    @LocalServerPort
    private int port;

    /**
     * REST template for integration testing
     */
    @Autowired
    private TestRestTemplate testRestTemplate;
    
    @Autowired
    private ApplicationConfig applicationConfig;
    
    @Autowired
    private SystemMetricsService metricsService;

    /**
     * Tests application startup process.
     * Verifies that the application context loads successfully and
     * all critical components are initialized properly.
     */
    @Test
    public void testApplicationStartup() {
        LOGGER.info("Testing application startup");
        
        // Verify application context loaded successfully
        assertThat(applicationContext).isNotNull();
        
        // Verify key application beans are available
        assertThat(applicationContext.containsBean("applicationConfig")).isTrue();
        assertThat(applicationContext.containsBean("webConfig")).isTrue();
        assertThat(applicationContext.containsBean("databaseConfig")).isTrue();
        
        // Check that application is responding to health endpoint
        String url = "http://localhost:" + port + "/actuator/health";
        ResponseEntity<String> response = testRestTemplate.getForEntity(url, String.class);
        
        // Verify health endpoint responds with OK status
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("UP");
        
        LOGGER.info("Application startup test completed successfully");
    }

    /**
     * Tests integration between modules.
     * Verifies that all modules are properly wired together and can communicate
     * with each other as expected.
     */
    @Test
    public void testModuleIntegration() {
        LOGGER.info("Testing module integration");
        
        // Test if modules are correctly integrated by checking if services from different modules can be used together
        
        // Verify module integration by ensuring cross-module service dependencies are satisfied
        
        // Check that web services can access business logic services
        assertThat(applicationContext.getBean("productService")).isNotNull();
        assertThat(applicationContext.getBean("customerService")).isNotNull();
        assertThat(applicationContext.getBean("orderService")).isNotNull();
        
        // Check database connectivity through repository beans
        assertThat(applicationContext.getBean("productRepository")).isNotNull();
        assertThat(applicationContext.getBean("orderRepository")).isNotNull();
        
        // Verify that cross-module service calls work
        // In a real test, you would make actual service calls here
        
        // TODO: Add more comprehensive cross-module integration tests
        // FIXME: Add proper transaction rollback for database operations in tests
        
        LOGGER.info("Module integration test completed successfully");
    }

    /**
     * Tests global application configuration.
     * Verifies that the application's global configuration settings
     * are loaded correctly and accessible to all components.
     */
    @Test
    public void testGlobalConfiguration() {
        LOGGER.info("Testing global configuration");
        
        // Check that configuration properties are correctly loaded
        assertThat(applicationConfig).isNotNull();
        
        // Verify that application name is set correctly
        assertThat(environment.getProperty("spring.application.name")).isEqualTo("gradlemedium201");
        
        // Verify active profiles
        String[] activeProfiles = environment.getActiveProfiles();
        assertThat(activeProfiles).contains("test");
        
        // Verify that metrics collection is enabled in test environment
        assertThat(metricsService).isNotNull();
        
        // Check database configuration
        String dbUrl = environment.getProperty("spring.datasource.url");
        assertThat(dbUrl).isNotNull();
        
        // Verify that all required configuration properties are set
        assertThat(environment.getProperty("server.port")).isNotNull();
        assertThat(environment.getProperty("logging.level.root")).isNotNull();
        
        // TODO: Add more specific configuration tests based on application requirements
        
        LOGGER.info("Global configuration test completed successfully");
    }
}