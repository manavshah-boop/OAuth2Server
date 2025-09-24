package com.example.auth.aspect;

import com.example.auth.domain.AuditLog;
import com.example.auth.domain.User;
import com.example.auth.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

@Aspect
@Component
public class AuditAspect {
    private final AuditService auditService;

    public AuditAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    @Around("@annotation(org.springframework.security.access.prepost.PreAuthorize)")
    public Object auditAuthorization(ProceedingJoinPoint joinPoint) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String resource = request.getRequestURI();
        String method = request.getMethod();
        UUID userId = null;

        if (auth != null && auth.getPrincipal() instanceof User) {
            userId = getUserId((User) auth.getPrincipal());
        }

        try {
            Object result = joinPoint.proceed();
            auditService.logAuthEvent(userId, AuditLog.AuditAction.AUTHORIZE, resource, method, AuditLog.AuditOutcome.ALLOW);
            return result;
        } catch (Exception e) {
            auditService.logAuthEvent(userId, AuditLog.AuditAction.AUTHORIZE, resource, method, AuditLog.AuditOutcome.DENY);
            throw e;
        }
    }

    private UUID getUserId(User user) {
        try {
            java.lang.reflect.Field field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            UUID userId = (UUID) field.get(user);
            if (userId != null) {
                return userId;
            }
            throw new RuntimeException("User ID is null");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to get user ID", e);
        }
    }
}