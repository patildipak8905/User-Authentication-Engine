package com.authengine.servlet.admin;

import com.authengine.service.impl.AdminServiceImpl;
import com.authengine.service.interfaces.IAdminService;
import com.authengine.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Admin user management.
 *
 * GET  /admin/users          → list all users
 * POST /admin/users?action=  → lock / unlock / deactivate a user
 */
public class UserManagementServlet extends HttpServlet {

    private final IAdminService adminService = new AdminServiceImpl();

    // ── GET — List all users ──────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            request.setAttribute("users", adminService.getAllUsers());
            request.setAttribute("roles", adminService.getAllRoles());

            request.getRequestDispatcher("/views/admin/users.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            request.setAttribute("errorMessage", "Could not load users.");
            request.getRequestDispatcher("/views/admin/users.jsp")
                   .forward(request, response);
        }
    }

    // ── POST — Lock / Unlock / Deactivate ────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String action  = request.getParameter("action");
        String userIdP = request.getParameter("userId");

        if (!ValidationUtil.isPositiveInt(userIdP)) {
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }

        int targetUserId = ValidationUtil.parseIntSafe(userIdP, -1);

        try {
            switch (action != null ? action : "") {
                case "lock":
                    adminService.lockUser(targetUserId);
                    break;
                case "unlock":
                    adminService.unlockUser(targetUserId);
                    break;
                case "deactivate":
                    adminService.deactivateUser(targetUserId);
                    break;
                default:
                    break;
            }
            response.sendRedirect(request.getContextPath() +
                "/admin/users?success=User+updated+successfully.");

        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() +
                "/admin/users?error=Action+failed.+Try+again.");
        }
    }
}