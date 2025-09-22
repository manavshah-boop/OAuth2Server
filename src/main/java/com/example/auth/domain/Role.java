package com.example.auth.domain;

/**
 * Represents the possible roles a user can have in the system.
 * These roles are used for role-based access control (RBAC).
 */
public enum Role {
    ROLE_USER,    // Standard user with basic access
    ROLE_ADMIN    // Administrator with elevated privileges
}