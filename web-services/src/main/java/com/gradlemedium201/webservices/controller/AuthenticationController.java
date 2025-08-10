package com.gradlemedium201.webservices.controller;

import com.gradlemedium201.businesslogic.service.AuthenticationService;
import com.gradlemedium201.webservices.dto.ApiResponse;
import com.gradlemedium201.webservices.dto.customer.CustomerLoginRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for authentication and authorization operations
 * including login, logout, and token management.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {
    
    private final AuthenticationService authenticationService;
    private final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

    /**
     * Constructor for dependency injection
     * 
     * @param authenticationService Service for authentication business logic
     */
    @Autowired
    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
        logger.info("AuthenticationController initialized");
    }

    /**
     * Authenticate user and generate JWT token
     * 
     * @param request The login request containing credentials
     * @return ResponseEntity with authentication result and tokens
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody CustomerLoginRequest request) {
        logger.info("Login request received for user: {}", request.getEmail());
        
        try {
            // Authenticate user and get token info
            Map<String, Object> authResult = authenticationService.authenticate(request.getEmail(), request.getPassword());
            
            if (request.isRememberMe()) {
                // Set extended token lifetime if remember me is checked
                authResult.put("extendedSession", true);
                logger.debug("Extended session requested for user: {}", request.getEmail());
            }
            
            logger.info("User successfully authenticated: {}", request.getEmail());
            return ResponseEntity.ok(ApiResponse.success("Authentication successful", authResult));
        } catch (Exception e) {
            logger.error("Authentication failed for user: {}", request.getEmail(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authentication failed: " + e.getMessage()));
        }
    }

    /**
     * Logout user and invalidate JWT token
     * 
     * @param token The JWT token to invalidate
     * @return ResponseEntity with logout result
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(@RequestHeader("Authorization") String token) {
        logger.info("Logout request received");
        
        try {
            // Extract token from Authorization header (Bearer token)
            String jwt = extractTokenFromHeader(token);
            
            // Invalidate the token
            boolean logoutSuccess = authenticationService.invalidateToken(jwt);
            
            if (logoutSuccess) {
                logger.info("User successfully logged out");
                return ResponseEntity.ok(ApiResponse.success("Logout successful"));
            } else {
                logger.warn("Logout failed - Invalid token");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Logout failed: Invalid token"));
            }
        } catch (Exception e) {
            logger.error("Logout failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Logout failed: " + e.getMessage()));
        }
    }

    /**
     * Refresh JWT token using refresh token
     * 
     * @param refreshToken The refresh token
     * @return ResponseEntity with new tokens
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse> refreshToken(@RequestBody String refreshToken) {
        logger.info("Token refresh request received");
        
        try {
            // Validate refresh token and generate new tokens
            Map<String, String> tokens = authenticationService.refreshToken(refreshToken);
            
            if (tokens != null && !tokens.isEmpty()) {
                logger.info("Token refreshed successfully");
                return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", tokens));
            } else {
                logger.warn("Token refresh failed - Invalid refresh token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid refresh token"));
            }
        } catch (Exception e) {
            logger.error("Token refresh failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Token refresh failed: " + e.getMessage()));
        }
    }

    /**
     * Validate JWT token and return user info
     * 
     * @param token The JWT token to validate
     * @return ResponseEntity with token validation result and user info
     */
    @GetMapping("/validate")
    public ResponseEntity<ApiResponse> validateToken(@RequestHeader("Authorization") String token) {
        logger.info("Token validation request received");
        
        try {
            // Extract token from Authorization header (Bearer token)
            String jwt = extractTokenFromHeader(token);
            
            // Validate the token and get user info
            Map<String, Object> validationResult = authenticationService.validateToken(jwt);
            
            if (validationResult != null && !validationResult.isEmpty()) {
                logger.info("Token validated successfully");
                return ResponseEntity.ok(ApiResponse.success("Token is valid", validationResult));
            } else {
                logger.warn("Token validation failed - Invalid token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid token"));
            }
        } catch (Exception e) {
            logger.error("Token validation failed", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Token validation failed: " + e.getMessage()));
        }
    }
    
    /**
     * Extract the JWT token from the Authorization header
     * 
     * @param authHeader Authorization header value
     * @return JWT token string
     */
    private String extractTokenFromHeader(String authHeader) {
        // Check if the header starts with "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // Extract the token part after "Bearer "
            return authHeader.substring(7);
        }
        
        // If no valid header format, return as is (will be validated by auth service)
        return authHeader;
    }
}