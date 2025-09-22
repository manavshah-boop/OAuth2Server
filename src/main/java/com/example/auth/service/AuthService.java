package com.example.auth.service;

import com.example.auth.domain.Role;
import com.example.auth.domain.User;
import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.SignupRequest;
import com.example.auth.dto.TokenResponse;
import com.example.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditService auditService;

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

        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .roles(Set.of(Role.ROLE_USER))
                .build();

        userRepository.save(user);

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
            
            auditService.logAuthEvent(
                user.getId(),
                AuditLog.AuditAction.LOGIN,
                "/auth/signup",
                "POST",
                AuditLog.AuditOutcome.ALLOW
            );

            return TokenResponse.of(jwtService.generateToken(authentication));
        } catch (Exception e) {
            auditService.logAuthEvent(
                user.getId(),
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
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );

            User user = userRepository.findByEmail(request.email())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            auditService.logAuthEvent(
                user.getId(),
                AuditLog.AuditAction.LOGIN,
                "/auth/login",
                "POST",
                AuditLog.AuditOutcome.ALLOW
            );

            return TokenResponse.of(jwtService.generateToken(authentication));
        } catch (BadCredentialsException e) {
            User user = userRepository.findByEmail(request.email()).orElse(null);
            auditService.logAuthEvent(
                user != null ? user.getId() : null,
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
}