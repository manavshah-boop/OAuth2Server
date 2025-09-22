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

    @Test
    void findByEmail_ShouldReturnUser_WhenUserExists() {
        // Arrange
        User user = User.builder()
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .roles(Set.of(Role.ROLE_USER))
                .build();
        userRepository.save(user);

        // Act
        User found = userRepository.findByEmail("test@example.com").orElse(null);

        // Assert
        assertThat(found).isNotNull();
        assertThat(found.getEmail()).isEqualTo("test@example.com");
        assertThat(found.getRoles()).contains(Role.ROLE_USER);
    }

    @Test
    void existsByEmail_ShouldReturnTrue_WhenUserExists() {
        // Arrange
        User user = User.builder()
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .roles(Set.of(Role.ROLE_USER))
                .build();
        userRepository.save(user);

        // Act & Assert
        assertThat(userRepository.existsByEmail("test@example.com")).isTrue();
        assertThat(userRepository.existsByEmail("nonexistent@example.com")).isFalse();
    }
}