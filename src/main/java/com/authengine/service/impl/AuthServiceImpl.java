package com.authengine.service.impl;

import com.authengine.dao.impl.AuditDAOImpl;
import com.authengine.dao.impl.RoleDAOImpl;
import com.authengine.dao.impl.UserDAOImpl;
import com.authengine.dao.interfaces.IAuditDAO;
import com.authengine.dao.interfaces.IRoleDAO;
import com.authengine.dao.interfaces.IUserDAO;
import com.authengine.model.AuditLog;
import com.authengine.model.User;
import com.authengine.service.interfaces.IAuthService;
import com.authengine.util.AppConstants;
import com.authengine.util.PasswordUtil;
import com.authengine.util.ValidationUtil;

import java.time.LocalDateTime;

/**
 * Core authentication engine logic.
 *
 * What this class does:
 *   1. Validates input before touching the DB
 *   2. Checks if account exists and is active
 *   3. Verifies BCrypt password
 *   4. Tracks failed attempts and locks accounts
 *   5. Resets failed attempts on successful login
 *   6. Writes audit log for every login attempt
 *   7. Hashes password and assigns default role on registration
 */
public class AuthServiceImpl implements IAuthService {

    private final IUserDAO  userDAO  = new UserDAOImpl();
    private final IRoleDAO  roleDAO  = new RoleDAOImpl();
    private final IAuditDAO auditDAO = new AuditDAOImpl();

    // ── REGISTER ──────────────────────────────────────────────

    @Override
    public int register(String fullName, String email, String password , String ipAddress) throws Exception {

        // 1. Hash the password — never store plain text
        String hashedPassword = PasswordUtil.hash(password);

        // 2. Build user object
        User user = new User(
            fullName.trim(),
            email.trim().toLowerCase(),
            hashedPassword
        );

        // 3. Save to DB — get generated ID
        int newUserId = userDAO.save(user);

        if (newUserId > 0) {
            // 4. Assign default USER role
            var userRole = roleDAO.findByName(AppConstants.ROLE_USER);
            if (userRole != null) {
                roleDAO.assignRoleToUser(newUserId, userRole.getId(), 0);
            }

            // 5. Log the registration
            AuditLog log = new AuditLog(
                newUserId,
                AppConstants.ACTION_REGISTER,
                "/auth/register",
                ipAddress,
                AppConstants.LOG_SUCCESS
            );
            auditDAO.save(log);
        }

        return newUserId;
    }

    // ── LOGIN ─────────────────────────────────────────────────

    @Override
    public User login(String email, String password, String ipAddress) throws Exception {
        // 1. Find user by email
        User user = userDAO.findByEmail(email.trim().toLowerCase());

        // 2. User not found
        if (user == null) return null;

        // 3. Check if account is locked
        if (user.isLocked()) return null;

        // 4. Check if account is active
        if (!user.isActive()) return null;

        // 5. Verify password using BCrypt
        boolean passwordMatch = PasswordUtil.verify(password, user.getPasswordHash());

        if (passwordMatch) {
            // 6. Success — reset failed attempts and update last login
            userDAO.resetFailedAttempts(user.getId());
            userDAO.updateLastLogin(user.getId());

            // 7. Log successful login
            AuditLog log = new AuditLog(
                user.getId(),
                AppConstants.ACTION_LOGIN,
                "/auth/login",
                ipAddress,
                AppConstants.LOG_SUCCESS
            );
            auditDAO.save(log);

            // 8. Return fully loaded user (with roles + permissions)
            return userDAO.findById(user.getId());

        } else {
            // 9. Wrong password — increment failed attempts
            userDAO.incrementFailedAttempts(user.getId());

            // 10. Re-fetch to get updated failed attempt count
            User updated = userDAO.findByEmail(email.trim().toLowerCase());

            // 11. Lock account if max attempts reached
            if (updated != null &&
                updated.getFailedAttempts() >= AppConstants.MAX_FAILED_ATTEMPTS) {

                LocalDateTime lockUntil = LocalDateTime.now()
                    .plusMinutes(AppConstants.LOCK_DURATION_MINUTES);

                userDAO.lockAccount(updated.getId(), lockUntil);

                // Log account locked event
                AuditLog lockLog = new AuditLog(
                    updated.getId(),
                    AppConstants.ACTION_ACCOUNT_LOCKED,
                    "/auth/login",
                    ipAddress,
                    AppConstants.LOG_FAILURE
                );
                lockLog.setDetails("Account locked after " +
                    AppConstants.MAX_FAILED_ATTEMPTS + " failed attempts");
                auditDAO.save(lockLog);

            } else {
                // Log failed login attempt
                AuditLog failLog = new AuditLog(
                    user.getId(),
                    AppConstants.ACTION_LOGIN_FAILED,
                    "/auth/login",
                    ipAddress,
                    AppConstants.LOG_FAILURE
                );
                failLog.setDetails("Invalid password attempt");
                auditDAO.save(failLog);
            }

            return null;
        }
    }

    // ── GET LOGIN ERROR MESSAGE ───────────────────────────────

    /**
     * Returns a user-friendly error message for failed logins.
     * Called by LoginServlet to show the right message to the user.
     */
    @Override
    public String getLoginError(String email, String password) throws Exception {

        if (ValidationUtil.isEmpty(email) || ValidationUtil.isEmpty(password)) {
            return "Email and password are required.";
        }

        User user = userDAO.findByEmail(email.trim().toLowerCase());

        if (user == null) {
            // Don't reveal if email exists or not — security best practice
            return "Invalid email or password.";
        }

        if ("INACTIVE".equals(user.getStatus())) {
            return "Your account has been deactivated. Please contact admin.";
        }

        if (user.isLocked()) {
            return "Your account is temporarily locked due to multiple failed attempts. " +
                   "Please try again after " + AppConstants.LOCK_DURATION_MINUTES + " minutes.";
        }

        int remaining = AppConstants.MAX_FAILED_ATTEMPTS - user.getFailedAttempts();
        if (remaining > 0 && remaining <= 2) {
            return "Invalid email or password. " + remaining + " attempt(s) remaining before lockout.";
        }

        return "Invalid email or password.";
    }

    // ── VALIDATION ────────────────────────────────────────────

    @Override
    public boolean isEmailTaken(String email) throws Exception {
        return userDAO.emailExists(email.trim().toLowerCase());
    }

    @Override
    public String validateRegistration(String fullName, String email,
                                       String password, String confirmPassword)
                                       throws Exception {

        // Check all fields present
        if (!ValidationUtil.allPresent(fullName, email, password, confirmPassword)) {
            return "All fields are required.";
        }

        // Validate name
        if (!ValidationUtil.isValidName(fullName)) {
            return "Please enter a valid full name (letters only, 2-100 characters).";
        }

        // Validate email format
        if (!ValidationUtil.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }

        // Check email not already registered
        if (isEmailTaken(email)) {
            return "This email is already registered. Please login or use a different email.";
        }

        // Validate password strength
        String passwordError = PasswordUtil.validateStrength(password);
        if (passwordError != null) {
            return passwordError;
        }

        // Check passwords match
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }

        return null; // null = all valid
    }
}