package com.example.employeemanagement;

import com.example.employeemanagement.entities.UserAccountEntity;
import com.example.employeemanagement.enums.UserRole;
import com.example.employeemanagement.repositories.UserAccountRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserAccountInitializer {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    ApplicationRunner createInitialUsers(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            createUserIfMissing(
                    userAccountRepository,
                    passwordEncoder,
                    "admin",
                    "APP_USER_PASSWORD",
                    UserRole.ADMIN);

            createUserIfMissing(
                    userAccountRepository,
                    passwordEncoder,
                    "viewer",
                    "VIEWER_PASSWORD",
                    UserRole.VIEWER);
        };
    }

    private void createUserIfMissing(
            UserAccountRepository repository,
            PasswordEncoder passwordEncoder,
            String username,
            String passwordVariable,
            UserRole role) {
        if (repository.findByUsername(username).isEmpty()) {
            String rawPassword = System.getenv(passwordVariable);
            if (rawPassword == null || rawPassword.isBlank()) {
                throw new IllegalStateException(
                        "Set the " + passwordVariable + " environment variable");
            }
            repository.save(new UserAccountEntity(username, passwordEncoder.encode(rawPassword), role));
        }
    }
}
