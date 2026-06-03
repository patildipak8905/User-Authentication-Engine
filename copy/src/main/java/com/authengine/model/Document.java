package com.authengine.model;

import java.time.LocalDateTime;

/**
 * Represents a document uploaded to the portal.
 * Maps directly to the 'documents' table in the database.
 * Actual file is stored on disk — this object stores the metadata.
 */
public class Document {

    private int id;
    private String title;
    private String description;
    private String fileName;
    private String filePath;
    private String fileType;
    private long fileSize;
    private String accessLevel;     // PUBLIC, USER, MANAGER, ADMIN
    private int uploadedBy;
    private LocalDateTime uploadedAt;
    private boolean deleted;

    // Populated when joining with users table for display
    private String uploadedByName;

    // ── Constructors ──────────────────────────────────────────

    public Document() {}

    public Document(String title, String fileName, String filePath,
                    String fileType, long fileSize, int uploadedBy) {
        this.title       = title;
        this.fileName    = fileName;
        this.filePath    = filePath;
        this.fileType    = fileType;
        this.fileSize    = fileSize;
        this.uploadedBy  = uploadedBy;
        this.accessLevel = "USER";
        this.deleted     = false;
    }

    // ── Helper methods ────────────────────────────────────────

    /**
     * Returns human-readable file size.
     * Example: 2048 → "2.0 KB"
     */
    public String getReadableFileSize() {
        if (fileSize < 1024)        return fileSize + " B";
        if (fileSize < 1048576)     return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1073741824)  return String.format("%.1f MB", fileSize / 1048576.0);
        return String.format("%.1f GB", fileSize / 1073741824.0);
    }

    /**
     * Returns the file extension in uppercase.
     * Example: "report.pdf" → "PDF"
     */
    public String getFileExtension() {
        if (fileName == null || !fileName.contains(".")) return "";
        return fileName.substring(fileName.lastIndexOf('.') + 1).toUpperCase();
    }

    /**
     * Returns true if the given user role can access this document.
     */
    public boolean isAccessibleByRole(String roleName) {
        if ("PUBLIC".equals(accessLevel))  return true;
        if ("ADMIN".equals(roleName))      return true;
        if ("MANAGER".equals(roleName))    return !"ADMIN".equals(accessLevel);
        if ("USER".equals(roleName))       return "USER".equals(accessLevel) || "PUBLIC".equals(accessLevel);
        return false;
    }

    // ── Getters and Setters ───────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }

    public int getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(int uploadedBy) { this.uploadedBy = uploadedBy; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    public String getUploadedByName() { return uploadedByName; }
    public void setUploadedByName(String uploadedByName) { this.uploadedByName = uploadedByName; }

    @Override
    public String toString() {
        return "Document{id=" + id + ", title='" + title + "', accessLevel='" + accessLevel + "'}";
    }
}