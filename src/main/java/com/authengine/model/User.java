package com.authengine.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a registered user in the system.
 * Maps directly to the 'users' table in the database.
 */
public class User {

    private int id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String status;          // ACTIVE, INACTIVE, LOCKED, PENDING
    private int failedAttempts;
    private LocalDateTime lockedUntil;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private int createdBy;

    // Roles assigned to this user (loaded from user_roles table)
    private List<Role> roles = new ArrayList<>();

    // Permissions assigned to this user (loaded from user_permissions table)
    private List<Permission> permissions = new ArrayList<>();

    // ── Constructors ──────────────────────────────────────────

    public User() {}

    // Used when registering a new user
    public User(String fullName, String email, String passwordHash) {
        this.fullName     = fullName;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.status       = "ACTIVE";
        this.failedAttempts = 0;
    }

    // ── Helper methods ────────────────────────────────────────

    /**
     * Returns true if the user account is currently active and not locked.
     */
    public boolean isActive() {
        return "ACTIVE".equals(this.status);
    }

    /**
     * Returns true if the account is locked AND the lock time has not expired.
     */
    public boolean isLocked() {
        if (!"LOCKED".equals(this.status)) return false;
        if (this.lockedUntil == null) return true;
        return LocalDateTime.now().isBefore(this.lockedUntil);
    }

    /**
     * Checks if this user has a specific role by name.
     * Example: user.hasRole("ADMIN")
     */
    public boolean hasRole(String roleName) {
        for (Role role : roles) {
            if (role.getRoleName().equalsIgnoreCase(roleName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if this user has a specific permission by name.
     * Example: user.hasPermission("DOWNLOAD_DOCUMENT")
     */
    public boolean hasPermission(String permissionName) {
        for (Permission permission : permissions) {
            if (permission.getPermissionName().equalsIgnoreCase(permissionName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the primary role name as a single string.
     * Useful for display and simple role checks.
     */
    public String getPrimaryRole() {
        if (roles.isEmpty()) return "USER";
        // Priority: ADMIN > MANAGER > USER
        for (Role role : roles) {
            if ("ADMIN".equalsIgnoreCase(role.getRoleName())) return "ADMIN";
        }
        for (Role role : roles) {
            if ("MANAGER".equalsIgnoreCase(role.getRoleName())) return "MANAGER";
        }
        return roles.get(0).getRoleName();
    }

    // ── Getters and Setters ───────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }

    public LocalDateTime getLockedUntil() { return lockedUntil; }
    public void setLockedUntil(LocalDateTime lockedUntil) { this.lockedUntil = lockedUntil; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public List<Role> getRoles() { return roles; }
    public void setRoles(List<Role> roles) { this.roles = roles; }

    public List<Permission> getPermissions() { return permissions; }
    public void setPermissions(List<Permission> permissions) { this.permissions = permissions; }

    @Override
    public String toString() {
        return "User{id=" + id + ", email='" + email + "', status='" + status + "', role='" + getPrimaryRole() + "'}";
    }
}