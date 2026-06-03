package com.authengine.util;

/**
 * Central place for all constant values used across the engine.
 * Never hardcode these values anywhere else — always use these constants.
 */
public final class AppConstants {

    // Prevent instantiation
    private AppConstants() {}

    // ── Roles ─────────────────────────────────────────────────
    public static final String ROLE_ADMIN   = "ADMIN";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_USER    = "USER";

    // ── Permissions ───────────────────────────────────────────
    public static final String PERM_VIEW_DOCUMENT     = "VIEW_DOCUMENT";
    public static final String PERM_DOWNLOAD_DOCUMENT = "DOWNLOAD_DOCUMENT";
    public static final String PERM_UPLOAD_DOCUMENT   = "UPLOAD_DOCUMENT";
    public static final String PERM_DELETE_DOCUMENT   = "DELETE_DOCUMENT";
    public static final String PERM_MANAGE_USERS      = "MANAGE_USERS";
    public static final String PERM_ASSIGN_PERMISSION = "ASSIGN_PERMISSION";
    public static final String PERM_VIEW_LOGS         = "VIEW_LOGS";

    // ── User status values ────────────────────────────────────
    public static final String STATUS_ACTIVE   = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_LOCKED   = "LOCKED";
    public static final String STATUS_PENDING  = "PENDING";

    // ── Audit log actions ─────────────────────────────────────
    public static final String ACTION_LOGIN            = "LOGIN";
    public static final String ACTION_LOGOUT           = "LOGOUT";
    public static final String ACTION_REGISTER         = "REGISTER";
    public static final String ACTION_LOGIN_FAILED     = "LOGIN_FAILED";
    public static final String ACTION_ACCOUNT_LOCKED   = "ACCOUNT_LOCKED";
    public static final String ACTION_VIEW_DOCUMENT    = "VIEW_DOCUMENT";
    public static final String ACTION_DOWNLOAD_DOCUMENT= "DOWNLOAD_DOCUMENT";
    public static final String ACTION_UPLOAD_DOCUMENT  = "UPLOAD_DOCUMENT";
    public static final String ACTION_DELETE_DOCUMENT  = "DELETE_DOCUMENT";
    public static final String ACTION_ACCESS_DENIED    = "ACCESS_DENIED";
    public static final String ACTION_PERMISSION_CHANGE= "PERMISSION_CHANGE";
    public static final String ACTION_USER_LOCKED      = "USER_LOCKED";
    public static final String ACTION_USER_UNLOCKED    = "USER_UNLOCKED";

    // ── Audit log status values ───────────────────────────────
    public static final String LOG_SUCCESS = "SUCCESS";
    public static final String LOG_FAILURE = "FAILURE";
    public static final String LOG_DENIED  = "DENIED";

    // ── Session attribute keys ────────────────────────────────
    public static final String SESSION_USER         = "loggedInUser";
    public static final String SESSION_USER_ID      = "userId";
    public static final String SESSION_USER_EMAIL   = "userEmail";
    public static final String SESSION_USER_ROLE    = "userRole";
    public static final String SESSION_USER_NAME    = "userName";

    // ── Document access levels ────────────────────────────────
    public static final String ACCESS_PUBLIC  = "PUBLIC";
    public static final String ACCESS_USER    = "USER";
    public static final String ACCESS_MANAGER = "MANAGER";
    public static final String ACCESS_ADMIN   = "ADMIN";

    // ── Security limits ───────────────────────────────────────
    public static final int MAX_FAILED_ATTEMPTS    = 5;
    public static final int LOCK_DURATION_MINUTES  = 15;
    public static final int SESSION_TIMEOUT_MINUTES = 30;

    // ── File upload limits ────────────────────────────────────
    public static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB
    public static final String[] ALLOWED_FILE_TYPES = {
    	    "pdf", "doc", "docx", "txt", "xlsx", "xls",
    	    "pptx", "ppt", "png", "jpg", "jpeg"
    	};

    // ── URL paths (used in filters for whitelisting) ──────────
    public static final String[] PUBLIC_URLS = {
        "/auth/login",
        "/auth/register",
        "/views/error/",
        "/static/",
        "/index.jsp"
    };

    public static final String[] ADMIN_ONLY_URLS = {
        "/admin/"
    };
}