package com.example.auth.repository;

import com.example.auth.domain.AuditLog;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class AuditLogRepositoryTest {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void findAllByOrderByCreatedAtDesc_ShouldReturnPagedResults() {
        // Arrange
        UUID userId = UUID.randomUUID();
        AuditLog log1 = createAuditLog(userId, Instant.now());
        AuditLog log2 = createAuditLog(userId, Instant.now().plusSeconds(1));
        auditLogRepository.save(log1);
        auditLogRepository.save(log2);

        // Act
        Page<AuditLog> result = auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 10));

        // Assert
        assertThat(result.getContent()).hasSize(2);
        assertThat((Instant)getAuditLogField(result.getContent().get(0), "createdAt"))
                .isAfterOrEqualTo((Instant)getAuditLogField(result.getContent().get(1), "createdAt"));
    }

    @Test
    void findByUserIdOrderByCreatedAtDesc_ShouldReturnUserSpecificLogs() {
        // Arrange
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        auditLogRepository.save(createAuditLog(userId1, Instant.now()));
        auditLogRepository.save(createAuditLog(userId2, Instant.now()));

        // Act
        Page<AuditLog> result = auditLogRepository.findByUserIdOrderByCreatedAtDesc(
                userId1, PageRequest.of(0, 10));

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(getAuditLogField(result.getContent().get(0), "userId")).isEqualTo(userId1);
    }

    private AuditLog createAuditLog(UUID userId, Instant createdAt) {
        try {
            AuditLog auditLog = new AuditLog();
            // Use reflection to set fields
            setAuditLogField(auditLog, "userId", userId);
            setAuditLogField(auditLog, "action", AuditLog.AuditAction.LOGIN);
            setAuditLogField(auditLog, "resource", "/auth/login");
            setAuditLogField(auditLog, "method", "POST");
            setAuditLogField(auditLog, "outcome", AuditLog.AuditOutcome.ALLOW);
            setAuditLogField(auditLog, "createdAt", createdAt);
            return auditLog;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test audit log", e);
        }
    }

    private void setAuditLogField(AuditLog auditLog, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = AuditLog.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(auditLog, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field: " + fieldName, e);
        }
    }

    private Object getAuditLogField(AuditLog auditLog, String fieldName) {
        try {
            java.lang.reflect.Field field = AuditLog.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(auditLog);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get field: " + fieldName, e);
        }
    }
}