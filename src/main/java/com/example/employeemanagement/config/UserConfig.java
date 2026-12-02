//package com.example.employeemanagement.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.provisioning.InMemoryUserDetailsManager;
//
//@Configuration
//public class UserConfig {
//
//    @Bean
//    PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    @Bean
//    UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
//        UserDetails admin = User.builder()
//                .username("admin")
//                .password(passwordEncoder.encode(System.getenv("APP_USER_PASSWORD")))
//                .roles("ADMIN")
//                .build();
//        UserDetails viewer = User.builder()
//                .username("viewer")
//                .password(passwordEncoder.encode(System.getenv("VIEWER_PASSWORD")))
//                .roles("VIEWER")
//                .build();
//
//        return new InMemoryUserDetailsManager(admin, viewer);
//    }
//}
//