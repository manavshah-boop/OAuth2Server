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
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;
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
    private AuditService auditService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void signup_ShouldLogSuccessfulAttempt() {
        // Arrange
        SignupRequest request = new SignupRequest("test@example.com", "password");
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashedPassword");
        when(userRepository.save(any())).thenReturn(createTestUser());
        when(jwtService.generateTokenForUser(any())).thenReturn("jwt-token");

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
        User user = createTestUser();
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(any(), any())).thenReturn(false);

        // Act & Assert
        try {
            authService.login(request);
        } catch (BadCredentialsException ignored) {}

        // Assert - expect 2 calls because it logs once for password mismatch and once in catch block
        verify(auditService, times(2)).logAuthEvent(
            eq(getUserId(user)),
            eq(AuditLog.AuditAction.LOGIN),
            eq("/auth/login"),
            eq("POST"),
            eq(AuditLog.AuditOutcome.DENY)
        );
    }

    private User createTestUser() {
        try {
            User user = new User();
            // Use reflection to set fields
            setUserField(user, "id", UUID.randomUUID());
            setUserField(user, "email", "test@example.com");
            setUserField(user, "passwordHash", "hashedPassword");
            setUserField(user, "roles", Set.of(Role.ROLE_USER));
            return user;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test user", e);
        }
    }

    private void setUserField(User user, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = User.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(user, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field: " + fieldName, e);
        }
    }

    private UUID getUserId(User user) {
        try {
            java.lang.reflect.Field field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            return (UUID) field.get(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get user ID", e);
        }
    }
}