package com.authengine.filter;

import com.authengine.util.AppConstants;
import com.authengine.util.SessionUtil;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * FILTER 2 — Authorization Filter
 *
 * Runs AFTER AuthenticationFilter for /docs/*, /admin/*
 *
 * What it does:
 *   1. Gets the logged-in user's role from session
 *   2. Checks if that role is allowed to access the requested URL
 *   3. If not allowed → forward to 403 Forbidden page
 *   4. If allowed → pass through to servlet
 *
 * URL rules enforced:
 *   /admin/*  → ADMIN only
 *   /docs/upload  → MANAGER or ADMIN only
 *   /docs/download → USER, MANAGER, or ADMIN (needs DOWNLOAD_DOCUMENT permission)
 *   /docs/*   → any authenticated user
 */
public class AuthorizationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String requestURI  = request.getRequestURI();
        String contextPath = request.getContextPath();

        // Get role from session (AuthenticationFilter already verified login)
        String userRole = SessionUtil.getUserRole(request);

        // ── Rule 1: /admin/* → ADMIN only ─────────────────────
        if (requestURI.contains("/admin/")) {
            if (!AppConstants.ROLE_ADMIN.equals(userRole)) {
                logDeniedAccess(request);
                response.sendRedirect(contextPath + "/views/error/403.jsp");
                return;
            }
        }

        // ── Rule 2: /docs/upload → MANAGER or ADMIN only ──────
        if (requestURI.contains("/docs/upload")) {
            if (!AppConstants.ROLE_ADMIN.equals(userRole) &&
                !AppConstants.ROLE_MANAGER.equals(userRole)) {
                logDeniedAccess(request);
                response.sendRedirect(contextPath + "/views/error/403.jsp");
                return;
            }
        }

        // ── Rule 3: /docs/download → needs DOWNLOAD permission ─
        if (requestURI.contains("/docs/download")) {
            com.authengine.model.User user = SessionUtil.getLoggedInUser(request);
            if (user != null &&
                !user.hasPermission(AppConstants.PERM_DOWNLOAD_DOCUMENT) &&
                !AppConstants.ROLE_ADMIN.equals(userRole)) {
                logDeniedAccess(request);
                response.sendRedirect(contextPath + "/views/error/403.jsp");
                return;
            }
        }

        // ── All checks passed — let request through ────────────
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}

    /**
     * Saves the denied URL in request scope.
     * The 403.jsp page can display it to show what was blocked.
     */
    private void logDeniedAccess(HttpServletRequest request) {
        request.setAttribute("deniedUrl", request.getRequestURI());
        request.setAttribute("userRole",  SessionUtil.getUserRole(request));
    }
}