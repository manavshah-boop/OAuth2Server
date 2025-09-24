package com.example.auth.repository;

import com.example.auth.domain.Role;
import com.example.auth.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User createTestUser() {
        try {
            User user = new User();
            
            // Set email using reflection
            java.lang.reflect.Field emailField = User.class.getDeclaredField("email");
            emailField.setAccessible(true);
            emailField.set(user, "test@example.com");
            
            // Set password hash using reflection
            java.lang.reflect.Field passwordField = User.class.getDeclaredField("passwordHash");
            passwordField.setAccessible(true);
            passwordField.set(user, "hashedPassword");
            
            // Set roles using reflection
            java.lang.reflect.Field rolesField = User.class.getDeclaredField("roles");
            rolesField.setAccessible(true);
            rolesField.set(user, Set.of(Role.ROLE_USER));
            
            return user;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test user", e);
        }
    }

    private String getUserEmail(User user) {
        try {
            java.lang.reflect.Field field = User.class.getDeclaredField("email");
            field.setAccessible(true);
            return (String) field.get(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get user email", e);
        }
    }

    private Set<Role> getUserRoles(User user) {
        try {
            java.lang.reflect.Field field = User.class.getDeclaredField("roles");
            field.setAccessible(true);
            return (Set<Role>) field.get(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get user roles", e);
        }
    }

    @Test
    void findByEmail_ShouldReturnUser_WhenUserExists() {
        // Arrange
        User user = createTestUser();
        userRepository.save(user);

        // Act
        User found = userRepository.findByEmail("test@example.com").orElse(null);

        // Assert
        assertThat(found).isNotNull();
        assertThat(getUserEmail(found)).isEqualTo("test@example.com");
        assertThat(getUserRoles(found)).contains(Role.ROLE_USER);
    }

    @Test
    void existsByEmail_ShouldReturnTrue_WhenUserExists() {
        // Arrange
        User user = createTestUser();
        userRepository.save(user);

        // Act & Assert
        assertThat(userRepository.existsByEmail("test@example.com")).isTrue();
        assertThat(userRepository.existsByEmail("nonexistent@example.com")).isFalse();
    }
}