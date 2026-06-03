package com.authengine.util;

import com.authengine.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Centralizes all HttpSession operations.
 *
 * Why this class?
 *   Instead of writing session.getAttribute("loggedInUser") everywhere
 *   and casting it manually, use these clean methods.
 *   All session key names come from AppConstants — no magic strings.
 */
public final class SessionUtil {

    private SessionUtil() {}

    // ── Store user in session after successful login ───────────

    /**
     * Saves the logged-in user and their key info into the session.
     * Call this immediately after a successful login verification.
     */
    public static void setLoggedInUser(HttpServletRequest request, User user) {
        HttpSession session = request.getSession(true); // create if not exists
        session.setAttribute(AppConstants.SESSION_USER,       user);
        session.setAttribute(AppConstants.SESSION_USER_ID,    user.getId());
        session.setAttribute(AppConstants.SESSION_USER_EMAIL, user.getEmail());
        session.setAttribute(AppConstants.SESSION_USER_NAME,  user.getFullName());
        session.setAttribute(AppConstants.SESSION_USER_ROLE,  user.getPrimaryRole());

        // Set session timeout from constants
        session.setMaxInactiveInterval(AppConstants.SESSION_TIMEOUT_MINUTES * 60);
    }

    // ── Retrieve user from session ────────────────────────────

    /**
     * Returns the full User object from the session.
     * Returns null if no user is logged in.
     */
    public static User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false); // don't create new
        if (session == null) return null;
        return (User) session.getAttribute(AppConstants.SESSION_USER);
    }

    /**
     * Returns the logged-in user's ID.
     * Returns -1 if no user is in session.
     */
    public static int getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return -1;
        Object id = session.getAttribute(AppConstants.SESSION_USER_ID);
        return (id != null) ? (int) id : -1;
    }

    /**
     * Returns the logged-in user's role (ADMIN / MANAGER / USER).
     * Returns empty string if no session.
     */
    public static String getUserRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return "";
        Object role = session.getAttribute(AppConstants.SESSION_USER_ROLE);
        return (role != null) ? role.toString() : "";
    }

    /**
     * Returns the logged-in user's full name.
     */
    public static String getUserName(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return "";
        Object name = session.getAttribute(AppConstants.SESSION_USER_NAME);
        return (name != null) ? name.toString() : "";
    }

    // ── Check login state ─────────────────────────────────────

    /**
     * Returns true if there is a valid logged-in user in the session.
     */
    public static boolean isLoggedIn(HttpServletRequest request) {
        return getLoggedInUser(request) != null;
    }

    /**
     * Returns true if the logged-in user has the given role.
     * Example: SessionUtil.isAdmin(request)
     */
    public static boolean isAdmin(HttpServletRequest request) {
        return AppConstants.ROLE_ADMIN.equals(getUserRole(request));
    }

    public static boolean isManager(HttpServletRequest request) {
        return AppConstants.ROLE_MANAGER.equals(getUserRole(request));
    }

    public static boolean isAdminOrManager(HttpServletRequest request) {
        String role = getUserRole(request);
        return AppConstants.ROLE_ADMIN.equals(role)
            || AppConstants.ROLE_MANAGER.equals(role);
    }

    // ── Clear session on logout ───────────────────────────────

    /**
     * Destroys the session completely.
     * Call this in LogoutServlet.
     */
    public static void invalidate(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * Returns the client's real IP address.
     * Handles proxies and load balancers correctly.
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For can contain multiple IPs — take the first one
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}