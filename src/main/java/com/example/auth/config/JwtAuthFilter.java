package com.example.auth.config;

import com.example.auth.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final AuditService auditService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = extractJwtFromRequest(request);
            if (jwt != null) {
                Claims claims = jwtService.validateTokenAndGetClaims(jwt);
                setupSpringAuthentication(claims, request);
                
                auditService.logAuthEvent(
                    UUID.fromString(claims.getSubject()),
                    AuditLog.AuditAction.AUTHORIZE,
                    request.getRequestURI(),
                    request.getMethod(),
                    AuditLog.AuditOutcome.ALLOW
                );
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage());
            
            // Only log failed auth attempts for protected endpoints
            if (!request.getRequestURI().startsWith("/auth/")) {
                auditService.logAuthEvent(
                    null,
                    AuditLog.AuditAction.AUTHORIZE,
                    request.getRequestURI(),
                    request.getMethod(),
                    AuditLog.AuditOutcome.DENY
                );
            }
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

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                claims.getSubject(),
                null,
                authorities
        );
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}