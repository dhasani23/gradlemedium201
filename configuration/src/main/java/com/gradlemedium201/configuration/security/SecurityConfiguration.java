package com.gradlemedium201.configuration.security;

import com.gradlemedium201.configuration.properties.SecurityProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.filter.CorsFilter;

/**
 * Security configuration class handling authentication, authorization, and security filters.
 * Extends WebSecurityConfigurerAdapter to provide custom security configuration.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration extends WebSecurityConfigurerAdapter {

    private final SecurityProperties securityProperties;
    private final PasswordEncoder passwordEncoder;
    
    // TODO: Add UserDetailsService implementation for database-based authentication
    // private final UserDetailsService userDetailsService;
    
    // TODO: Add custom JWT filter for token-based authentication
    // private final JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Autowired
    public SecurityConfiguration(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
        this.passwordEncoder = passwordEncoder();
    }

    /**
     * Configures HTTP security settings including:
     * - CSRF protection
     * - CORS configuration
     * - Session management
     * - Authorization rules
     * - Authentication entry points
     * 
     * @param http HttpSecurity to configure
     * @throws Exception if configuration fails
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // CSRF configuration
        if (securityProperties.isCsrfEnabled()) {
            http.csrf();
        } else {
            http.csrf().disable();
        }
        
        // CORS configuration
        if (securityProperties.getCors().isEnabled()) {
            // TODO: Add CORS filter configuration
            // http.addFilterBefore(corsFilter(), CsrfFilter.class);
        }
        
        // Session management
        if (securityProperties.getSession().isStateless()) {
            http.sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        } else {
            http.sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(securityProperties.getSession().getMaxConcurrentSessions())
                .expiredUrl("/login?expired");
        }
        
        // Headers configuration
        http.headers()
            .contentSecurityPolicy("default-src 'self'; frame-src 'self' data:; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self' data:")
            .and()
            .referrerPolicy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
            .and()
            .frameOptions().deny()
            /* Permissions policy is not available in Spring Security 5.0.6
            .and()
            .permissionsPolicy().policy("camera=(), fullscreen=(self), geolocation=(), gyroscope=(), magnetometer=(), microphone=(), midi=(), payment=(), sync-xhr=()")
            */
            ;
        
        // Set require SSL if configured
        if (securityProperties.getAuthentication().isRequireSsl()) {
            http.requiresChannel().anyRequest().requiresSecure();
        }
        
        // Authorization rules
        http.authorizeRequests()
            .antMatchers(securityProperties.getAuthentication().getPermitAllEndpoints()).permitAll()
            .antMatchers(securityProperties.getIgnoredPaths()).permitAll()
            .antMatchers("/api/admin/**").hasRole("ADMIN")
            .antMatchers("/api/management/**").hasRole("MANAGER")
            .anyRequest().authenticated();
        
        // FIXME: Add JWT token filter before UsernamePasswordAuthenticationFilter
        // http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        // Form login configuration (may be disabled in fully stateless applications)
        if (!securityProperties.getSession().isStateless()) {
            http.formLogin()
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard")
                .failureUrl("/login?error=true")
                .permitAll()
                .and()
                .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .deleteCookies("JSESSIONID")
                .permitAll();
        }
        
        // Exception handling
        http.exceptionHandling()
            .accessDeniedPage("/error/403");
    }
    
    /**
     * Configures web security to ignore certain paths completely
     * (not even applying the filter chain).
     *
     * @param web WebSecurity to configure
     */
    @Override
    public void configure(WebSecurity web) {
        web.ignoring()
           .antMatchers(
               "/swagger-ui/**",
               "/v3/api-docs/**",
               "/h2-console/**",
               "/favicon.ico",
               "/**/*.png",
               "/**/*.gif",
               "/**/*.svg",
               "/**/*.jpg",
               "/**/*.html",
               "/**/*.css",
               "/**/*.js");
    }
    
    /**
     * Creates password encoder bean for secure password handling.
     * Uses BCrypt encoding with appropriate strength.
     * 
     * @return the password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
    
    /**
     * Creates authentication manager bean that can be used for manual
     * authentication in services.
     * 
     * @return the authentication manager
     * @throws Exception if bean creation fails
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManager() throws Exception {
        return super.authenticationManager();
    }
    
    /**
     * Configures authentication with user details service and password encoder.
     * 
     * @param auth AuthenticationManagerBuilder to configure
     * @throws Exception if configuration fails
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        // TODO: Replace with actual UserDetailsService
        // auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
        
        // For development/testing purposes only - remove in production
        auth.inMemoryAuthentication()
            .withUser("admin")
            .password(passwordEncoder.encode("admin"))
            .roles("ADMIN", "USER")
            .and()
            .withUser("user")
            .password(passwordEncoder.encode("user"))
            .roles("USER");
    }
}