package com.gradlemedium201.commonutils.exception;

/**
 * Custom exception for security-related operations including encryption failures and access violations.
 * This exception provides additional context about the security environment where the exception occurred.
 *
 * @author gradlemedium201
 * @version 1.0
 */
public class SecurityException extends BaseException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Security context where the exception occurred (e.g., "authentication", "authorization", "encryption")
     */
    private String securityContext;
    
    /**
     * Constructs a new SecurityException with the specified message.
     *
     * @param message the detail message
     */
    public SecurityException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new SecurityException with the specified message and security context.
     *
     * @param message the detail message
     * @param securityContext the security context where the exception occurred
     */
    public SecurityException(String message, String securityContext) {
        super(message);
        this.securityContext = securityContext;
    }
    
    /**
     * Constructs a new SecurityException with the specified message, error code, and security context.
     * This constructor extends the base functionality to include security-specific context.
     *
     * @param message the detail message
     * @param errorCode the error code associated with this exception
     * @param securityContext the security context where the exception occurred
     */
    public SecurityException(String message, String errorCode, String securityContext) {
        super(message, errorCode);
        this.securityContext = securityContext;
    }
    
    /**
     * Constructs a new SecurityException with the specified message and cause.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     */
    public SecurityException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructs a new SecurityException with the specified message, cause, and security context.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     * @param securityContext the security context where the exception occurred
     */
    public SecurityException(String message, Throwable cause, String securityContext) {
        super(message, cause);
        this.securityContext = securityContext;
    }
    
    /**
     * Constructs a new SecurityException with the specified message, cause, error code, and security context.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     * @param errorCode the error code associated with this exception
     * @param securityContext the security context where the exception occurred
     */
    public SecurityException(String message, Throwable cause, String errorCode, String securityContext) {
        super(message, cause, errorCode);
        this.securityContext = securityContext;
    }
    
    /**
     * Gets the security context where the exception occurred.
     *
     * @return the security context, may be null if not specified
     */
    public String getSecurityContext() {
        return securityContext;
    }
    
    /**
     * Sets the security context where the exception occurred.
     * This can be used to add context information after the exception has been created.
     *
     * @param securityContext the security context to set
     */
    protected void setSecurityContext(String securityContext) {
        this.securityContext = securityContext;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        
        if (securityContext != null && !securityContext.isEmpty()) {
            // Insert security context information before the closing parenthesis if present
            int lastClosingIndex = sb.lastIndexOf("]");
            if (lastClosingIndex != -1) {
                sb.insert(lastClosingIndex, ", securityContext=" + securityContext);
            } else {
                sb.append(" [securityContext=").append(securityContext).append("]");
            }
        }
        
        return sb.toString();
    }
    
    // FIXME: Improve the toString() method to better incorporate securityContext in the output
    
    // TODO: Add support for security severity levels (low, medium, high, critical)
    // TODO: Add integration with security logging systems for enhanced monitoring
}