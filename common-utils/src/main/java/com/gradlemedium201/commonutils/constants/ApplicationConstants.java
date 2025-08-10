package com.gradlemedium201.commonutils.constants;

/**
 * ApplicationConstants
 * 
 * A central repository for application-wide constants including error codes, status values,
 * and configuration keys. This class provides standardized constants used throughout the application
 * to ensure consistency and maintainability.
 * 
 * @version 1.0
 * @since Java 8
 */
public final class ApplicationConstants {

    /**
     * Private constructor to prevent instantiation of constants class
     */
    private ApplicationConstants() {
        throw new AssertionError("Constants class should not be instantiated");
    }
    
    //-------------------------------------------------------------------------
    // Pagination Constants
    //-------------------------------------------------------------------------
    
    /** Default page size for pagination */
    public static final int DEFAULT_PAGE_SIZE = 25;
    
    /** Maximum allowed page size */
    public static final int MAX_PAGE_SIZE = 100;
    
    //-------------------------------------------------------------------------
    // Date and Time Format Constants
    //-------------------------------------------------------------------------
    
    /** Standard date format pattern (yyyy-MM-dd) */
    public static final String DATE_FORMAT_PATTERN = "yyyy-MM-dd";
    
    /** Standard datetime format pattern (yyyy-MM-dd HH:mm:ss) */
    public static final String DATETIME_FORMAT_PATTERN = "yyyy-MM-dd HH:mm:ss";
    
    /** Default timezone for the application */
    public static final String DEFAULT_TIMEZONE = "UTC";
    
    //-------------------------------------------------------------------------
    // Error Code Constants
    //-------------------------------------------------------------------------
    
    /** Error code for validation failures */
    public static final String ERROR_CODE_VALIDATION = "ERR-VAL-001";
    
    /** Error code for security violations */
    public static final String ERROR_CODE_SECURITY = "ERR-SEC-001";
    
    /** Error code for data processing errors */
    public static final String ERROR_CODE_DATA_PROCESSING = "ERR-DAT-001";
    
    //-------------------------------------------------------------------------
    // Status Constants
    //-------------------------------------------------------------------------
    
    /** Success status indicator */
    public static final String SUCCESS_STATUS = "SUCCESS";
    
    /** Error status indicator */
    public static final String ERROR_STATUS = "ERROR";
    
    // TODO: Add additional error codes for specific business validation scenarios
    
    // FIXME: Consider using an enum for status codes to improve type safety
}