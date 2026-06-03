package com.authengine.servlet.auth;

import com.authengine.dao.impl.AuditDAOImpl;
import com.authengine.dao.interfaces.IAuditDAO;
import com.authengine.model.AuditLog;
import com.authengine.util.AppConstants;
import com.authengine.util.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Handles user logout.
 *
 * GET /auth/logout → log the event, destroy session, redirect to login
 */
public class LogoutServlet extends HttpServlet {

    private final IAuditDAO auditDAO = new AuditDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Log the logout BEFORE invalidating session
            int userId = SessionUtil.getUserId(request);
            if (userId > 0) {
                AuditLog log = new AuditLog(
                    userId,
                    AppConstants.ACTION_LOGOUT,
                    "/auth/logout",
                    SessionUtil.getClientIp(request),
                    AppConstants.LOG_SUCCESS
                );
                auditDAO.save(log);
            }
        } catch (Exception e) {
            // Don't block logout if logging fails
            System.err.println("Logout log error: " + e.getMessage());
        }

        // Destroy the session completely
        SessionUtil.invalidate(request);

        // Expire the session cookie
        Cookie sessionCookie = new Cookie("JSESSIONID", "");
        sessionCookie.setMaxAge(0);
        sessionCookie.setPath(request.getContextPath());
        response.addCookie(sessionCookie);

        // Prevent browser from caching protected pages after logout
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        response.sendRedirect(request.getContextPath() + "/");
    }

    // Also handle POST logout (form-based)
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
