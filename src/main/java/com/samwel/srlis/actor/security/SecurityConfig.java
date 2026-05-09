package com.samwel.srlis.actor.security;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    // Constructor required for injecting CustomUserDetailsService
    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    // Must be provided so Spring Security can encode and compare passwords
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Configure Concurrent Sessions and Session Management components
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    /**
     * Configures the DAO Authentication Provider.
     * This tells Spring Security to use our CustomUserDetailsService and PasswordEncoder.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(bCryptPasswordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authenticationProvider(authenticationProvider())

                // 1. AUTHORIZATION RULES
                .authorizeHttpRequests(authorize -> authorize
                        // Added "/assets/**" to allow the logo and other images to load before login
                        .requestMatchers("/","/public/**","/assets/**", "/css/**", "/js/**", "/register",
                                "/actors/users/create-account/**",
                                "/actors/users/reset-password",
                                "/actors/users/reset-password/confirm" ).permitAll()
                        // Ensure proper role/authority prefixing (typically ROLE_ for roles)
                        .requestMatchers("/admin/**").hasAuthority("Admin")
                        .anyRequest().authenticated()
                )

                // 2. FORM LOGIN (Enables Session Creation)
                .formLogin(form -> form
                        .loginPage("/admin/login")
                        .loginProcessingUrl("/admin/login") // POST URL for authentication submission
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/admin/login?error")
                        .permitAll()
                )

                // 3. SESSION MANAGEMENT (Concurrent Sessions)
                .sessionManagement(session -> session
                        .sessionFixation().migrateSession()
                        .maximumSessions(1) // Limit to one active session per user
                        .maxSessionsPreventsLogin(true) // New login fails if max sessions reached
                        .expiredUrl("/admin/login?expired")
                )
                // Ensure Request Cache is NOT explicitly disabled
                .requestCache(requestCache -> requestCache.requestCache(new HttpSessionRequestCache()))

                // 4. LOGOUT
                .logout(logout -> logout
                        .logoutUrl("/public") // URL to trigger logout (should be POST)
                        .logoutSuccessUrl("/public?logout") // Redirect after successful logout
                        .permitAll()
                );
        // NOTE: CSRF is enabled by default and requires the CSRF token in POST forms............
        return http.build();
    }
}