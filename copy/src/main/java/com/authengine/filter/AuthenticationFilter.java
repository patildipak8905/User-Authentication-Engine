package com.authengine.filter;

import com.authengine.model.User;
import com.authengine.util.AppConstants;
import com.authengine.util.SessionUtil;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * FILTER 1 — Authentication Filter
 *
 * Runs before every request to /dashboard/*, /docs/*, /admin/*
 *
 * What it does:
 *   1. Checks if a valid session exists
 *   2. If no session → redirect to login page
 *   3. If session exists but user is locked/inactive → force logout
 *   4. If session valid → let request through to the servlet
 *
 * This filter is registered in web.xml and runs automatically.
 * No servlet needs to check login status manually.
 */
public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Nothing to initialize
    }

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();

        // ── Step 1: Skip filter for static resources ──────────
        if (isStaticResource(requestURI)) {
            chain.doFilter(request, response);
            return;
        }

        // ── Step 2: Check if user is logged in ────────────────
        User loggedInUser = SessionUtil.getLoggedInUser(request);

        if (loggedInUser == null) {
            // No session — redirect to login
            // Save the originally requested URL so we can redirect
            // back after successful login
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
            // Account got locked after login (admin action)
            // Force logout and redirect to login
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

        // ── Step 4: Session is valid — pass through ───────────
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Nothing to clean up
    }

    /**
     * Returns true if the URL is a static resource (CSS, JS, images).
     * Static resources never need authentication.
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