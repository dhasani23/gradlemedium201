package com.gradlemedium201.configuration.properties;

import java.util.Objects;

/**
 * Security-related configuration properties for JWT, OAuth, and authentication settings.
 * This class manages security parameters such as JWT token configuration, 
 * authentication settings, and session management properties.
 * 
 * @author gradlemedium201
 * @version 1.0
 */
public class SecurityProperties {

    /**
     * JWT secret key for token signing
     */
    private String jwtSecret;
    
    /**
     * JWT token expiration time in milliseconds
     */
    private long jwtExpiration;
    
    /**
     * Flag to enable basic authentication
     */
    private boolean enableBasicAuth;
    
    /**
     * Session timeout in minutes
     */
    private int sessionTimeout;
    
    /**
     * Maximum allowed login attempts
     */
    /**
     * Whether CSRF protection is enabled
     */
    private boolean csrfEnabled = true;
    
    /**
     * Paths to ignore for security (public paths)
     */
    /**
     * CORS configuration properties
     */
    public static class Cors {
        private boolean enabled = false;
        private String[] allowedOrigins = new String[]{"*"};
        private String[] allowedMethods = new String[]{"GET", "POST", "PUT", "DELETE", "OPTIONS"};
        private String[] allowedHeaders = new String[]{"*"};
        private boolean allowCredentials = false;
        
        public boolean isEnabled() {
            return enabled;
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        
        public String[] getAllowedOrigins() {
            return allowedOrigins;
        }
        
        public void setAllowedOrigins(String[] allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
        
        public String[] getAllowedMethods() {
            return allowedMethods;
        }
        
        public void setAllowedMethods(String[] allowedMethods) {
            this.allowedMethods = allowedMethods;
        }
        
        public String[] getAllowedHeaders() {
            return allowedHeaders;
        }
        
        public void setAllowedHeaders(String[] allowedHeaders) {
            this.allowedHeaders = allowedHeaders;
        }
        
        public boolean isAllowCredentials() {
            return allowCredentials;
        }
        
        public void setAllowCredentials(boolean allowCredentials) {
            this.allowCredentials = allowCredentials;
        }
    }
    
    /**
     * Session configuration properties
     */
    public static class Session {
        private boolean stateless = false;
        private int maxConcurrentSessions = 1;
        private boolean preventConcurrentLogins = false;
        
        public boolean isStateless() {
            return stateless;
        }
        
        public void setStateless(boolean stateless) {
            this.stateless = stateless;
        }
        
        public int getMaxConcurrentSessions() {
            return maxConcurrentSessions;
        }
        
        public void setMaxConcurrentSessions(int maxConcurrentSessions) {
            this.maxConcurrentSessions = maxConcurrentSessions;
        }
        
        public boolean isPreventConcurrentLogins() {
            return preventConcurrentLogins;
        }
        
        public void setPreventConcurrentLogins(boolean preventConcurrentLogins) {
            this.preventConcurrentLogins = preventConcurrentLogins;
        }
    }
    
    /**
     * Authentication configuration properties
     */
    public static class Authentication {
        private boolean requireSsl = false;
        private String[] permitAllEndpoints = new String[]{"/api/auth/**", "/swagger-ui/**"};
        
        public boolean isRequireSsl() {
            return requireSsl;
        }
        
        public void setRequireSsl(boolean requireSsl) {
            this.requireSsl = requireSsl;
        }
        
        public String[] getPermitAllEndpoints() {
            return permitAllEndpoints;
        }
        
        public void setPermitAllEndpoints(String[] permitAllEndpoints) {
            this.permitAllEndpoints = permitAllEndpoints;
        }
    }
    private String[] ignoredPaths = new String[]{"/public/**", "/assets/**", "/images/**"};
    
    /**
     * Authentication configuration
     */
    private Authentication authentication = new Authentication();
    
    /**
     * Session configuration
     */
    private Session session = new Session();
    
    /**
     * CORS configuration
     */
    private Cors cors = new Cors();
    private int maxLoginAttempts;
    
    /**
     * Default constructor
     */
    public SecurityProperties() {
        // Default values
        this.jwtExpiration = 3600000L; // 1 hour default
        this.enableBasicAuth = false;
        this.sessionTimeout = 30; // 30 minutes default
        this.maxLoginAttempts = 5;
    }
    
    /**
     * Gets the JWT secret key
     * 
     * @return the JWT secret key
     */
    public String getJwtSecret() {
        return jwtSecret;
    }
    
    /**
     * Sets the JWT secret key
     * 
     * @param jwtSecret the JWT secret key to set
     */
    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }
    
