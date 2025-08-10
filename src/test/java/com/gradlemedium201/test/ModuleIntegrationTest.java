package com.gradlemedium201.test;

import com.gradlemedium201.integration.ModuleIntegrationService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Integration test for module interaction and communication.
 * Tests the integration between various modules of the application,
 * their registration process, communication, and lifecycle management.
 */
public class ModuleIntegrationTest extends IntegrationTestBase {

    /**
     * Service for testing module integration
     */
    @Autowired
    private ModuleIntegrationService moduleIntegrationService;

    // Test module components
    private TestModule module1;
    private TestModule module2;
    private TestModule module3;
    
    private static final String MODULE_1_NAME = "testModule1";
    private static final String MODULE_2_NAME = "testModule2";
    private static final String MODULE_3_NAME = "testModule3";

    @Before
    @Override
    public void setUp() {
        super.setUp();
        
        // Initialize test modules
        module1 = new TestModule(MODULE_1_NAME);
        module2 = new TestModule(MODULE_2_NAME);
        module3 = new TestModule(MODULE_3_NAME);
        
        // Clear any previous registrations
        moduleIntegrationService = new ModuleIntegrationService();
    }

    /**
     * Tests module registration process.
     * Verifies that modules can be registered with the integration service
     * and that their registration status is properly tracked.
     */
    @Test
    public void testModuleRegistration() {
        // Register modules
        moduleIntegrationService.registerModule(MODULE_1_NAME, module1);
        moduleIntegrationService.registerModule(MODULE_2_NAME, module2);
        
        // Verify module count
        assertEquals("Should have 2 registered modules", 2, moduleIntegrationService.getRegisteredModuleCount());
        
        // Verify initial integration status (should be false before initialization)
        assertFalse("Module should not be integrated before initialization", 
                moduleIntegrationService.checkModuleIntegration(MODULE_1_NAME));
        assertFalse("Module should not be integrated before initialization", 
                moduleIntegrationService.checkModuleIntegration(MODULE_2_NAME));
        
        // Test registration with null module name
        try {
            moduleIntegrationService.registerModule(null, module3);
            fail("Should throw IllegalArgumentException for null module name");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
        
        // Test registration with null module instance
        try {
            moduleIntegrationService.registerModule("nullModule", null);
            fail("Should throw IllegalArgumentException for null module instance");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    /**
     * Tests communication between modules.
     * Verifies that modules can communicate with each other through
     * the module integration service.
     */
    @Test
    public void testModuleCommunication() {
        // Register and initialize modules
        moduleIntegrationService.registerModule(MODULE_1_NAME, module1);
        moduleIntegrationService.registerModule(MODULE_2_NAME, module2);
        
        // Initialize modules
        boolean initializationResult = moduleIntegrationService.initializeModules();
        assertTrue("Module initialization should succeed", initializationResult);
        
        // Verify integration status
        assertTrue("Module should be integrated after initialization", 
                moduleIntegrationService.checkModuleIntegration(MODULE_1_NAME));
        assertTrue("Module should be integrated after initialization", 
                moduleIntegrationService.checkModuleIntegration(MODULE_2_NAME));
        
        // Get integration report
        Map<String, Object> report = moduleIntegrationService.getIntegrationReport();
        
        // Verify report contents
        assertNotNull("Integration report should not be null", report);
        assertEquals("Report should contain 2 modules", 2, report.size());
        
        // Check module1 in report
        @SuppressWarnings("unchecked")
        Map<String, Object> module1Report = (Map<String, Object>) report.get(MODULE_1_NAME);
        assertNotNull("Module1 report should not be null", module1Report);
        assertEquals("Module1 instance should match", module1, module1Report.get("instance"));
        assertEquals("Module1 should be integrated", true, module1Report.get("integrated"));
        
        // Check module2 in report
        @SuppressWarnings("unchecked")
        Map<String, Object> module2Report = (Map<String, Object>) report.get(MODULE_2_NAME);
        assertNotNull("Module2 report should not be null", module2Report);
        assertEquals("Module2 instance should match", module2, module2Report.get("instance"));
        assertEquals("Module2 should be integrated", true, module2Report.get("integrated"));
        
        // Verify integrated module count
        assertEquals("Should have 2 integrated modules", 2, moduleIntegrationService.getIntegratedModuleCount());
    }

    /**
     * Tests module lifecycle management.
     * Verifies that module lifecycle states are properly managed,
     * including initialization and integration status tracking.
     */
    @Test
    public void testModuleLifecycle() {
        // Register modules
        moduleIntegrationService.registerModule(MODULE_1_NAME, module1);
        moduleIntegrationService.registerModule(MODULE_2_NAME, module2);
        moduleIntegrationService.registerModule(MODULE_3_NAME, null); // This will cause initialization failure
        
        // Verify initial state
        assertEquals("Should have 3 registered modules", 3, moduleIntegrationService.getRegisteredModuleCount());
        assertEquals("Should have 0 integrated modules", 0, moduleIntegrationService.getIntegratedModuleCount());
        
        // Initialize modules - should fail because module3 is null
        boolean initializationResult = moduleIntegrationService.initializeModules();
        assertFalse("Module initialization should fail due to null module", initializationResult);
        
        // Verify integration status after partial initialization
        assertTrue("Module1 should be integrated despite partial initialization failure", 
                moduleIntegrationService.checkModuleIntegration(MODULE_1_NAME));
        assertTrue("Module2 should be integrated despite partial initialization failure", 
                moduleIntegrationService.checkModuleIntegration(MODULE_2_NAME));
        assertFalse("Module3 should not be integrated due to null instance", 
                moduleIntegrationService.checkModuleIntegration(MODULE_3_NAME));
        
        // Verify integrated module count
        assertEquals("Should have 2 integrated modules", 2, moduleIntegrationService.getIntegratedModuleCount());
        
        // Test check for non-registered module
        assertFalse("Non-registered module should return false for integration check", 
                moduleIntegrationService.checkModuleIntegration("nonExistentModule"));
    }
    
    /**
     * Simple test module implementation for testing purposes
     */
    private static class TestModule {
        private final String name;
        
        public TestModule(String name) {
            this.name = name;
        }
        
        @Override
        public String toString() {
            return "TestModule[" + name + "]";
        }
    }
}