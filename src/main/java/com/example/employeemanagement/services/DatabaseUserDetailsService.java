package com.example.employeemanagement.services;

import com.example.employeemanagement.entities.UserAccountEntity;
import com.example.employeemanagement.repositories.UserAccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public DatabaseUserDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }


    @Override
    public UserDetails loadUserByUsername(String username) {

        UserAccountEntity userAccountEntity = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + username));

        return User.withUsername(userAccountEntity.getUsername())
                .password(userAccountEntity.getPasswordHash())
                .roles(userAccountEntity.getRole().name())
                .build();
    }
}
