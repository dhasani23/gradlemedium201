package com.gradlemedium201.configuration.database;

import com.gradlemedium201.configuration.properties.DatabaseProperties;
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.util.Properties;

/**
 * Database configuration class managing data source, JPA, and Hibernate settings
 * This class provides configuration beans for database connectivity and ORM functionality
 */
@Configuration
@EnableTransactionManagement
public class DatabaseConfiguration {

    private final DatabaseProperties databaseProperties;
    private LocalContainerEntityManagerFactoryBean entityManagerFactory;

    /**
     * Constructor injection for database properties
     *
     * @param databaseProperties The database configuration properties
     */
    @Autowired
    public DatabaseConfiguration(DatabaseProperties databaseProperties) {
        this.databaseProperties = databaseProperties;
    }

    /**
     * Creates and configures the primary data source
     *
     * @return Configured DataSource instance
     */
    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(databaseProperties.getDriverClassName());
        dataSource.setUrl(databaseProperties.getUrl());
        dataSource.setUsername(databaseProperties.getUsername());
        dataSource.setPassword(databaseProperties.getPassword());

        // FIXME: Consider using a connection pooling data source like HikariCP for production
        return dataSource;
    }

    /**
     * Creates and configures JPA entity manager factory
     *
     * @param dataSource The configured data source
     * @return Configured EntityManagerFactory
     */
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean emFactory = new LocalContainerEntityManagerFactoryBean();
        emFactory.setDataSource(dataSource);
        emFactory.setPackagesToScan("com.gradlemedium201.datamodel.entity");
        emFactory.setPersistenceProviderClass(HibernatePersistenceProvider.class);
        
        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        vendorAdapter.setGenerateDdl(true);
        // TODO: Make DDL generation configurable via properties
        emFactory.setJpaVendorAdapter(vendorAdapter);
        
        Properties jpaProperties = new Properties();
        jpaProperties.put("hibernate.dialect", determineHibernateDialect());
        jpaProperties.put("hibernate.show_sql", true); // TODO: Make this configurable
        jpaProperties.put("hibernate.format_sql", true);
        
        // Configure connection pool settings from properties
        jpaProperties.put("hibernate.connection.provider_class", 
                "org.hibernate.hikaricp.internal.HikariCPConnectionProvider");
        jpaProperties.put("hibernate.hikari.maximumPoolSize", databaseProperties.getMaxPoolSize());
        jpaProperties.put("hibernate.hikari.minimumIdle", databaseProperties.getMinPoolSize());
        
        emFactory.setJpaProperties(jpaProperties);
        
        this.entityManagerFactory = emFactory;
        return emFactory;
    }

    /**
     * Creates and configures transaction manager
     *
     * @param entityManagerFactory The entity manager factory
     * @return Configured PlatformTransactionManager
     */
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        
        // TODO: Configure transaction timeout settings
        
        return transactionManager;
    }
    
    /**
     * Determines the Hibernate dialect based on the database URL
     * 
     * @return The appropriate Hibernate dialect class name
     */
    private String determineHibernateDialect() {
        String url = databaseProperties.getUrl().toLowerCase();
        
        if (url.contains("oracle")) {
            return "org.hibernate.dialect.Oracle12cDialect";
        } else if (url.contains("mysql")) {
            return "org.hibernate.dialect.MySQL8Dialect";
        } else if (url.contains("postgresql")) {
            return "org.hibernate.dialect.PostgreSQL10Dialect";
        } else if (url.contains("sqlserver")) {
            return "org.hibernate.dialect.SQLServer2012Dialect";
        } else if (url.contains("h2")) {
            return "org.hibernate.dialect.H2Dialect";
        }
        
        // FIXME: Add more dialect mappings as needed
        return "org.hibernate.dialect.H2Dialect"; // Default to H2 as fallback
    }
}