package com.gradlemedium201.datamodel.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.util.Properties;

/**
 * Spring configuration class for database connectivity, transaction management, and JPA settings.
 * Configures Oracle database connection settings, JPA entity manager factory, transaction management,
 * and Hibernate-specific properties for the application.
 * 
 * @author gradlemedium201
 */
@Configuration
@EnableTransactionManagement
public class DatabaseConfiguration {

    @Value("${hibernate.show_sql:false}")
    private String showSql;
    
    @Value("${hibernate.format_sql:false}")
    private String formatSql;
    
    @Value("${hibernate.hbm2ddl.auto:validate}")
    private String hbm2ddlAuto;
    
    @Value("${hibernate.dialect:org.hibernate.dialect.Oracle12cDialect}")
    private String hibernateDialect;
    
    @Value("${hibernate.cache.use_second_level_cache:false}")
    private String useSecondLevelCache;
    
    @Value("${hibernate.cache.use_query_cache:false}")
    private String useQueryCache;
    
    @Value("${hibernate.jdbc.batch_size:50}")
    private String jdbcBatchSize;

    @Autowired
    private DataSource dataSource;

    /**
     * Configures the JPA entity manager factory.
     * 
     * This bean sets up the EntityManagerFactory with:
     * - Oracle DataSource
     * - JPA vendor adapter for Hibernate
     * - Entity package scanning
     * - JPA and Hibernate configuration properties
     *
     * @param dataSource the Oracle database data source
     * @return the configured entity manager factory bean
     */
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean entityManagerFactory = new LocalContainerEntityManagerFactoryBean();
        entityManagerFactory.setDataSource(dataSource);
        entityManagerFactory.setPackagesToScan("com.gradlemedium201.datamodel.entity");
        entityManagerFactory.setJpaVendorAdapter(hibernateJpaVendorAdapter());
        entityManagerFactory.setJpaProperties(jpaProperties());
        
        return entityManagerFactory;
    }

    /**
     * Configures the transaction manager for database operations.
     * 
     * Uses JPA-based transaction management to provide:
     * - Transaction demarcation
     * - Propagation behaviors
     * - Isolation levels
     * - Rollback rules
     *
     * @param entityManagerFactory the JPA entity manager factory
     * @return the configured transaction manager
     */
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        
        return transactionManager;
    }

    /**
     * Configures the JPA and Hibernate properties.
     * 
     * Sets properties for:
     * - SQL logging and formatting
     * - Schema generation strategy
     * - Database dialect
     * - Caching configurations
     * - JDBC batch processing
     * - Connection pool settings
     *
     * @return properties configuration for JPA
     */
    @Bean
    public Properties jpaProperties() {
        Properties properties = new Properties();
        
        // Configure Hibernate properties
        properties.setProperty("hibernate.show_sql", showSql);
        properties.setProperty("hibernate.format_sql", formatSql);
        properties.setProperty("hibernate.hbm2ddl.auto", hbm2ddlAuto);
        properties.setProperty("hibernate.dialect", hibernateDialect);
        
        // Configure caching properties
        properties.setProperty("hibernate.cache.use_second_level_cache", useSecondLevelCache);
        properties.setProperty("hibernate.cache.use_query_cache", useQueryCache);
        
        // Configure performance properties
        properties.setProperty("hibernate.jdbc.batch_size", jdbcBatchSize);
        properties.setProperty("hibernate.order_inserts", "true");
        properties.setProperty("hibernate.order_updates", "true");
        properties.setProperty("hibernate.jdbc.batch_versioned_data", "true");
        
        // Oracle specific optimizations
        properties.setProperty("hibernate.temp.use_jdbc_metadata_defaults", "false");
        
        // Connection pool properties
        properties.setProperty("hibernate.connection.provider_class", 
                              "org.hibernate.hikaricp.internal.HikariCPConnectionProvider");
        
        return properties;
    }

    /**
     * Configures the Hibernate JPA vendor adapter.
     * 
     * Specifies Hibernate as the JPA implementation with:
     * - Database platform settings
     * - SQL generation options
     * - Schema generation behavior
     *
     * @return the configured JPA vendor adapter
     */
    @Bean
    public JpaVendorAdapter hibernateJpaVendorAdapter() {
        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        vendorAdapter.setDatabasePlatform(hibernateDialect);
        vendorAdapter.setGenerateDdl(false);
        vendorAdapter.setShowSql(Boolean.parseBoolean(showSql));
        
        return vendorAdapter;
    }
    
    /**
     * Configures exception translation for JPA exceptions.
     * 
     * Translates native JPA and Hibernate exceptions to Spring's
     * DataAccessException hierarchy for consistent exception handling
     * across the application.
     *
     * @return the exception translation processor
     */
    @Bean
    public PersistenceExceptionTranslationPostProcessor exceptionTranslation() {
        return new PersistenceExceptionTranslationPostProcessor();
    }
    
    // TODO: Add health check method to verify database connectivity
    
    // FIXME: Implement connection pooling metrics collection
}