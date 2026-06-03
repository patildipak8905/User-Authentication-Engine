package com.authengine.servlet.auth;

import com.authengine.model.User;
import com.authengine.service.impl.AuthServiceImpl;
import com.authengine.service.interfaces.IAuthService;
import com.authengine.util.SessionUtil;
import com.authengine.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Handles the login page.
 *
 * GET  /auth/login  → show login form
 * POST /auth/login  → process credentials, create session, redirect
 */
public class LoginServlet extends HttpServlet {

    private final IAuthService authService = new AuthServiceImpl();

    // ── GET — Show login form ─────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // If already logged in redirect straight to dashboard
        if (SessionUtil.isLoggedIn(request)) {
            redirectByRole(request, response);
            return;
        }

        // Show the login form
        request.getRequestDispatcher("/views/auth/login.jsp")
               .forward(request, response);
    }

    // ── POST — Process login ──────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String email    = request.getParameter("email");
        String password = request.getParameter("password");

        // Basic empty check before hitting service layer
        if (ValidationUtil.isEmpty(email) || ValidationUtil.isEmpty(password)) {
            request.setAttribute("errorMessage", "Email and password are required.");
            request.getRequestDispatcher("/views/auth/login.jsp")
                   .forward(request, response);
            return;
        }

        try {
            // Attempt login through service layer
        	String ipAddress = SessionUtil.getClientIp(request);
        	User user = authService.login(email, password, ipAddress);
            if (user != null) {
                // ── Success ───────────────────────────────────

                // Invalidate old session first (session fixation protection)
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) oldSession.invalidate();

                // Create fresh session and store user
                SessionUtil.setLoggedInUser(request, user);
             // 👉 ADD THIS BLOCK HERE
                HttpSession session = request.getSession(false);

                if (user.getLastLogin() != null) {
                    session.setAttribute("lastLogin",
                        user.getLastLogin().format(
                            java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")));
                }
                // Redirect to originally requested URL if saved
                String redirectUrl  = (session != null)
                    ? (String) session.getAttribute("redirectAfterLogin")
                    : null;

                if (redirectUrl != null && !redirectUrl.contains("/auth/")) {
                    session.removeAttribute("redirectAfterLogin");
                    response.sendRedirect(request.getContextPath() + redirectUrl);
                } else {
                    redirectByRole(request, response);
                }

            } else {
                // ── Failure ───────────────────────────────────
                String errorMsg = authService.getLoginError(email, password);
                request.setAttribute("errorMessage", errorMsg);
                request.setAttribute("emailValue", ValidationUtil.escapeHtml(email));
                request.getRequestDispatcher("/views/auth/login.jsp")
                       .forward(request, response);
            }

        } catch (Exception e) {
            request.setAttribute("errorMessage",
                "A system error occurred. Please try again.");
            request.getRequestDispatcher("/views/auth/login.jsp")
                   .forward(request, response);
        }
    }

    /**
     * Redirects user to the correct dashboard based on their role.
     * ADMIN → /admin/dashboard
     * Others → /docs/list
     */
    private void redirectByRole(HttpServletRequest request,
                                HttpServletResponse response)
            throws IOException {
        String role = SessionUtil.getUserRole(request);
        String ctx  = request.getContextPath();

        if ("ADMIN".equals(role)) {
            response.sendRedirect(ctx + "/admin/dashboard");
        } else {
            response.sendRedirect(ctx + "/docs/list");
        }
    }
}
