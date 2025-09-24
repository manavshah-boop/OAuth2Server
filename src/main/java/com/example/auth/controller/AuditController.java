package com.example.auth.controller;

import com.example.auth.domain.AuditLog;
import com.example.auth.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/audit")
@PreAuthorize("hasRole('ROLE_ADMIN')")
@Tag(name = "Audit", description = "Audit log endpoints (requires ROLE_ADMIN)")
public class AuditController {
    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/logs")
    @Operation(
        summary = "Get recent audit logs",
        description = "Returns a paginated list of audit logs. Requires ROLE_ADMIN.",
        security = @SecurityRequirement(name = "bearer-token")
    )
    public Page<AuditLog> getRecentLogs(
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 20) Pageable pageable) {
        return auditService.getRecentLogs(pageable);
    }

    @GetMapping("/logs/user/{userId}")
    @Operation(
        summary = "Get user-specific audit logs",
        description = "Returns a paginated list of audit logs for a specific user. Requires ROLE_ADMIN.",
        security = @SecurityRequirement(name = "bearer-token")
    )
    public Page<AuditLog> getUserLogs(
            @Parameter(description = "ID of the user to get logs for")
            @PathVariable UUID userId,
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 20) Pageable pageable) {
        return auditService.getUserLogs(userId, pageable);
    }
}