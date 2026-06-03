package com.authengine.servlet.admin;

import com.authengine.service.impl.AdminServiceImpl;
import com.authengine.service.interfaces.IAdminService;
import com.authengine.util.SessionUtil;
import com.authengine.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin permission management.
 *
 * GET  /admin/permissions?userId=1 → show permissions form for a user
 * POST /admin/permissions          → save updated permissions
 */
public class PermissionServlet extends HttpServlet {

    private final IAdminService adminService = new AdminServiceImpl();

    // ── GET — Show permission form for a user ─────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String userIdP = request.getParameter("userId");

        if (!ValidationUtil.isPositiveInt(userIdP)) {
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }

        int targetUserId = ValidationUtil.parseIntSafe(userIdP, -1);

        try {
            // Load the user and all available permissions
            request.setAttribute("targetUser",
                adminService.getUserById(targetUserId));
            request.setAttribute("allPermissions",
                adminService.getAllPermissions());
            request.setAttribute("allRoles",
                adminService.getAllRoles());

            request.getRequestDispatcher("/views/admin/permissions.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/admin/users");
        }
    }

    // ── POST — Save permissions for a user ────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String userIdP = request.getParameter("userId");
        String roleIdP = request.getParameter("roleId");

        if (!ValidationUtil.isPositiveInt(userIdP)) {
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }

        int targetUserId = ValidationUtil.parseIntSafe(userIdP, -1);
        int adminId      = SessionUtil.getUserId(request);

        try {
            // Update role if provided
            if (ValidationUtil.isPositiveInt(roleIdP)) {
                int roleId = ValidationUtil.parseIntSafe(roleIdP, -1);
                // Remove existing roles first
                var currentRoles = adminService.getAllRoles();
                for (var role : currentRoles) {
                    try {
                        adminService.removeRole(targetUserId, role.getId());
                    } catch (Exception ignored) {}
                }
                // Assign new role
                adminService.assignRole(targetUserId, roleId, adminId);
            }

            // Get selected permission IDs from checkboxes
            String[] permValues = request.getParameterValues("permissions");
            List<Integer> permIds = new ArrayList<>();
            if (permValues != null) {
                for (String val : permValues) {
                    if (ValidationUtil.isPositiveInt(val)) {
                        permIds.add(ValidationUtil.parseIntSafe(val, -1));
                    }
                }
            }

            // Update all permissions in one atomic operation
            adminService.updateUserPermissions(targetUserId, permIds, adminId);

            response.sendRedirect(request.getContextPath() +
                "/admin/users?success=Permissions+updated+successfully.");

        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() +
                "/admin/permissions?userId=" + targetUserId +
                "&error=Update+failed.+Try+again.");
        }
    }
}