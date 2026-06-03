package com.authengine.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a user's request to gain a specific permission.
 * Stored in the access_requests table.
 */
public class AccessRequest {

    private int           id;
    private int           userId;
    private String        userFullName;   // joined from users
    private String        userEmail;      // joined from users
    private String        permissionName;
    private String        reason;
    private int           durationDays;
    private String        status;         // PENDING / APPROVED / REJECTED
    private LocalDateTime requestedAt;
    private int           reviewedBy;
    private LocalDateTime reviewedAt;
    private String        reviewNote;
    private String        reviewerName;   // joined from users

    // ── Constructors ──────────────────────────────────────────

    public AccessRequest() {}

    public AccessRequest(int userId, String permissionName,
                         String reason, int durationDays) {
        this.userId         = userId;
        this.permissionName = permissionName;
        this.reason         = reason;
        this.durationDays   = durationDays;
        this.status         = "PENDING";
        this.requestedAt    = LocalDateTime.now();
    }

    // ── Formatted helpers ─────────────────────────────────────

    public String getFormattedRequestedAt() {
        if (requestedAt == null) return "-";
        return requestedAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"));
    }

    public String getFormattedReviewedAt() {
        if (reviewedAt == null) return "-";
        return reviewedAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"));
    }

    public boolean isPending()  { return "PENDING".equals(status);  }
    public boolean isApproved() { return "APPROVED".equals(status); }
    public boolean isRejected() { return "REJECTED".equals(status); }

    // ── Getters & Setters ─────────────────────────────────────

    public int           getId()             { return id; }
    public void          setId(int id)       { this.id = id; }

    public int           getUserId()               { return userId; }
    public void          setUserId(int userId)     { this.userId = userId; }

    public String        getUserFullName()                   { return userFullName; }
    public void          setUserFullName(String userFullName){ this.userFullName = userFullName; }

    public String        getUserEmail()                  { return userEmail; }
    public void          setUserEmail(String userEmail)  { this.userEmail = userEmail; }

    public String        getPermissionName()                       { return permissionName; }
    public void          setPermissionName(String permissionName)  { this.permissionName = permissionName; }

    public String        getReason()               { return reason; }
    public void          setReason(String reason)  { this.reason = reason; }

    public int           getDurationDays()                   { return durationDays; }
    public void          setDurationDays(int durationDays)   { this.durationDays = durationDays; }

    public String        getStatus()               { return status; }
    public void          setStatus(String status)  { this.status = status; }

    public LocalDateTime getRequestedAt()                      { return requestedAt; }
    public void          setRequestedAt(LocalDateTime r)       { this.requestedAt = r; }

    public int           getReviewedBy()                   { return reviewedBy; }
    public void          setReviewedBy(int reviewedBy)     { this.reviewedBy = reviewedBy; }

    public LocalDateTime getReviewedAt()                       { return reviewedAt; }
    public void          setReviewedAt(LocalDateTime r)        { this.reviewedAt = r; }

    public String        getReviewNote()                     { return reviewNote; }
    public void          setReviewNote(String reviewNote)    { this.reviewNote = reviewNote; }

    public String        getReviewerName()                       { return reviewerName; }
    public void          setReviewerName(String reviewerName)    { this.reviewerName = reviewerName; }
}