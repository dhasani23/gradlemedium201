package com.gradlemedium201.webservices.security;

import com.gradlemedium201.businesslogic.service.JwtTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filter for JWT token authentication.
 * Intercepts all HTTP requests, extracts JWT token from Authorization header,
 * validates the token, and sets the authentication in SecurityContext if valid.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private UserDetailsService userDetailsService;

    private final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    /**
     * Process each request once to check for and validate JWT token.
     *
     * @param request HTTP request
     * @param response HTTP response
     * @param filterChain Filter chain to continue processing
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String token = extractTokenFromRequest(request);
            if (token != null && jwtTokenService.validateToken(token)) {
                authenticateUser(token);
            }
        } catch (Exception e) {
            logger.error("Could not set user authentication in security context", e);
            // Continue with the request even if authentication fails
            // SecurityContext will not have an authentication object
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from HTTP request Authorization header.
     *
     * @param request HTTP request
     * @return the JWT token or null if not found or invalid format
     */
    protected String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        
        // Try to get from request parameter if not in header
        String tokenParam = request.getParameter("token");
        if (StringUtils.hasText(tokenParam)) {
            logger.debug("JWT Token found in request parameter");
            return tokenParam;
        }
        
        return null;
    }

    /**
     * Authenticate user based on JWT token by loading user details and setting
     * authentication in SecurityContextHolder.
     *
     * @param token JWT token
     */
    protected void authenticateUser(String token) {
        String username = jwtTokenService.getUsernameFromToken(token);
        
        // Only proceed if we have a username and no existing authentication
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            // Additional validation could be added here
            // For example, checking if the user is still active
            
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(
                    (HttpServletRequest) SecurityContextHolder.getContext().getAuthentication()));
            
            // Set authentication in context
            SecurityContextHolder.getContext().setAuthentication(authentication);
            logger.debug("User authenticated: {}", username);
        } else {
            logger.debug("No authentication needed or already authenticated");
        }
    }
}