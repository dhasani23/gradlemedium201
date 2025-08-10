package com.gradlemedium201.config;

import com.gradlemedium201.configuration.properties.DatabaseProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.util.Properties;

import oracle.jdbc.pool.OracleDataSource;

/**
 * Database configuration class for Oracle database connection and JPA settings.
 * This class provides configuration beans for database connectivity, JPA entity manager,
 * and transaction management specifically tailored for Oracle databases.
 *
 * @author GradleMedium201 Team
 * @version 1.0
 */
@Configuration
public class DatabaseConfig {

    /**
     * Database configuration properties
     */
    private final DatabaseProperties databaseProperties;

    /**
     * Constructor injection of database properties
     *
     * @param databaseProperties the database configuration properties
     */
    @Autowired
    public DatabaseConfig(DatabaseProperties databaseProperties) {
        this.databaseProperties = databaseProperties;
    }

    /**
     * Creates and configures Oracle database datasource.
     * Sets up connection parameters based on the injected database properties.
     *
     * @return configured Oracle DataSource
     * @throws Exception if there is an error creating the data source
     */
    @Bean
    public DataSource dataSource() throws Exception {
        // Validate connection properties before creating data source
        if (!databaseProperties.validateConnectionProperties()) {
            throw new IllegalStateException("Database connection properties are not properly configured");
        }

        OracleDataSource dataSource = new OracleDataSource();
        dataSource.setURL(databaseProperties.getUrl());
        dataSource.setUser(databaseProperties.getUsername());
        dataSource.setPassword(databaseProperties.getPassword());
        
        // Set connection pool properties
        dataSource.setMaxPoolSize(databaseProperties.getMaxPoolSize());
        dataSource.setMinPoolSize(databaseProperties.getMinPoolSize());
        
        // Set additional properties
        dataSource.setImplicitCachingEnabled(true);
        dataSource.setFastConnectionFailoverEnabled(true);
        
        // TODO: Add support for connection testing and validation
        // FIXME: Handle connection timeouts more gracefully
        
        return dataSource;
    }

    /**
     * Creates JPA entity manager factory for database operations.
     * Configures Hibernate as the persistence provider with Oracle-specific settings.
     *
     * @param dataSource the configured data source
     * @return LocalContainerEntityManagerFactoryBean
     */
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean entityManagerFactory = new LocalContainerEntityManagerFactoryBean();
        entityManagerFactory.setDataSource(dataSource);
        
        // Scan for entity classes
        entityManagerFactory.setPackagesToScan("com.gradlemedium201.datamodel.entity");
        
        // Set JPA vendor adapter
        HibernateJpaVendorAdapter jpaVendorAdapter = new HibernateJpaVendorAdapter();
        jpaVendorAdapter.setDatabasePlatform("org.hibernate.dialect.Oracle12cDialect");
        jpaVendorAdapter.setShowSql(true);
        entityManagerFactory.setJpaVendorAdapter(jpaVendorAdapter);
        
        // Configure additional JPA properties
        Properties jpaProperties = new Properties();
        jpaProperties.put("hibernate.hbm2ddl.auto", "validate");
        jpaProperties.put("hibernate.jdbc.batch_size", 50);
        jpaProperties.put("hibernate.jdbc.fetch_size", 100);
        jpaProperties.put("hibernate.format_sql", true);
        jpaProperties.put("hibernate.use_sql_comments", true);
        jpaProperties.put("hibernate.connection.provider_disables_autocommit", true);
        
        // Oracle-specific optimizations
        jpaProperties.put("hibernate.temp.use_jdbc_metadata_defaults", false);
        
        entityManagerFactory.setJpaProperties(jpaProperties);
        
        // TODO: Add support for multiple persistence units
        // FIXME: Need to handle schema version verification
        
        return entityManagerFactory;
    }

    /**
     * Creates JPA transaction manager for managing database transactions.
     *
     * @param entityManagerFactory the entity manager factory
     * @return configured PlatformTransactionManager
     */
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        
        // Configure transaction settings
        transactionManager.setDefaultTimeout(30); // 30 seconds default timeout
        transactionManager.setRollbackOnCommitFailure(true);
        
        // TODO: Implement transaction logging for debugging purposes
        // FIXME: Need better handling for long-running transactions
        
        return transactionManager;
    }
}