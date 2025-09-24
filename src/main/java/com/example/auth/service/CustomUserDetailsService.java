package com.example.auth.service;

import com.example.auth.domain.User;
import com.example.auth.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new org.springframework.security.core.userdetails.User(
                getUserEmail(user),
                getUserPasswordHash(user),
                getUserRoles(user).stream()
                        .map(role -> new SimpleGrantedAuthority(role.name()))
                        .collect(Collectors.toSet())
        );
    }

    private String getUserEmail(User user) {
        try {
            Field field = User.class.getDeclaredField("email");
            field.setAccessible(true);
            return (String) field.get(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to access user email", e);
        }
    }

    private String getUserPasswordHash(User user) {
        try {
            Field field = User.class.getDeclaredField("passwordHash");
            field.setAccessible(true);
            return (String) field.get(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to access user password hash", e);
        }
    }

    @SuppressWarnings("unchecked")
    private Set<com.example.auth.domain.Role> getUserRoles(User user) {
        try {
            Field field = User.class.getDeclaredField("roles");
            field.setAccessible(true);
            return (Set<com.example.auth.domain.Role>) field.get(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to access user roles", e);
        }
    }
}