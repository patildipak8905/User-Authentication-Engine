package com.authengine.util;

import java.util.Arrays;

/**
 * Handles all input validation and sanitization.
 *
 * Why this matters for security?
 *   Never trust user input. Every value from a form or URL
 *   must be validated before processing or storing.
 *
 *   This class prevents:
 *     - SQL injection (via parameterized queries + sanitization)
 *     - XSS attacks (HTML escaping)
 *     - Invalid file uploads
 *     - Empty or malformed data reaching the DB
 */
public final class ValidationUtil {

    private ValidationUtil() {}

    // ── Null / Empty checks ───────────────────────────────────

    /**
     * Returns true if the string is null or blank.
     */
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Returns true if ALL provided strings have a value.
     */
    public static boolean allPresent(String... values) {
        for (String v : values) {
            if (isEmpty(v)) return false;
        }
        return true;
    }

    // ── Email validation ──────────────────────────────────────

    /**
     * Returns true if the email format is valid.
     * Example: user@example.com → true
     */
    public static boolean isValidEmail(String email) {
        if (isEmpty(email)) return false;
        String regex = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$";
        return email.matches(regex);
    }

    // ── Name validation ───────────────────────────────────────

    /**
     * Returns true if the name is between 2 and 100 characters
     * and contains only letters, spaces, hyphens, and apostrophes.
     */
    public static boolean isValidName(String name) {
        if (isEmpty(name)) return false;
        String trimmed = name.trim();
        return trimmed.length() >= 2
            && trimmed.length() <= 100
            && trimmed.matches("^[a-zA-Z\\s'\\-]+$");
    }

    // ── File validation ───────────────────────────────────────

    /**
     * Returns true if the file extension is in the allowed list.
     * Example: "report.pdf" → true
     */
    public static boolean isAllowedFileType(String fileName) {
        if (isEmpty(fileName) || !fileName.contains(".")) return false;
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        return Arrays.asList(AppConstants.ALLOWED_FILE_TYPES).contains(ext);
    }

    /**
     * Returns true if the file size is within the allowed limit.
     */
    public static boolean isAllowedFileSize(long fileSizeBytes) {
        return fileSizeBytes > 0 && fileSizeBytes <= AppConstants.MAX_FILE_SIZE_BYTES;
    }

    /**
     * Sanitizes a file name — removes dangerous characters.
     * Example: "../../../etc/passwd.pdf" → "etcpasswd.pdf"
     */
    public static String sanitizeFileName(String fileName) {
        if (isEmpty(fileName)) return "file";
        // Remove path separators and special characters
        String safe = fileName.replaceAll("[^a-zA-Z0-9.\\-_]", "_");
        // Prevent directory traversal
        safe = safe.replaceAll("\\.{2,}", ".");
        return safe;
    }

    // ── XSS prevention ───────────────────────────────────────

    /**
     * Escapes HTML special characters to prevent XSS attacks.
     * Always call this before displaying user-provided text in JSP.
     * Example: "<script>" → "&lt;script&gt;"
     */
    public static String escapeHtml(String input) {
        if (input == null) return "";
        return input
            .replace("&",  "&amp;")
            .replace("<",  "&lt;")
            .replace(">",  "&gt;")
            .replace("\"", "&quot;")
            .replace("'",  "&#x27;");
    }

    /**
     * Trims whitespace and escapes HTML.
     * Use this for any text input before storing or displaying.
     */
    public static String sanitize(String input) {
        if (input == null) return "";
        return escapeHtml(input.trim());
    }

    // ── Integer parsing ───────────────────────────────────────

    /**
     * Safely parses an integer from a string.
     * Returns defaultValue if parsing fails instead of throwing exception.
     */
    public static int parseIntSafe(String value, int defaultValue) {
        if (isEmpty(value)) return defaultValue;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Returns true if the string is a valid positive integer.
     */
    public static boolean isPositiveInt(String value) {
        if (isEmpty(value)) return false;
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}