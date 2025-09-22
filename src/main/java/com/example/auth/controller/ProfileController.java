package com.example.auth.controller;

import com.example.auth.domain.User;
import com.example.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "Endpoints for accessing user profile information")
public class ProfileController {
    private final AuthService authService;

    @GetMapping
    @Operation(
        summary = "Get current user profile",
        description = "Returns the profile information of the currently authenticated user",
        security = @SecurityRequirement(name = "bearer-token")
    )
    public User getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }
}