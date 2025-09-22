package com.example.auth.service;

import com.example.auth.domain.AuditLog;
import com.example.auth.domain.Role;
import com.example.auth.domain.User;
import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.SignupRequest;
import com.example.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AuthService authService;

    @Test
    void signup_ShouldLogSuccessfulAttempt() {
        // Arrange
        SignupRequest request = new SignupRequest("test@example.com", "password");
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashedPassword");
        when(userRepository.save(any())).thenReturn(User.builder().id(UUID.randomUUID()).build());
        when(authenticationManager.authenticate(any())).thenReturn(
            new UsernamePasswordAuthenticationToken("test@example.com", "password")
        );

        // Act
        authService.signup(request);

        // Assert
        verify(auditService).logAuthEvent(
            any(UUID.class),
            eq(AuditLog.AuditAction.LOGIN),
            eq("/auth/signup"),
            eq("POST"),
            eq(AuditLog.AuditOutcome.ALLOW)
        );
    }

    @Test
    void login_ShouldLogFailedAttempt() {
        // Arrange
        LoginRequest request = new LoginRequest("test@example.com", "wrongpassword");
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .build();
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        // Act & Assert
        try {
            authService.login(request);
        } catch (BadCredentialsException ignored) {}

        // Assert
        verify(auditService).logAuthEvent(
            eq(user.getId()),
            eq(AuditLog.AuditAction.LOGIN),
            eq("/auth/login"),
            eq("POST"),
            eq(AuditLog.AuditOutcome.DENY)
        );
    }
}