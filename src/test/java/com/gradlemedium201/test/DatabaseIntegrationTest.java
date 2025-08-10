package com.gradlemedium201.test;

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Integration tests for database connectivity and operations.
 * This test class verifies database configuration, connection pooling,
 * and transaction management functionality.
 *
 * @author gradlemedium201
 */
public class DatabaseIntegrationTest extends IntegrationTestBase {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseIntegrationTest.class);

    /**
     * Test database datasource
     */
    @Autowired
    private DataSource dataSource;

    /**
     * JDBC template for database operations
     */
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private static final String TEST_QUERY = "SELECT 1 FROM DUAL";
    private static final String CREATE_TEST_TABLE = 
            "CREATE TABLE IF NOT EXISTS test_transaction (id INT PRIMARY KEY, name VARCHAR(100))";
    private static final String DROP_TEST_TABLE = 
            "DROP TABLE IF EXISTS test_transaction";
    private static final String INSERT_TEST_DATA = 
            "INSERT INTO test_transaction (id, name) VALUES (?, ?)";
    private static final String SELECT_TEST_DATA = 
            "SELECT * FROM test_transaction";

    /**
     * Setup test environment before each test.
     */
    @Before
    public void setup() {
        LOGGER.info("Setting up database integration test");
        try {
            jdbcTemplate.execute(CREATE_TEST_TABLE);
        } catch (Exception e) {
            LOGGER.error("Error setting up test database", e);
            throw new RuntimeException("Failed to set up test database", e);
        }
    }

    /**
     * Tests database connection by executing a simple query.
     * Verifies that:
     * 1. A connection can be established
     * 2. Basic SQL can be executed
     * 3. Connection returns to the pool properly
     */
    @Test
    public void testDatabaseConnection() {
        LOGGER.info("Testing database connection");
        
        try (Connection connection = dataSource.getConnection()) {
            // Verify connection is valid
            boolean isValid = connection.isValid(5); // 5 second timeout
            org.junit.Assert.assertTrue("Database connection should be valid", isValid);
            
            // Test simple query execution
            Integer result = jdbcTemplate.queryForObject(TEST_QUERY, Integer.class);
            org.junit.Assert.assertEquals("Query should return 1", Integer.valueOf(1), result);
            
            LOGGER.info("Database connection test successful");
        } catch (SQLException e) {
            LOGGER.error("Database connection test failed", e);
            org.junit.Assert.fail("Database connection test failed: " + e.getMessage());
        }
        
        // Verify connection pool properties if applicable
        // TODO: Add specific connection pool metrics verification
    }

    /**
     * Tests transaction management functionality.
     * This test verifies:
     * 1. Transaction creation
     * 2. Data persistence within transactions
     * 3. Transaction rollback
     */
    @Test
    public void testTransactionManagement() {
        LOGGER.info("Testing transaction management");
        
        // Clean up any previous test data
        jdbcTemplate.execute(DROP_TEST_TABLE);
        jdbcTemplate.execute(CREATE_TEST_TABLE);
        
        // Test successful transaction
        DefaultTransactionDefinition txDef = new DefaultTransactionDefinition();
        txDef.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        TransactionStatus status = transactionManager.getTransaction(txDef);
        
        try {
            jdbcTemplate.update(INSERT_TEST_DATA, 1, "Transaction Test");
            transactionManager.commit(status);
            
            // Verify data was committed
            List<Map<String, Object>> results = jdbcTemplate.queryForList(SELECT_TEST_DATA);
            org.junit.Assert.assertEquals("Should have inserted one row", 1, results.size());
            org.junit.Assert.assertEquals("Row ID should be 1", 1, results.get(0).get("id"));
            
            LOGGER.info("Transaction commit test successful");
            
            // Test transaction rollback
            status = transactionManager.getTransaction(txDef);
            jdbcTemplate.update(INSERT_TEST_DATA, 2, "Rollback Test");
            
            // Before rollback, we should see the new row
            results = jdbcTemplate.queryForList(SELECT_TEST_DATA);
            org.junit.Assert.assertEquals("Should have two rows before rollback", 2, results.size());
            
            // Rollback the transaction
            transactionManager.rollback(status);
            
            // After rollback, the second row should be gone
            results = jdbcTemplate.queryForList(SELECT_TEST_DATA);
            org.junit.Assert.assertEquals("Should have only one row after rollback", 1, results.size());
            
            LOGGER.info("Transaction rollback test successful");
        } catch (Exception e) {
            if (status != null && !status.isCompleted()) {
                transactionManager.rollback(status);
            }
            LOGGER.error("Transaction test failed", e);
            org.junit.Assert.fail("Transaction test failed: " + e.getMessage());
        } finally {
            // Clean up
            jdbcTemplate.execute(DROP_TEST_TABLE);
        }
    }

    /**
     * Tests datasource configuration and properties.
     * Verifies:
     * 1. Datasource is properly configured
     * 2. Connection pool settings are correct
     * 3. Database metadata is as expected
     */
    @Test
    public void testDataSourceConfiguration() {
        LOGGER.info("Testing datasource configuration");
        
        try (Connection connection = dataSource.getConnection()) {
            // Verify database metadata
            String dbProduct = connection.getMetaData().getDatabaseProductName();
            String dbVersion = connection.getMetaData().getDatabaseProductVersion();
            
            LOGGER.info("Connected to database: {} version {}", dbProduct, dbVersion);
            org.junit.Assert.assertNotNull("Database product name should not be null", dbProduct);
            
            // Test connection properties
            boolean isAutoCommit = connection.getAutoCommit();
            int transactionIsolation = connection.getTransactionIsolation();
            
            LOGGER.info("Connection properties - autoCommit: {}, transactionIsolation: {}", 
                    isAutoCommit, getTransactionIsolationName(transactionIsolation));
            
            // Verify connection pool
            // Since we're using a standard DataSource, we need to check implementation-specific details
            String dataSourceClassName = dataSource.getClass().getName();
            LOGGER.info("DataSource implementation: {}", dataSourceClassName);
            
            // FIXME: Add specific assertions for your connection pool implementation
            // For example, for HikariCP you would check max pool size, idle timeout, etc.
            
            // Test query timeout setting
            jdbcTemplate.setQueryTimeout(5); // 5 seconds
            Integer result = jdbcTemplate.queryForObject(TEST_QUERY, Integer.class);
            org.junit.Assert.assertEquals("Query with timeout should succeed", Integer.valueOf(1), result);
            
            LOGGER.info("DataSource configuration test successful");
        } catch (SQLException e) {
            LOGGER.error("DataSource configuration test failed", e);
            org.junit.Assert.fail("DataSource configuration test failed: " + e.getMessage());
        }
    }
    
    /**
     * Helper method to get transaction isolation level name
     * @param level Transaction isolation level as integer
     * @return Human-readable transaction isolation level name
     */
    private String getTransactionIsolationName(int level) {
        switch (level) {
            case Connection.TRANSACTION_NONE:
                return "TRANSACTION_NONE";
            case Connection.TRANSACTION_READ_UNCOMMITTED:
                return "TRANSACTION_READ_UNCOMMITTED";
            case Connection.TRANSACTION_READ_COMMITTED:
                return "TRANSACTION_READ_COMMITTED";
            case Connection.TRANSACTION_REPEATABLE_READ:
                return "TRANSACTION_REPEATABLE_READ";
            case Connection.TRANSACTION_SERIALIZABLE:
                return "TRANSACTION_SERIALIZABLE";
            default:
                return "UNKNOWN (" + level + ")";
        }
    }
}