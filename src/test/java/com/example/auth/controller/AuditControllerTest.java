package com.example.auth.controller;

import com.example.auth.domain.AuditLog;
import com.example.auth.service.AuditService;
import com.example.auth.config.JwtProperties;
import com.example.auth.config.SecurityConfig;
import com.example.auth.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuditController.class)
@Import({SecurityConfig.class, JwtService.class, JwtProperties.class})
@ActiveProfiles("test")
class AuditControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getRecentLogs_ShouldReturnLogs_WhenAdmin() throws Exception {
        // Arrange
        AuditLog log = createTestAuditLog(UUID.randomUUID(), null, AuditLog.AuditAction.LOGIN, 
            AuditLog.AuditOutcome.ALLOW, "auth", "POST");
        when(auditService.getRecentLogs(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(log)));

        // Act & Assert
        mockMvc.perform(get("/admin/audit/logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].action").value("LOGIN"))
                .andExpect(jsonPath("$.content[0].outcome").value("ALLOW"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getRecentLogs_ShouldReturn403_WhenNotAdmin() throws Exception {
        mockMvc.perform(get("/admin/audit/logs"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getRecentLogs_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/admin/audit/logs"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserLogs_ShouldReturnUserSpecificLogs_WhenAdmin() throws Exception {
        // Arrange
        UUID userId = UUID.randomUUID();
        AuditLog log = createTestAuditLog(UUID.randomUUID(), userId, AuditLog.AuditAction.LOGIN,
            AuditLog.AuditOutcome.ALLOW, "auth", "POST");
        when(auditService.getUserLogs(eq(userId), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(log)));

        // Act & Assert
        mockMvc.perform(get("/admin/audit/logs/user/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userId").value(userId.toString()));
    }

    private AuditLog createTestAuditLog(UUID id, UUID userId, AuditLog.AuditAction action,
                                      AuditLog.AuditOutcome outcome, String resource, String method) {
        try {
            AuditLog auditLog = new AuditLog();
            
            // Set id using reflection
            java.lang.reflect.Field idField = AuditLog.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(auditLog, id);
            
            // Set userId using reflection
            if (userId != null) {
                java.lang.reflect.Field userIdField = AuditLog.class.getDeclaredField("userId");
                userIdField.setAccessible(true);
                userIdField.set(auditLog, userId);
            }
            
            // Set action using reflection
            java.lang.reflect.Field actionField = AuditLog.class.getDeclaredField("action");
            actionField.setAccessible(true);
            actionField.set(auditLog, action);
            
            // Set outcome using reflection
            java.lang.reflect.Field outcomeField = AuditLog.class.getDeclaredField("outcome");
            outcomeField.setAccessible(true);
            outcomeField.set(auditLog, outcome);
            
            // Set resource using reflection
            java.lang.reflect.Field resourceField = AuditLog.class.getDeclaredField("resource");
            resourceField.setAccessible(true);
            resourceField.set(auditLog, resource);
            
            // Set method using reflection
            java.lang.reflect.Field methodField = AuditLog.class.getDeclaredField("method");
            methodField.setAccessible(true);
            methodField.set(auditLog, method);
            
            return auditLog;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test audit log", e);
        }
    }
}