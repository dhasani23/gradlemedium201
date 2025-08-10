package com.gradlemedium201.datamodel.constants;

/**
 * DatabaseConstants.java
 *
 * This class contains database-related constants including table names, column names,
 * and query configuration values used throughout the data-model module.
 * 
 * These constants ensure consistent database naming conventions and configuration
 * across the application.
 */
public final class DatabaseConstants {

    /**
     * Private constructor to prevent instantiation
     */
    private DatabaseConstants() {
        // This class should not be instantiated
        throw new AssertionError("DatabaseConstants class should not be instantiated");
    }

    /**
     * Table name for customer entity
     */
    public static final String CUSTOMER_TABLE = "customers";

    /**
     * Table name for product entity
     */
    public static final String PRODUCT_TABLE = "products";

    /**
     * Table name for order entity
     */
    public static final String ORDER_TABLE = "orders";

    /**
     * Table name for category entity
     */
    public static final String CATEGORY_TABLE = "categories";
    
    /**
     * Name of the database sequence generator
     */
    public static final String SEQUENCE_GENERATOR = "global_id_sequence";
    
    /**
     * Default fetch size for database queries
     * This value is used to optimize memory usage and performance when fetching large result sets
     * 
     * FIXME: Adjust this value based on actual performance testing with production-like data volumes
     */
    public static final int FETCH_SIZE = 100;
    
    // Order Item table name
    public static final String ORDER_ITEM_TABLE = "order_items";
    
    // Payment table name
    public static final String PAYMENT_TABLE = "payments";
    
    // Inventory table name
    public static final String INVENTORY_TABLE = "inventory";
    
    // Common column names
    public static final String ID_COLUMN = "id";
    public static final String CREATED_DATE_COLUMN = "created_date";
    public static final String UPDATED_DATE_COLUMN = "updated_date";
    public static final String VERSION_COLUMN = "version";
    public static final String CREATED_BY_COLUMN = "created_by";
    public static final String UPDATED_BY_COLUMN = "updated_by";
    
    // Customer specific columns
    public static final String CUSTOMER_EMAIL_COLUMN = "email";
    public static final String CUSTOMER_FIRST_NAME_COLUMN = "first_name";
    public static final String CUSTOMER_LAST_NAME_COLUMN = "last_name";
    
    // Product specific columns
    public static final String PRODUCT_NAME_COLUMN = "name";
    public static final String PRODUCT_SKU_COLUMN = "sku";
    public static final String PRODUCT_PRICE_COLUMN = "price";
    
    /**
     * Maximum number of database query retries on failure
     * TODO: Make this configurable via application properties
     */
    public static final int MAX_QUERY_RETRIES = 3;
    
    /**
     * Default batch size for bulk operations
     */
    public static final int DEFAULT_BATCH_SIZE = 50;
}