package com.example.auth.service;

import com.example.auth.config.JwtProperties;
import com.example.auth.domain.Role;
import com.example.auth.domain.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {
    private JwtService jwtService;
    private JwtProperties jwtProperties;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setSecret("8B45EF3D237C4F3087649AA85B184DBFA7156C359A4E4D89C0C5AA243DDED8F3");
        jwtProperties.setIssuer("test-issuer");
        jwtProperties.setExpirationMinutes(60);
        jwtService = new JwtService(jwtProperties);
    }

    @Test
    void generateTokenAndValidate() {
        // Arrange
        User user = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .roles(Set.of(Role.ROLE_USER))
                .build();

        Authentication auth = new UsernamePasswordAuthenticationToken(
                user,
                null,
                Set.of(new SimpleGrantedAuthority(Role.ROLE_USER.name()))
        );

        // Act
        String token = jwtService.generateToken(auth);
        Claims claims = jwtService.validateTokenAndGetClaims(token);

        // Assert
        assertThat(claims.getSubject()).isEqualTo(user.getId().toString());
        assertThat(claims.get("email", String.class)).isEqualTo(user.getEmail());
        assertThat(claims.getIssuer()).isEqualTo(jwtProperties.getIssuer());
        assertThat(claims.get("authorities", String.class)).contains(Role.ROLE_USER.name());
    }
}