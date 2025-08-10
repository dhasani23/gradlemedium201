package com.gradlemedium201.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Security configuration for authentication and authorization.
 * This class configures authentication, authorization rules, CORS settings, 
 * and various security features for the application.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    /**
     * List of allowed CORS origins for the application.
     */
    private List<String> corsAllowedOrigins;
    
    /**
     * Constructor for SecurityConfig class.
     * 
     * @param corsAllowedOrigins List of allowed CORS origins injected from application properties
     */
    public SecurityConfig(@Value("${security.cors.allowed-origins:http://localhost:3000,http://localhost:8080}") 
                         String[] corsOrigins) {
        this.corsAllowedOrigins = Arrays.asList(corsOrigins);
    }
    
    /**
     * Configures HTTP security for the application.
     * 
     * @param http HttpSecurity object to be configured
     * @throws Exception if configuration fails
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors().and()
            .csrf().disable()  // FIXME: Enable CSRF protection in production
            .authorizeRequests()
                .antMatchers("/api/public/**").permitAll()
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/h2-console/**").permitAll()  // For development only
                .anyRequest().authenticated()
                .and()
            .headers()
                .frameOptions()
                .sameOrigin()  // Needed for H2 console
                .and()
            .formLogin()
                .loginPage("/login")
                .permitAll()
                .and()
            .logout()
                .permitAll();
                
        // TODO: Add JWT filter for token-based authentication
    }
    
    /**
     * Configures authentication manager with user details service and password encoder.
     * 
     * @param auth AuthenticationManagerBuilder to configure
     * @throws Exception if configuration fails
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.inMemoryAuthentication()
            .withUser("admin")
            .password(passwordEncoder().encode("admin"))
            .roles("ADMIN");
            
        // TODO: Replace with UserDetailsService implementation
    }
    
    /**
     * Creates BCrypt password encoder bean.
     * 
     * @return BCryptPasswordEncoder instance for secure password hashing
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);  // Strength of 12 provides good security
    }
    
    /**
     * Configures CORS settings for the application.
     * 
     * @return CorsConfigurationSource with configured CORS settings
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(corsAllowedOrigins);
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setExposedHeaders(Arrays.asList("X-Auth-Token", "X-Total-Count"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    /**
     * Creates authentication manager bean.
     * 
     * @return AuthenticationManager for handling authentication requests
     * @throws Exception if bean creation fails
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManager() throws Exception {
        return super.authenticationManager();
    }
}