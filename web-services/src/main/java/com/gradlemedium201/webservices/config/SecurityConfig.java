package com.gradlemedium201.webservices.config;

import java.util.Arrays;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.gradlemedium201.webservices.security.AccessDeniedHandler;
import com.gradlemedium201.webservices.security.JwtAuthenticationFilter;

/**
 * Spring Security configuration class that configures authentication, authorization,
 * and CORS settings for the web services module.
 * 
 * This class extends WebSecurityConfigurerAdapter to provide custom security configurations
 * including JWT authentication, endpoint authorization rules, and CORS policy.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private AuthenticationEntryPoint jwtAuthenticationEntryPoint;
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Autowired
    private AccessDeniedHandler accessDeniedHandler;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    /**
     * Configures HTTP security settings including:
     * - CSRF protection
     * - CORS support
     * - Authentication entry point
     * - Session management
     * - Authorization rules for specific endpoints
     * - JWT filter integration
     * 
     * @param http HttpSecurity object to configure
     * @throws Exception if configuration fails
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors().and()
            .csrf().disable()
            .exceptionHandling()
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            .and()
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                // Public endpoints that don't require authentication
                .antMatchers("/api/v1/auth/**").permitAll()
                .antMatchers("/api/v1/customers/register").permitAll()
                .antMatchers("/api/v1/products").permitAll()
                .antMatchers("/swagger-ui/**", "/v2/api-docs/**", "/swagger-resources/**").permitAll()
                .antMatchers("/actuator/health").permitAll()
                // Admin-only endpoints
                .antMatchers("/api/v1/admin/**").hasRole("ADMIN")
                // All other requests need authentication
                .anyRequest().authenticated();
        
        // Add JWT authentication filter before the standard UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        // TODO: Consider adding additional security headers
        // FIXME: Review security configuration before production deployment
    }
    
    /**
     * Configures the authentication manager to use the provided UserDetailsService
     * and password encoder for authentication.
     * 
     * @param auth AuthenticationManagerBuilder to configure
     * @throws Exception if configuration fails
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }
    
    /**
     * Exposes the authentication manager bean to be used in other components.
     * 
     * @return AuthenticationManager bean
     * @throws Exception if bean creation fails
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }
    
    /**
     * Configures CORS settings to control which origins, methods, and headers are allowed.
     * This is important for browser-based clients that need to access the API from different domains.
     * 
     * @return CorsConfigurationSource bean with appropriate CORS settings
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "https://gradlemedium201.com"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    /**
     * Creates a password encoder bean to be used for encoding and verifying passwords.
     * BCrypt is used as it provides strong password hashing with automatic salt generation.
     * 
     * @return PasswordEncoder bean using BCrypt algorithm
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}