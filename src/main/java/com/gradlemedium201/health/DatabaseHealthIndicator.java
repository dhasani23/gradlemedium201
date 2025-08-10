package com.gradlemedium201.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * Health indicator for monitoring database connectivity and status.
 * This component performs database validation checks and provides health metrics
 * to the Spring Boot Actuator health endpoint.
 */
@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;
    private final String validationQuery;

    /**
     * Constructor for DatabaseHealthIndicator.
     *
     * @param dataSource DataSource for database connectivity checks
     */
    public DatabaseHealthIndicator(DataSource dataSource) {
        this.dataSource = dataSource;
        // Default validation query - can be overridden via configuration
        this.validationQuery = "SELECT 1 FROM DUAL";
    }

    /**
     * Constructor for DatabaseHealthIndicator with custom validation query.
     *
     * @param dataSource DataSource for database connectivity checks
     * @param validationQuery SQL query used to validate database connection
     */
    public DatabaseHealthIndicator(DataSource dataSource, String validationQuery) {
        this.dataSource = dataSource;
        this.validationQuery = StringUtils.hasText(validationQuery) ? validationQuery : "SELECT 1 FROM DUAL";
    }

    /**
     * Returns the health status of the database.
     * This method is called by Spring Boot Actuator to determine the database health.
     *
     * @return Health object containing status and additional details
     */
    @Override
    public Health health() {
        if (dataSource == null) {
            return Health.down().withDetail("error", "DataSource is not configured").build();
        }

        boolean isConnected = validateDatabaseConnection();
        
        if (isConnected) {
            Map<String, Object> metrics = getDatabaseMetrics();
            return Health.up()
                    .withDetails(metrics)
                    .build();
        } else {
            return Health.down()
                    .withDetail("error", "Failed to connect to database")
                    .build();
        }
    }

    /**
     * Validates database connection by executing a test query.
     *
     * @return true if connection is valid, false otherwise
     */
    public boolean validateDatabaseConnection() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(validationQuery)) {
            
            return resultSet.next();
            
        } catch (SQLException e) {
            // Log the exception details but return false to indicate failure
            // FIXME: Add proper logging here once logging framework is configured
            return false;
        }
    }

    /**
     * Returns database metrics for health reporting.
     * Collects various database connection and performance metrics.
     *
     * @return Map containing database metrics
     */
    public Map<String, Object> getDatabaseMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        try (Connection connection = dataSource.getConnection()) {
            metrics.put("active", true);
            metrics.put("database", connection.getMetaData().getDatabaseProductName());
            metrics.put("version", connection.getMetaData().getDatabaseProductVersion());
            metrics.put("driver", connection.getMetaData().getDriverName());
            metrics.put("driverVersion", connection.getMetaData().getDriverVersion());
            
            // Add additional metrics for connection pool if available
            // TODO: Add connection pool metrics when available
            
            // Check if the connection is in read-only mode
            metrics.put("readOnly", connection.isReadOnly());
            
            // Get transaction isolation level
            int isolationLevel = connection.getTransactionIsolation();
            String isolationLevelName;
            
            switch (isolationLevel) {
                case Connection.TRANSACTION_NONE:
                    isolationLevelName = "NONE";
                    break;
                case Connection.TRANSACTION_READ_UNCOMMITTED:
                    isolationLevelName = "READ_UNCOMMITTED";
                    break;
                case Connection.TRANSACTION_READ_COMMITTED:
                    isolationLevelName = "READ_COMMITTED";
                    break;
                case Connection.TRANSACTION_REPEATABLE_READ:
                    isolationLevelName = "REPEATABLE_READ";
                    break;
                case Connection.TRANSACTION_SERIALIZABLE:
                    isolationLevelName = "SERIALIZABLE";
                    break;
                default:
                    isolationLevelName = "UNKNOWN";
            }
            
            metrics.put("transactionIsolation", isolationLevelName);
            
        } catch (SQLException e) {
            metrics.put("active", false);
            metrics.put("error", e.getMessage());
            // FIXME: Add proper error handling and logging
        }
        
        return metrics;
    }
}