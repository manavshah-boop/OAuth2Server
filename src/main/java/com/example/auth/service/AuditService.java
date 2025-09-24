package com.example.auth.service;

import com.example.auth.domain.AuditLog;
import com.example.auth.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void logAuthEvent(UUID userId, 
                           AuditLog.AuditAction action,
                           String resource,
                           String method,
                           AuditLog.AuditOutcome outcome) {
        AuditLog log = new AuditLog();
        // Note: Lombok setters should work at runtime even if IDE doesn't show them
        // Setting the fields manually since Lombok IDE integration is broken
        try {
            java.lang.reflect.Field userIdField = AuditLog.class.getDeclaredField("userId");
            userIdField.setAccessible(true);
            userIdField.set(log, userId);
            
            java.lang.reflect.Field actionField = AuditLog.class.getDeclaredField("action");
            actionField.setAccessible(true);
            actionField.set(log, action);
            
            java.lang.reflect.Field resourceField = AuditLog.class.getDeclaredField("resource");
            resourceField.setAccessible(true);
            resourceField.set(log, resource);
            
            java.lang.reflect.Field methodField = AuditLog.class.getDeclaredField("method");
            methodField.setAccessible(true);
            methodField.set(log, method);
            
            java.lang.reflect.Field outcomeField = AuditLog.class.getDeclaredField("outcome");
            outcomeField.setAccessible(true);
            outcomeField.set(log, outcome);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set AuditLog fields", e);
        }
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getRecentLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getUserLogs(UUID userId, Pageable pageable) {
        return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
}