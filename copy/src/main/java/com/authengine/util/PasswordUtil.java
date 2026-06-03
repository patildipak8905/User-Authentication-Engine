package com.authengine.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Handles all password security for the engine.
 *
 * Why BCrypt?
 *   - One-way hash — original password can never be recovered
 *   - Automatically salted — same password gives different hash each time
 *   - Work factor of 12 — slow enough to defeat brute-force attacks
 *
 * How it works:
 *   Register : hash = PasswordUtil.hash("User@1234")  → store hash in DB
 *   Login    : PasswordUtil.verify("User@1234", hash) → returns true/false
 */
public final class PasswordUtil {

    // Work factor — higher = slower hash = more secure
    // 12 is industry standard. Don't go below 10.
    private static final int WORK_FACTOR = 12;

    // Prevent instantiation
    private PasswordUtil() {}

    /**
     * Hashes a plain-text password using BCrypt.
     * Call this on registration before saving to DB.
     *
     * @param plainPassword  the raw password from the registration form
     * @return               BCrypt hash string — store this in DB
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORK_FACTOR));
    }

    /**
     * Verifies a plain-text password against a stored BCrypt hash.
     * Call this on login.
     *
     * @param plainPassword  raw password from the login form
     * @param hashedPassword BCrypt hash stored in the DB
     * @return               true if password matches, false otherwise
     */
    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) return false;
        if (plainPassword.isEmpty() || hashedPassword.isEmpty()) return false;
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            // Invalid hash format in DB
            return false;
        }
    }

    /**
     * Validates password strength before hashing.
     * Rules: min 8 chars, 1 uppercase, 1 lowercase, 1 digit, 1 special char.
     *
     * @param password  the plain password to check
     * @return          error message if invalid, null if valid
     */
    public static String validateStrength(String password) {
        if (password == null || password.length() < 8) {
            return "Password must be at least 8 characters long";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "Password must contain at least one uppercase letter";
        }
        if (!password.matches(".*[a-z].*")) {
            return "Password must contain at least one lowercase letter";
        }
        if (!password.matches(".*[0-9].*")) {
            return "Password must contain at least one digit";
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            return "Password must contain at least one special character";
        }
        return null; // null means password is valid
    }

    /**
     * Returns true if the password meets strength requirements.
     */
    public static boolean isStrong(String password) {
        return validateStrength(password) == null;
    }
}