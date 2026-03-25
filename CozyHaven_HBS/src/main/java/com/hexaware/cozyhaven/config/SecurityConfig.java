package com.hexaware.cozyhaven.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.hexaware.cozyhaven.filter.JwtFilter;
import com.hexaware.cozyhaven.service.HotelUserDetailService;

import jakarta.servlet.DispatcherType;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter authFilter;

    @Bean
    public UserDetailsService userDetailsService() {
        // Points to your specific CozyHaven user service
        return new HotelUserDetailService();
    }

    @Bean
    public SecurityFilterChain getSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
        		.cors(cors -> cors.configurationSource(request -> {
                    var corsConfiguration = new org.springframework.web.cors.CorsConfiguration();
                    corsConfiguration.setAllowedOrigins(java.util.List.of("http://localhost:5173"));
                    corsConfiguration.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                    corsConfiguration.setAllowedHeaders(java.util.List.of("*"));
                    corsConfiguration.setAllowCredentials(true);
                    return corsConfiguration;
                }))
            // 1. Disable CSRF for stateless API
            .csrf(csrf -> csrf.disable())
            
            // 2. Configure Authorization Rules
            .authorizeHttpRequests(auth -> auth
            		.requestMatchers("/api/**").permitAll()
//                .requestMatchers("/api/users/register", "/api/users/login").permitAll()
//                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
//                .requestMatchers("/api/hotels/all","/api/rooms/**","/api/bookings/user/**").hasRole("USER")
//                .requestMatchers("/api/hotels/**","/api/rooms/**").hasRole("OWNER")
//                .requestMatchers("/api/users/**","/api/hotels/**","/api/rooms/**","/api/bookings/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            
            // 3. Configure Session Management
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // 4. Set up the Provider and Filter
//            .authenticationProvider(authenticationProvider())
//            .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
            
            .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService());
        
        
        provider.setPasswordEncoder(passwordEncoder());
        
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}