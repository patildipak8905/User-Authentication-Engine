package com.authengine.servlet.admin;

import com.authengine.service.impl.AdminServiceImpl;
import com.authengine.service.interfaces.IAdminService;
import com.authengine.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Shows the activity audit log to admin.
 *
 * GET /admin/logs           → all logs
 * GET /admin/logs?userId=1  → logs for a specific user
 */
public class AuditLogServlet extends HttpServlet {

    private final IAdminService adminService = new AdminServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String userIdP = request.getParameter("userId");

        try {
            if (ValidationUtil.isPositiveInt(userIdP)) {
                // Filter logs by specific user
                int targetUserId = ValidationUtil.parseIntSafe(userIdP, -1);
                request.setAttribute("logs",
                    adminService.getLogsByUser(targetUserId));
                request.setAttribute("filterUser",
                    adminService.getUserById(targetUserId));
            } else {
                // All logs
                request.setAttribute("logs", adminService.getAllLogs());
            }

            request.getRequestDispatcher("/views/admin/logs.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            request.setAttribute("errorMessage", "Could not load logs.");
            request.getRequestDispatcher("/views/admin/logs.jsp")
                   .forward(request, response);
        }
    }
}