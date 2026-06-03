package com.authengine.filter;

import com.authengine.dao.impl.PermissionDAOImpl;
import com.authengine.dao.interfaces.IPermissionDAO;
import com.authengine.model.Permission;
import com.authengine.model.User;
import com.authengine.util.AppConstants;
import com.authengine.util.SessionUtil;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * FILTER 1 — Authentication Filter
 *
 * Runs before every request to /dashboard/*, /docs/*, /admin/*
 *
 * What it does:
 *   1. Checks if a valid session exists
 *   2. If no session → redirect to login page
 *   3. If session exists but user is locked/inactive → force logout
 *   4. REFRESHES user permissions from DB on every request (critical fix)
 *      This ensures that when admin grants/revokes a permission,
 *      the user sees it on their VERY NEXT page load without re-logging in.
 *   5. If session valid → pass through to servlet
 *
 * INDUSTRY NOTE: Reloading permissions per-request is standard practice
 *   for fine-grained access control systems. It adds one small DB query
 *   but guarantees permission changes are always reflected in real-time.
 */
public class AuthenticationFilter implements Filter {

    private IPermissionDAO permissionDAO;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        permissionDAO = new PermissionDAOImpl();
    }

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String requestURI  = request.getRequestURI();
        String contextPath = request.getContextPath();

        // ── Step 1: Skip filter for static resources ──────────
        if (isStaticResource(requestURI)) {
            chain.doFilter(request, response);
            return;
        }

        // ── Step 2: Check if user is logged in ────────────────
        User loggedInUser = SessionUtil.getLoggedInUser(request);

        if (loggedInUser == null) {
            // No session — save originally requested URL then redirect to login
            String originalUrl = requestURI;
            if (request.getQueryString() != null) {
                originalUrl += "?" + request.getQueryString();
            }
            request.getSession(true).setAttribute("redirectAfterLogin", originalUrl);
            response.sendRedirect(contextPath + "/auth/login");
            return;
        }

        // ── Step 3: Check account is still active ─────────────
        if (loggedInUser.isLocked()) {
            SessionUtil.invalidate(request);
            response.sendRedirect(contextPath +
                "/auth/login?error=Account+has+been+locked.+Contact+admin.");
            return;
        }

        if ("INACTIVE".equals(loggedInUser.getStatus())) {
            SessionUtil.invalidate(request);
            response.sendRedirect(contextPath +
                "/auth/login?error=Your+account+has+been+deactivated.");
            return;
        }

        // ── Step 4: REFRESH permissions from DB ───────────────
        // This is the KEY FIX: the session User object was created at login time
        // and caches permissions. When admin grants/revokes a permission, the DB
        // changes but the session object is stale.
        // Solution: reload permissions from DB on every request and update
        // the user object in the session so checks always use fresh data.
        try {
            List<Permission> freshPermissions =
                permissionDAO.findByUserId(loggedInUser.getId());
            loggedInUser.setPermissions(freshPermissions);

            // Write the updated user back into the session
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.setAttribute(AppConstants.SESSION_USER, loggedInUser);
            }
        } catch (Exception e) {
            // Non-fatal — if DB query fails, proceed with cached permissions
            System.err.println("AuthenticationFilter: Could not refresh permissions: "
                + e.getMessage());
        }

        // ── Step 5: Session valid, permissions fresh — pass through
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}

    /**
     * Returns true for static resources that never need authentication checks.
     */
    private boolean isStaticResource(String uri) {
        return uri.contains("/static/")
            || uri.endsWith(".css")
            || uri.endsWith(".js")
            || uri.endsWith(".png")
            || uri.endsWith(".jpg")
            || uri.endsWith(".ico")
            || uri.endsWith(".woff")
            || uri.endsWith(".woff2");
    }
}