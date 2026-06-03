package com.authengine.model;

import java.time.LocalDateTime;

/**
 * Represents a role in the system.
 * Maps directly to the 'roles' table in the database.
 * Current roles: ADMIN, MANAGER, USER
 */
public class Role {

    private int id;
    private String roleName;
    private String description;
    private LocalDateTime createdAt;

    // ── Constructors ──────────────────────────────────────────

    public Role() {}

    public Role(int id, String roleName) {
        this.id       = id;
        this.roleName = roleName;
    }

    public Role(int id, String roleName, String description) {
        this.id          = id;
        this.roleName    = roleName;
        this.description = description;
    }

    // ── Getters and Setters ───────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Role{id=" + id + ", roleName='" + roleName + "'}";
    }
}