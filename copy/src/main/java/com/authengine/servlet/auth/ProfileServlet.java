package com.authengine.servlet.auth;

import com.authengine.dao.impl.UserDAOImpl;
import com.authengine.dao.interfaces.IUserDAO;
import com.authengine.model.User;
import com.authengine.util.PasswordUtil;
import com.authengine.util.SessionUtil;
import com.authengine.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Profile page — lets any logged-in user update their own info.
 *
 * GET  /profile  → show profile form pre-filled with current data
 * POST /profile  → save name/email changes OR change password
 *
 * Two separate POST actions are handled:
 *   action=updateProfile  → update full name + email
 *   action=changePassword → change password (requires current password)
 */
public class ProfileServlet extends HttpServlet {

    private final IUserDAO userDAO = new UserDAOImpl();

    // ── GET — Show profile form ───────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Load fresh user data from DB (not just session) so it's always current
        int userId = SessionUtil.getUserId(request);
        try {
            User user = userDAO.findById(userId);
            request.setAttribute("profileUser", user);
        } catch (Exception e) {
            request.setAttribute("profileUser", SessionUtil.getLoggedInUser(request));
        }

        request.getRequestDispatcher("/views/auth/profile.jsp")
               .forward(request, response);
    }

    // ── POST — Save changes ───────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        int    userId = SessionUtil.getUserId(request);

        if ("updateProfile".equals(action)) {
            handleUpdateProfile(request, response, userId);
        } else if ("changePassword".equals(action)) {
            handleChangePassword(request, response, userId);
        } else {
            response.sendRedirect(request.getContextPath() + "/profile");
        }
    }

    // ── Update name + email ───────────────────────────────────
    private void handleUpdateProfile(HttpServletRequest request,
                                     HttpServletResponse response,
                                     int userId)
            throws ServletException, IOException {

        String fullName = request.getParameter("fullName");
        String email    = request.getParameter("email");

        // Validate
        if (ValidationUtil.isEmpty(fullName) || ValidationUtil.isEmpty(email)) {
            forwardWithError(request, response, "Name and email are required.", userId);
            return;
        }
        if (!ValidationUtil.isValidName(fullName)) {
            forwardWithError(request, response,
                "Name must be 2–100 characters, letters only.", userId);
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            forwardWithError(request, response, "Please enter a valid email address.", userId);
            return;
        }

        try {
            // Check if the new email is taken by a DIFFERENT user
            User existing = userDAO.findByEmail(email.trim().toLowerCase());
            if (existing != null && existing.getId() != userId) {
                forwardWithError(request, response,
                    "That email is already used by another account.", userId);
                return;
            }

            userDAO.updateProfile(userId, fullName.trim(), email.trim().toLowerCase());

            // Refresh session with new name + email
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.setAttribute("userName",  fullName.trim());
                session.setAttribute("userEmail", email.trim().toLowerCase());
                // Reload full user object into session
                User updated = userDAO.findById(userId);
                if (updated != null) {
                    session.setAttribute("loggedInUser", updated);
                }
            }

            request.setAttribute("successMessage", "Profile updated successfully.");
            request.setAttribute("activeTab", "profile");
            forwardToProfile(request, response, userId);

        } catch (Exception e) {
            forwardWithError(request, response,
                "Could not update profile. Please try again.", userId);
        }
    }

    // ── Change password ───────────────────────────────────────
    private void handleChangePassword(HttpServletRequest request,
                                      HttpServletResponse response,
                                      int userId)
            throws ServletException, IOException {

        String currentPassword = request.getParameter("currentPassword");
        String newPassword     = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        // Validate all fields present
        if (ValidationUtil.isEmpty(currentPassword)
                || ValidationUtil.isEmpty(newPassword)
                || ValidationUtil.isEmpty(confirmPassword)) {
            forwardWithPasswordError(request, response,
                "All password fields are required.", userId);
            return;
        }

        // New passwords must match
        if (!newPassword.equals(confirmPassword)) {
            forwardWithPasswordError(request, response,
                "New passwords do not match.", userId);
            return;
        }

        // Strength check
        String strengthError = PasswordUtil.validateStrength(newPassword);
        if (strengthError != null) {
            forwardWithPasswordError(request, response, strengthError, userId);
            return;
        }

        try {
            // Verify current password against DB
            User user = userDAO.findById(userId);
            if (user == null || !PasswordUtil.verify(currentPassword, user.getPasswordHash())) {
                forwardWithPasswordError(request, response,
                    "Current password is incorrect.", userId);
                return;
            }

            // Don't allow same password
            if (PasswordUtil.verify(newPassword, user.getPasswordHash())) {
                forwardWithPasswordError(request, response,
                    "New password must be different from current password.", userId);
                return;
            }

            userDAO.updatePassword(userId, PasswordUtil.hash(newPassword));

            request.setAttribute("successMessage", "Password changed successfully.");
            request.setAttribute("activeTab", "password");
            forwardToProfile(request, response, userId);

        } catch (Exception e) {
            forwardWithPasswordError(request, response,
                "Could not change password. Please try again.", userId);
        }
    }

    // ── Helpers ───────────────────────────────────────────────

    private void forwardWithError(HttpServletRequest request,
                                  HttpServletResponse response,
                                  String error, int userId)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", error);
        request.setAttribute("activeTab", "profile");
        forwardToProfile(request, response, userId);
    }

    private void forwardWithPasswordError(HttpServletRequest request,
                                          HttpServletResponse response,
                                          String error, int userId)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", error);
        request.setAttribute("activeTab", "password");
        forwardToProfile(request, response, userId);
    }

    private void forwardToProfile(HttpServletRequest request,
                                  HttpServletResponse response,
                                  int userId)
            throws ServletException, IOException {
        try {
            User user = userDAO.findById(userId);
            request.setAttribute("profileUser", user);
        } catch (Exception e) {
            request.setAttribute("profileUser", SessionUtil.getLoggedInUser(request));
        }
        request.getRequestDispatcher("/views/auth/profile.jsp")
               .forward(request, response);
    }
}