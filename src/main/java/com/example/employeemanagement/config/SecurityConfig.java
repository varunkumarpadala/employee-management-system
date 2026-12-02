package com.example.employeemanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
//@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws
            Exception {
        http.authorizeHttpRequests(
                authorizeRequests -> authorizeRequests
                        .requestMatchers(HttpMethod.GET, "/api/employees/**",
                                "/api/departments/**")
                        .authenticated()
                        .requestMatchers("/api/employees/**", "/api/departments/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/email/test")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/admin/batch/employee-import")
                        .hasRole("ADMIN")
                        .anyRequest().authenticated()
        ).csrf(csrf -> csrf.disable()).httpBasic(basic -> {});

        return http.build();
    }
}