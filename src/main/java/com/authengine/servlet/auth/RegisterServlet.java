package com.authengine.servlet.auth;

import com.authengine.service.impl.AuthServiceImpl;
import com.authengine.service.interfaces.IAuthService;
import com.authengine.util.SessionUtil;
import com.authengine.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Handles new user registration.
 *
 * GET  /auth/register → show registration form
 * POST /auth/register → validate, create user, redirect to login
 */
public class RegisterServlet extends HttpServlet {

    private final IAuthService authService = new AuthServiceImpl();

    // ── GET — Show registration form ──────────────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Already logged in — no need to register
        if (SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/docs/list");
            return;
        }

        request.getRequestDispatcher("/views/auth/register.jsp")
               .forward(request, response);
    }

    // ── POST — Process registration ───────────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String fullName        = request.getParameter("fullName");
        String email           = request.getParameter("email");
        String password        = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String ipAddress = SessionUtil.getClientIp(request);
        try {
            // Run all validation through service layer
            String validationError = authService.validateRegistration(
                fullName, email, password, confirmPassword
            );

            if (validationError != null) {
                // Send back to form with error and preserve entered values
                request.setAttribute("errorMessage", validationError);
                request.setAttribute("fullNameValue",
                    ValidationUtil.escapeHtml(fullName));
                request.setAttribute("emailValue",
                    ValidationUtil.escapeHtml(email));
                request.getRequestDispatcher("/views/auth/register.jsp")
                       .forward(request, response);
                return;
            }

            // Validation passed — create the user
            int newUserId = authService.register(fullName, email, password, ipAddress);
            if (newUserId > 0) {
                // Registration successful — redirect to login with success message
                response.sendRedirect(request.getContextPath() +
                    "/auth/login?success=Registration+successful.+Please+log+in.");
            } else {
                request.setAttribute("errorMessage",
                    "Registration failed. Please try again.");
                request.getRequestDispatcher("/views/auth/register.jsp")
                       .forward(request, response);
            }

        } catch (Exception e) {
            request.setAttribute("errorMessage",
                "A system error occurred. Please try again.");
            request.getRequestDispatcher("/views/auth/register.jsp")
                   .forward(request, response);
        }
    }
}