package com.gradlemedium201.configuration.transaction;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.interceptor.TransactionAttribute;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.transaction.interceptor.RuleBasedTransactionAttribute;
import org.springframework.transaction.interceptor.DefaultTransactionAttribute;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Transaction management configuration class for handling transaction managers and settings.
 * This configuration sets up the transaction environment including timeout values, isolation levels,
 * and provides beans for transaction management and programmatic transaction handling.
 * 
 * @author GradleMedium201 Team
 * @since 1.0
 */
@Configuration
@EnableTransactionManagement
public class TransactionConfiguration {

    /**
     * Platform transaction manager for handling transactions across the application
     */
    private PlatformTransactionManager transactionManager;
    
    /**
     * Default transaction timeout in seconds
     * Value is injected from application properties
     */
    @Value("${transaction.default-timeout:30}")
    private int defaultTimeout;
    
    /**
     * Creates and configures the platform transaction manager.
     * This transaction manager is responsible for coordinating transactions across the application
     * and providing consistent transaction semantics.
     *
     * @param dataSource the application data source
     * @return a configured PlatformTransactionManager instance
     */
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        // Create a DataSourceTransactionManager as the primary transaction manager
        DataSourceTransactionManager txManager = new DataSourceTransactionManager(dataSource);
        
        // Configure the transaction manager with default settings
        txManager.setDefaultTimeout(defaultTimeout);
        txManager.setRollbackOnCommitFailure(true);
        
        // Store the transaction manager for later use by other methods
        this.transactionManager = txManager;
        
        // TODO: Add support for other transaction managers like JpaTransactionManager if needed
        
        return txManager;
    }
    
    /**
     * Creates a transaction template for programmatic transaction handling.
     * Transaction templates provide a convenient way to execute code within a transaction
     * boundary programmatically rather than through annotations.
     *
     * @return a configured TransactionTemplate instance
     */
    @Bean
    public TransactionTemplate transactionTemplate() {
        // FIXME: If transactionManager is null, this might cause NullPointerException
        //        Consider using constructor injection instead of field injection
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        
        // Configure transaction template default behavior
        template.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        template.setTimeout(defaultTimeout);
        template.setReadOnly(false);
        
        return template;
    }
    
    /**
     * Configures transaction advice and interceptor for AOP-based transaction management.
     * This bean defines transaction behaviors for different method patterns, allowing
     * fine-grained control over transaction boundaries and behaviors.
     *
     * @return a configured TransactionInterceptor instance
     */
    @Bean
    public TransactionInterceptor configureTransactionAdvice() {
        Properties txAttributes = new Properties();
        
        // Configure transaction attributes for different method naming patterns
        
        // Read-only methods (get*, find*, load*, etc.)
        txAttributes.setProperty("get*", "PROPAGATION_REQUIRED,readOnly");
        txAttributes.setProperty("find*", "PROPAGATION_REQUIRED,readOnly");
        txAttributes.setProperty("load*", "PROPAGATION_REQUIRED,readOnly");
        txAttributes.setProperty("search*", "PROPAGATION_REQUIRED,readOnly");
        txAttributes.setProperty("list*", "PROPAGATION_REQUIRED,readOnly");
        txAttributes.setProperty("count*", "PROPAGATION_REQUIRED,readOnly");
        
        // Write methods (save*, update*, delete*, etc.)
        txAttributes.setProperty("save*", "PROPAGATION_REQUIRED,-Exception");
        txAttributes.setProperty("update*", "PROPAGATION_REQUIRED,-Exception");
        txAttributes.setProperty("delete*", "PROPAGATION_REQUIRED,-Exception");
        txAttributes.setProperty("remove*", "PROPAGATION_REQUIRED,-Exception");
        txAttributes.setProperty("create*", "PROPAGATION_REQUIRED,-Exception");
        txAttributes.setProperty("insert*", "PROPAGATION_REQUIRED,-Exception");
        
        // Process methods might need a longer timeout
        txAttributes.setProperty("process*", 
                String.format("PROPAGATION_REQUIRED,timeout_%d,-Exception", defaultTimeout * 2));
        
        // Default behavior for all other methods
        txAttributes.setProperty("*", "PROPAGATION_REQUIRED,-Exception");
        
        // Create and configure the transaction interceptor
        TransactionInterceptor txInterceptor = new TransactionInterceptor();
        txInterceptor.setTransactionManager(transactionManager);
        txInterceptor.setTransactionAttributes(txAttributes);
        
        return txInterceptor;
    }
    
    /**
     * Creates a specialized read-only transaction template.
     * This template can be used for operations that only read data and don't
     * need write access, potentially improving performance.
     *
     * @return a read-only transaction template
     */
    @Bean
    public TransactionTemplate readOnlyTransactionTemplate() {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        template.setReadOnly(true);
        
        return template;
    }
}