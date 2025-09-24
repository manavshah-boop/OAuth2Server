package com.example.auth.controller;

import com.example.auth.domain.User;
import com.example.auth.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ROLE_ADMIN')")
@Tag(name = "Admin", description = "Administrative endpoints (requires ROLE_ADMIN)")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    @Operation(
        summary = "List all users",
        description = "Returns a list of all users in the system. Requires ROLE_ADMIN.",
        security = @SecurityRequirement(name = "bearer-token")
    )
    public List<User> getAllUsers() {
        return adminService.getAllUsers();
    }
}