package com.example.auth.controller;

import com.example.auth.domain.AuditLog;
import com.example.auth.service.AuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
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
class AuditControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getRecentLogs_ShouldReturnLogs_WhenAdmin() throws Exception {
        // Arrange
        AuditLog log = AuditLog.builder()
                .id(UUID.randomUUID())
                .action(AuditLog.AuditAction.LOGIN)
                .outcome(AuditLog.AuditOutcome.ALLOW)
                .build();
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
    @WithMockUser(roles = "ADMIN")
    void getUserLogs_ShouldReturnUserSpecificLogs_WhenAdmin() throws Exception {
        // Arrange
        UUID userId = UUID.randomUUID();
        AuditLog log = AuditLog.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .action(AuditLog.AuditAction.LOGIN)
                .outcome(AuditLog.AuditOutcome.ALLOW)
                .build();
        when(auditService.getUserLogs(eq(userId), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(log)));

        // Act & Assert
        mockMvc.perform(get("/admin/audit/logs/user/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userId").value(userId.toString()));
    }
}