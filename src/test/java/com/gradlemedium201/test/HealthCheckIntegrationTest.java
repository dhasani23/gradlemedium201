package com.gradlemedium201.test;

import com.gradlemedium201.health.ApplicationHealthIndicator;
import com.gradlemedium201.health.DatabaseHealthIndicator;
import com.gradlemedium201.health.ModuleHealthIndicator;
import com.gradlemedium201.integration.ModuleIntegrationService;

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for health check endpoints and indicators.
 * These tests verify that the health check mechanisms are correctly configured
 * and respond as expected for all system components.
 */
public class HealthCheckIntegrationTest extends IntegrationTestBase {

    /**
     * Health check endpoint URL
     */
    private String healthEndpoint;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ApplicationHealthIndicator applicationHealthIndicator;

    @Autowired
    private DatabaseHealthIndicator databaseHealthIndicator;

    @Autowired
    private ModuleHealthIndicator moduleHealthIndicator;

    @MockBean
    private ModuleIntegrationService moduleIntegrationService;

    /**
     * Set up test data and mock configurations before each test.
     */
    @Override
    @Before
    public void setUp() {
        super.setUp();
        
        // Initialize health check endpoint URL
        healthEndpoint = environment.getProperty("management.endpoints.web.base-path", "/actuator") 
                       + environment.getProperty("management.endpoints.web.path-mapping.health", "/health");
        
        // Set up mock data for module integration service
        Map<String, Boolean> moduleStatuses = new HashMap<>();
        moduleStatuses.put("core", true);
        moduleStatuses.put("business-logic", true);
        moduleStatuses.put("data-model", true);
        moduleStatuses.put("web-services", true);
        
        when(moduleIntegrationService.getModuleStatuses()).thenReturn(moduleStatuses);
        when(moduleIntegrationService.getModuleCount()).thenReturn(4);
        when(moduleIntegrationService.getActiveModuleCount()).thenReturn(4);
        
        // Register test modules for health checking
        moduleHealthIndicator.setModuleServices(Arrays.asList("core", "business-logic", "data-model", "web-services"));
        moduleHealthIndicator.clearHealthCache();
    }

    /**
     * Tests the application health indicator.
     * Verifies that the application health indicator correctly reports the
     * overall status of the application and includes expected metrics.
     */
    @Test
    public void testApplicationHealth() {
        // Test direct health indicator
        Health health = applicationHealthIndicator.health();
        
        // Verify health status is UP
        assertEquals(Status.UP, health.getStatus());
        
        // Verify health details contain expected metrics
        Map<String, Object> details = health.getDetails();
        assertNotNull("Health details should not be null", details);
        assertTrue("Should contain heap usage metrics", details.containsKey("heap.used"));
        assertTrue("Should contain uptime metrics", details.containsKey("uptime.ms"));
        assertTrue("Should contain thread count", details.containsKey("threads.count"));
        
        // Test via REST endpoint
        ResponseEntity<Map> response = restTemplate.getForEntity(healthEndpoint + "/application", Map.class);
        
        // Verify HTTP status is 200 OK
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        // Verify response body contains expected data
        Map<String, Object> responseBody = response.getBody();
        assertNotNull("Response body should not be null", responseBody);
        assertEquals("Status should be UP", "UP", responseBody.get("status"));
        
        // FIXME: Add more specific assertions for response body content once API schema is stabilized
    }

    /**
     * Tests the database health indicator.
     * Verifies that the database health indicator correctly reports the
     * status of the database connection and includes expected metrics.
     */
    @Test
    public void testDatabaseHealth() {
        // Test direct health indicator
        Health health = databaseHealthIndicator.health();
        
        // Verify health status
        // Note: This could be UP or DOWN depending on the actual database connection
        // For integration tests, we expect it to be UP as the database should be available
        assertEquals("Database should be available in integration test environment", 
                    Status.UP, health.getStatus());
        
        // Verify health details contain expected metrics when database is up
        if (Status.UP.equals(health.getStatus())) {
            Map<String, Object> details = health.getDetails();
            assertNotNull("Health details should not be null", details);
            assertTrue("Should contain database product info", details.containsKey("database"));
            assertTrue("Should contain database version info", details.containsKey("version"));
            assertTrue("Should contain driver info", details.containsKey("driver"));
            
            // Database should be active
            assertEquals("Database should be active", true, details.get("active"));
        }
        
        // Test via REST endpoint
        ResponseEntity<Map> response = restTemplate.getForEntity(healthEndpoint + "/db", Map.class);
        
        // Verify response code and basic structure
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        Map<String, Object> responseBody = response.getBody();
        assertNotNull("Response body should not be null", responseBody);
        
        // TODO: Add more specific assertions for database health metrics
    }

    /**
     * Tests the module health indicators.
     * Verifies that each module's health indicator correctly reports its
     * status and that the aggregated module health status is calculated properly.
     */
    @Test
    public void testModuleHealth() {
        // Test direct health indicator
        Health health = moduleHealthIndicator.health();
        
        // Verify health status is UP (since all modules are mocked as healthy)
        assertEquals(Status.UP, health.getStatus());
        
        // Verify all registered modules are included in the health check
        Map<String, Object> details = health.getDetails();
        assertNotNull("Health details should not be null", details);
        
        // Verify specific modules
        assertEquals("core module should be UP", "UP", details.get("core"));
        assertEquals("business-logic module should be UP", "UP", details.get("business-logic"));
        assertEquals("data-model module should be UP", "UP", details.get("data-model"));
        assertEquals("web-services module should be UP", "UP", details.get("web-services"));
        
        // Test with one module reporting as unhealthy
        moduleHealthIndicator.registerModule("unhealthy-module");
        health = moduleHealthIndicator.health();
        
        // Verify health status is DOWN when any module is unhealthy
        assertEquals(Status.DOWN, health.getStatus());
        
        // Test via REST endpoint
        ResponseEntity<Map> response = restTemplate.getForEntity(healthEndpoint + "/modules", Map.class);
        
        // Verify HTTP status is 200 OK (note: Spring Boot returns 200 OK even for DOWN status by default)
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        // Verify response body
        Map<String, Object> responseBody = response.getBody();
        assertNotNull("Response body should not be null", responseBody);
        assertEquals("Status should be DOWN due to unhealthy module", "DOWN", responseBody.get("status"));
        
        // Clean up - unregister the unhealthy module for subsequent tests
        moduleHealthIndicator.unregisterModule("unhealthy-module");
    }
}