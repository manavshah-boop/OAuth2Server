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
        assertThat(result.getContent().get(0).getCreatedAt())
                .isAfterOrEqualTo(result.getContent().get(1).getCreatedAt());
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
        assertThat(result.getContent().get(0).getUserId()).isEqualTo(userId1);
    }

    private AuditLog createAuditLog(UUID userId, Instant createdAt) {
        return AuditLog.builder()
                .userId(userId)
                .action(AuditLog.AuditAction.LOGIN)
                .resource("/auth/login")
                .method("POST")
                .outcome(AuditLog.AuditOutcome.ALLOW)
                .createdAt(createdAt)
                .build();
    }
}