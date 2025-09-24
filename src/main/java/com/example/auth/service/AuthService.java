package com.example.auth.service;

import com.example.auth.domain.AuditLog;
import com.example.auth.domain.Role;
import com.example.auth.domain.User;
import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.SignupRequest;
import com.example.auth.dto.TokenResponse;
import com.example.auth.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, 
                      JwtService jwtService, AuthenticationManager authenticationManager, 
                      AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.auditService = auditService;
    }

    @Transactional
    public TokenResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            auditService.logAuthEvent(
                null,
                AuditLog.AuditAction.LOGIN,
                "/auth/signup",
                "POST",
                AuditLog.AuditOutcome.DENY
            );
            throw new IllegalArgumentException("Email already registered");
        }

        User user = userRepository.save(createUser(request.email(), 
                                                    passwordEncoder.encode(request.password()), 
                                                    Set.of(Role.ROLE_USER)));

        try {
            auditService.logAuthEvent(
                getUserId(user),
                AuditLog.AuditAction.LOGIN,
                "/auth/signup",
                "POST",
                AuditLog.AuditOutcome.ALLOW
            );

            return TokenResponse.of(jwtService.generateTokenForUser(user));
        } catch (Exception e) {
            auditService.logAuthEvent(
                getUserId(user),
                AuditLog.AuditAction.LOGIN,
                "/auth/signup",
                "POST",
                AuditLog.AuditOutcome.DENY
            );
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        try {
            // Manual authentication to avoid AuthenticationManager circular dependency
            User user = userRepository.findByEmail(request.email())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if (!passwordEncoder.matches(request.password(), getPasswordHash(user))) {
                auditService.logAuthEvent(
                    getUserId(user),
                    AuditLog.AuditAction.LOGIN,
                    "/auth/login",
                    "POST",
                    AuditLog.AuditOutcome.DENY
                );
                throw new BadCredentialsException("Invalid credentials");
            }

            auditService.logAuthEvent(
                getUserId(user),
                AuditLog.AuditAction.LOGIN,
                "/auth/login",
                "POST",
                AuditLog.AuditOutcome.ALLOW
            );

            return TokenResponse.of(jwtService.generateTokenForUser(user));
        } catch (Exception e) {
            User user = userRepository.findByEmail(request.email()).orElse(null);
            auditService.logAuthEvent(
                user != null ? getUserId(user) : null,
                AuditLog.AuditAction.LOGIN,
                "/auth/login",
                "POST",
                AuditLog.AuditOutcome.DENY
            );
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    private User createUser(String email, String passwordHash, Set<Role> roles) {
        User user = new User();
        try {
            // Using reflection since Lombok setters might not be visible in IDE
            java.lang.reflect.Field emailField = User.class.getDeclaredField("email");
            emailField.setAccessible(true);
            emailField.set(user, email);
            
            java.lang.reflect.Field passwordField = User.class.getDeclaredField("passwordHash");
            passwordField.setAccessible(true);
            passwordField.set(user, passwordHash);
            
            java.lang.reflect.Field rolesField = User.class.getDeclaredField("roles");
            rolesField.setAccessible(true);
            rolesField.set(user, roles);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create User object", e);
        }
        return user;
    }

    private UUID getUserId(User user) {
        try {
            java.lang.reflect.Field idField = User.class.getDeclaredField("id");
            idField.setAccessible(true);
            return (UUID) idField.get(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get user ID", e);
        }
    }

    private String getPasswordHash(User user) {
        try {
            java.lang.reflect.Field passwordField = User.class.getDeclaredField("passwordHash");
            passwordField.setAccessible(true);
            return (String) passwordField.get(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get password hash", e);
        }
    }
}