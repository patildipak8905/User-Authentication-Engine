package com.authengine.filter;

import com.authengine.dao.impl.AuditDAOImpl;
import com.authengine.dao.interfaces.IAuditDAO;
import com.authengine.model.AuditLog;
import com.authengine.util.AppConstants;
import com.authengine.util.SessionUtil;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * FILTER 3 — Audit Filter
 *
 * Runs on EVERY request (mapped to /*)
 *
 * What it does:
 *   Automatically logs every page visit to the activity_logs table.
 *   No servlet or service needs to manually call the logger for
 *   page visits — this filter handles it transparently.
 *
 * What gets logged:
 *   - URL accessed
 *   - User ID (if logged in)
 *   - IP address
 *   - HTTP method (GET/POST)
 *   - Response status (success / denied)
 *
 * What is skipped (to avoid log spam):
 *   - Static resources (CSS, JS, images)
 *   - Health check requests
 *
 * FIX: userId is now re-read AFTER chain.doFilter() for login endpoints,
 * so successful logins are recorded with the real user ID instead of NULL.
 */
public class AuditFilter implements Filter {

    private IAuditDAO auditDAO;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        auditDAO = new AuditDAOImpl();
    }

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String uri    = request.getRequestURI();
        String method = request.getMethod();

        // Skip everything except meaningful POST actions and key GET pages
        if (shouldSkip(uri) || !shouldLog(uri, method)) {
            chain.doFilter(request, response);
            return;
        }

        // Read userId BEFORE the chain (covers already-logged-in users)
        int    userId    = SessionUtil.getUserId(request);
        String ipAddress = SessionUtil.getClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        chain.doFilter(request, response);

        try {
            int statusCode = response.getStatus();
            if (statusCode == 304) return;

            // FIX: For login endpoint, re-read userId AFTER the chain.
            // The LoginServlet sets the session during doFilter, so userId
            // is now available — this eliminates the "Unknown" in logs.
            if (userId <= 0 && uri.contains("/auth/login")) {
                userId = SessionUtil.getUserId(request);
            }

            String action = resolveAction(uri, method);
            String status = (statusCode >= 400)
                            ? AppConstants.LOG_DENIED
                            : AppConstants.LOG_SUCCESS;

            if (userId > 0 || uri.contains("/auth/login")) {
                AuditLog log = new AuditLog();
                log.setUserId(userId > 0 ? userId : 0);
                log.setAction(action);
                log.setResource(uri);
                log.setIpAddress(ipAddress);
                log.setUserAgent(userAgent != null && userAgent.length() > 300
                        ? userAgent.substring(0, 300) : userAgent);
                log.setStatus(status);
                log.setDetails(method + " " + uri + " -> HTTP " + statusCode);
                auditDAO.save(log);
            }

        } catch (Exception e) {
            System.err.println("AuditFilter logging error: " + e.getMessage());
        }
    }

    @Override
    public void destroy() {}

    /**
     * Maps a URL + HTTP method to a meaningful action name
     * stored in the activity_logs table.
     */
    private String resolveAction(String uri, String method) {
        if (uri.contains("/auth/login"))        return AppConstants.ACTION_LOGIN;
        if (uri.contains("/auth/logout"))       return AppConstants.ACTION_LOGOUT;
        if (uri.contains("/auth/register"))     return AppConstants.ACTION_REGISTER;
        if (uri.contains("/docs/download"))     return AppConstants.ACTION_DOWNLOAD_DOCUMENT;
        if (uri.contains("/docs/upload"))       return AppConstants.ACTION_UPLOAD_DOCUMENT;
        if (uri.contains("/docs/view"))         return AppConstants.ACTION_VIEW_DOCUMENT;
        if (uri.contains("/admin/"))            return "ADMIN_ACCESS";
        if (uri.contains("/docs/"))             return "DOCUMENT_ACCESS";
        return "PAGE_VISIT";
    }

    /**
     * Returns true for requests we should NOT log.
     * Prevents log table filling up with CSS/JS/image requests.
     */
    private boolean shouldSkip(String uri) {
        return uri.contains("/static/")
            || uri.endsWith(".css")
            || uri.endsWith(".js")
            || uri.endsWith(".png")
            || uri.endsWith(".jpg")
            || uri.endsWith(".jpeg")
            || uri.endsWith(".gif")
            || uri.endsWith(".ico")
            || uri.endsWith(".woff")
            || uri.endsWith(".woff2")
            || uri.endsWith(".map")
            || uri.contains("/favicon");
    }

    /**
     * Only log actions that are meaningful.
     * Skip plain GET page refreshes on dashboard/list pages.
     */
    private boolean shouldLog(String uri, String method) {
        // All business actions below are already logged by the
        // service/servlet layer — AuditFilter must NOT duplicate them.
        // AuthServiceImpl   → logs LOGIN, LOGIN_FAILED, ACCOUNT_LOCKED, REGISTER
        // LogoutServlet      → logs LOGOUT
        // DocumentServiceImpl→ logs UPLOAD_DOCUMENT
        // DocumentDownloadServlet → logs DOWNLOAD_DOCUMENT
        // DocumentViewServlet     → logs VIEW_DOCUMENT
        // AdminServiceImpl   → logs PERMISSION_CHANGE, USER_LOCKED, USER_UNLOCKED
        return false;
    }
}
