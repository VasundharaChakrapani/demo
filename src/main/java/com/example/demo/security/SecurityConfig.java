package com.example.demo.security;


import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Define users in-memory
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User
                .withUsername("admin")
                .password("{noop}admin123") // {noop} means no password encoder (plain text)
                .roles("ADMIN")
                .build();

        UserDetails user = User
                .withUsername("user")
                .password("{noop}user123")
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    // Security rules
    @Bean
   
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            // ADMIN-only endpoints
            .requestMatchers("/api/vendors/add", 
                           "/api/budget-requests/all", 
                           "/api/budget-requests/*/allocate",
                           "/api/budget-requests/*/approve", 
                           "/api/budget-requests/*/reject").hasRole("ADMIN")
            
            // Public endpoints (no auth required)
            .requestMatchers("/api/budget-requests/submit", 
                           "/api/budget-requests/vendors/*").permitAll()
            
            // Everything else requires authentication
            //.anyRequest().authenticated()
        )
        .httpBasic(withDefaults());
    
    return http.build();
}
}