    /**
     * Gets the JWT expiration time
     * 
     * @return the JWT token expiration time in milliseconds
     */
    public long getJwtExpiration() {
        return jwtExpiration;
    }
    
    /**
     * Sets the JWT expiration time
     * 
     * @param jwtExpiration the JWT token expiration time in milliseconds
     */
    public void setJwtExpiration(long jwtExpiration) {
        this.jwtExpiration = jwtExpiration;
    }
    
    /**
     * Checks if basic authentication is enabled
     * 
     * @return true if basic authentication is enabled, false otherwise
     */
    public boolean isBasicAuthEnabled() {
        return enableBasicAuth;
    }
    
    /**
     * Sets whether basic authentication is enabled
     * 
     * @param enableBasicAuth flag to enable/disable basic authentication
     */
    public void setEnableBasicAuth(boolean enableBasicAuth) {
        this.enableBasicAuth = enableBasicAuth;
    }
    
    /**
     * Gets the session timeout
     * 
     * @return the session timeout in minutes
     */
    public int getSessionTimeout() {
        return sessionTimeout;
    }
    
    /**
     * Sets the session timeout
     * 
     * @param sessionTimeout the session timeout in minutes
     */
    public void setSessionTimeout(int sessionTimeout) {
        this.sessionTimeout = sessionTimeout;
    }
    
    /**
     * Gets the maximum allowed login attempts
     * 
     * @return the maximum allowed login attempts
     */
    public int getMaxLoginAttempts() {
        return maxLoginAttempts;
    }
    
    /**
     * Sets the maximum allowed login attempts
     * 
     * @param maxLoginAttempts the maximum allowed login attempts
     */
    /**
     * Gets the CORS configuration
     * 
     * @return the CORS configuration
     */
    public Cors getCors() {
        return cors;
    }
    
    /**
     * Sets the CORS configuration
     * 
     * @param cors the CORS configuration to set
     */
    public void setCors(Cors cors) {
        this.cors = cors;
    }
    
    /**
     * Gets the session configuration
     * 
     * @return the session configuration
     */
    public Session getSession() {
        return session;
    }
    
    /**
     * Sets the session configuration
     * 
     * @param session the session configuration to set
     */
    public void setSession(Session session) {
        this.session = session;
    }
    
    /**
     * Gets the authentication configuration
     * 
     * @return the authentication configuration
     */
    public Authentication getAuthentication() {
        return authentication;
    }
    
    /**
     * Sets the authentication configuration
     * 
     * @param authentication the authentication configuration to set
     */
    public void setAuthentication(Authentication authentication) {
        this.authentication = authentication;
    }
    
    /**
     * Gets the ignored paths
     * 
     * @return array of ignored paths
     */
    public String[] getIgnoredPaths() {
        return ignoredPaths;
    }
    
    /**
     * Sets the ignored paths
     * 
     * @param ignoredPaths array of ignored paths
     */
    public void setIgnoredPaths(String[] ignoredPaths) {
        this.ignoredPaths = ignoredPaths;
    }
    
    /**
     * Checks if CSRF protection is enabled
     * 
     * @return true if CSRF protection is enabled, false otherwise
     */
    public boolean isCsrfEnabled() {
        return csrfEnabled;
    }
    
    /**
     * Sets whether CSRF protection is enabled
     * 
     * @param csrfEnabled flag to enable/disable CSRF protection
     */
    public void setCsrfEnabled(boolean csrfEnabled) {
        this.csrfEnabled = csrfEnabled;
    }
    public void setMaxLoginAttempts(int maxLoginAttempts) {
        this.maxLoginAttempts = maxLoginAttempts;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SecurityProperties that = (SecurityProperties) o;
        return jwtExpiration == that.jwtExpiration &&
                enableBasicAuth == that.enableBasicAuth &&
                sessionTimeout == that.sessionTimeout &&
                maxLoginAttempts == that.maxLoginAttempts &&
                Objects.equals(jwtSecret, that.jwtSecret);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(jwtSecret, jwtExpiration, enableBasicAuth, sessionTimeout, maxLoginAttempts);
    }
    
    @Override
    public String toString() {
        // Not including jwtSecret in toString for security reasons
        return "SecurityProperties{" +
                "jwtExpiration=" + jwtExpiration +
                ", enableBasicAuth=" + enableBasicAuth +
                ", sessionTimeout=" + sessionTimeout +
                ", maxLoginAttempts=" + maxLoginAttempts +
                '}';
    }
}