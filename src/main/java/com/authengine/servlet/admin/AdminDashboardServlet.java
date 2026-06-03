package com.authengine.servlet.admin;

import com.authengine.dao.impl.AccessRequestDAOImpl;
import com.authengine.dao.interfaces.IAccessRequestDAO;
import com.authengine.service.impl.AdminServiceImpl;
import com.authengine.service.interfaces.IAdminService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/**
 * Admin dashboard — shows system stats and recent activity.
 * Only reachable by ADMIN role (enforced by AuthorizationFilter).
 *
 * GET /admin/dashboard
 */
public class AdminDashboardServlet extends HttpServlet {

    private final IAdminService     adminService = new AdminServiceImpl();
    private final IAccessRequestDAO requestDAO   = new AccessRequestDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Stats: totalUsers, totalDocuments, totalLogs
            Map<String, Integer> stats = adminService.getDashboardStats();

            // 4th stat — pending access requests
            int pendingRequests = requestDAO.countPending();
            stats.put("pendingRequests", pendingRequests);

            request.setAttribute("stats", stats);

            // 10 most recent logs
            request.setAttribute("recentLogs", adminService.getRecentLogs(10));

            // Pending requests list for the inbox panel (max 5 shown)
            request.setAttribute("pendingList", requestDAO.findPending());

            request.getRequestDispatcher("/views/admin/dashboard.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            request.setAttribute("errorMessage", "Could not load dashboard data.");
            request.getRequestDispatcher("/views/admin/dashboard.jsp")
                   .forward(request, response);
        }
    }
}