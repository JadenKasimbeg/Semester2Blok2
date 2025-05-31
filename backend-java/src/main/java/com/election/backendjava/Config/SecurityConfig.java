package com.election.backendjava.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disable CSRF for development
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/users/register",
                                "/users/login",
                                "/compare/**",
                                "/national/**",
                                "/province/**",
                                "/residence/**",
                                "/municipality/**"
                        ).permitAll() // ⬅️ Allow public access
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
