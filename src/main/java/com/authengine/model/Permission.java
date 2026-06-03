package com.authengine.model;

import java.time.LocalDateTime;

/**
 * Represents a granular permission in the system.
 * Maps directly to the 'permissions' table in the database.
 *
 * Current permissions:
 *   VIEW_DOCUMENT, DOWNLOAD_DOCUMENT, UPLOAD_DOCUMENT,
 *   DELETE_DOCUMENT, MANAGE_USERS, ASSIGN_PERMISSION, VIEW_LOGS
 */
public class Permission {

    private int id;
    private String permissionName;
    private String description;
    private LocalDateTime createdAt;

    // ── Constructors ──────────────────────────────────────────

    public Permission() {}

    public Permission(int id, String permissionName) {
        this.id             = id;
        this.permissionName = permissionName;
    }

    public Permission(int id, String permissionName, String description) {
        this.id             = id;
        this.permissionName = permissionName;
        this.description    = description;
    }

    // ── Getters and Setters ───────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPermissionName() { return permissionName; }
    public void setPermissionName(String permissionName) { this.permissionName = permissionName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Permission{id=" + id + ", permissionName='" + permissionName + "'}";
    }
}