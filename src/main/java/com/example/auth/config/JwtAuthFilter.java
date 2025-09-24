package com.example.auth.config;

import com.example.auth.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(JwtAuthFilter.class);
    @org.springframework.beans.factory.annotation.Autowired
    private JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        log.info("JWT Filter processing request: {} {}", request.getMethod(), request.getRequestURI());
        try {
            String jwt = extractJwtFromRequest(request);
            log.info("Extracted JWT: {}", jwt != null ? "Present" : "Not found");
            if (jwt != null) {
                Claims claims = jwtService.validateTokenAndGetClaims(jwt);
                log.info("JWT validated successfully, subject: {}, email: {}", claims.getSubject(), claims.get("email"));
                setupSpringAuthentication(claims, request);
                log.info("Authentication set in SecurityContext");
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage(), e);
        }
        filterChain.doFilter(request, response);
    }

    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private void setupSpringAuthentication(Claims claims, HttpServletRequest request) {
        Collection<SimpleGrantedAuthority> authorities = claims.get("authorities") != null ?
                Arrays.stream(claims.get("authorities").toString().split(","))
                        .map(SimpleGrantedAuthority::new)
                        .toList() :
                Collections.emptyList();

        // Use email as principal so ProfileController can find user by email
        String email = claims.get("email", String.class);
        
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                email != null ? email : claims.getSubject(),
                null,
                authorities
        );
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}