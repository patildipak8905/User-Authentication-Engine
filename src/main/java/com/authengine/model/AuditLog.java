package com.authengine.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single recorded event in the system.
 * Maps directly to the 'activity_logs' table in the database.
 *
 * Every important engine action is stored here:
 *   LOGIN, LOGOUT, VIEW_DOCUMENT, DOWNLOAD_DOCUMENT,
 *   UPLOAD_DOCUMENT, ACCESS_DENIED, USER_LOCKED, etc.
 */
public class AuditLog {

    private int id;
    private int userId;
    private String action;
    private String resource;
    private String ipAddress;
    private String userAgent;
    private String status;      // SUCCESS, FAILURE, DENIED
    private String details;
    private LocalDateTime createdAt;

    // Populated when joining with users table for display
    private String userEmail;
    private String userFullName;

    // ── Constructors ──────────────────────────────────────────

    public AuditLog() {}

    // Quick constructor for logging an action
    public AuditLog(int userId, String action, String resource,
                    String ipAddress, String status) {
        this.userId     = userId;
        this.action     = action;
        this.resource   = resource;
        this.ipAddress  = ipAddress;
        this.status     = status;
        this.details    = buildDefaultDetails(action, resource, status);
        this.createdAt  = LocalDateTime.now();
    }

    // Full constructor with details
    public AuditLog(int userId, String action, String resource,
                    String ipAddress, String userAgent,
                    String status, String details) {
        this.userId     = userId;
        this.action     = action;
        this.resource   = resource;
        this.ipAddress  = ipAddress;
        this.userAgent  = userAgent;
        this.status     = status;
        this.details    = details;
        this.createdAt  = LocalDateTime.now();
    }

    // ── Helper methods ────────────────────────────────────────

    /**
     * Returns formatted timestamp for display in JSP.
     * Example: "26 Mar 2026, 14:35"
     */
    public String getFormattedTime() {
        if (createdAt == null) return "";
        return createdAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"));
    }

    /**
     * Returns a CSS class name based on status — used in JSP
     * to colour log rows (green = success, red = failure/denied).
     */
    public String getStatusBadgeClass() {
        if (status == null) return "secondary";
        switch (status) {
            case "SUCCESS": return "success";
            case "FAILURE": return "danger";
            case "DENIED":  return "warning";
            default:        return "secondary";
        }
    }

    private String buildDefaultDetails(String action, String resource, String status) {
        String safeAction = action != null ? action : "Action";
        String safeStatus = status != null ? status : "UNKNOWN";
        String safeResource = resource != null ? resource : "unknown resource";
        return safeAction + " completed on " + safeResource + " with status " + safeStatus;
    }

    // ── Getters and Setters ───────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getResource() { return resource; }
    public void setResource(String resource) { this.resource = resource; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getUserFullName() { return userFullName; }
    public void setUserFullName(String userFullName) { this.userFullName = userFullName; }

    @Override
    public String toString() {
        return "AuditLog{id=" + id + ", userId=" + userId +
               ", action='" + action + "', status='" + status + "'}";
    }
}
