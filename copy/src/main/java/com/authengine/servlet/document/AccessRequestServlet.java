package com.authengine.servlet.document;

import com.authengine.dao.impl.AccessRequestDAOImpl;
import com.authengine.dao.interfaces.IAccessRequestDAO;
import com.authengine.model.AccessRequest;
import com.authengine.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Handles user access requests.
 *
 * GET  /docs/request-access?permission=DOWNLOAD_DOCUMENT
 *      → shows the request form pre-filled with permission name
 *
 * POST /docs/request-access
 *      → saves the request, redirects back to docs list with message
 */
public class AccessRequestServlet extends HttpServlet {

    private final IAccessRequestDAO requestDAO = new AccessRequestDAOImpl();

    // ── GET — show the request form ───────────────────────────

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        // Pre-fill the permission from the query param
        // e.g. ?permission=DOWNLOAD_DOCUMENT
        String permission = req.getParameter("permission");
        if (permission == null || permission.isBlank()) {
            permission = "DOWNLOAD_DOCUMENT"; // safe default
        }

        req.setAttribute("requestedPermission", permission);
        req.getRequestDispatcher("/views/document/request-access.jsp")
           .forward(req, resp);
    }

    // ── POST — save the request ───────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session    = req.getSession(false);
        User        loggedUser = (session != null)
                ? (User) session.getAttribute("loggedInUser") : null;

        if (loggedUser == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String permission  = req.getParameter("permission");
        String reason      = req.getParameter("reason");
        String daysStr     = req.getParameter("durationDays");

        // Basic validation
        if (permission == null || permission.isBlank() ||
            reason     == null || reason.isBlank()) {

            req.setAttribute("errorMessage", "Permission and reason are required.");
            req.setAttribute("requestedPermission", permission);
            req.getRequestDispatcher("/views/document/request-access.jsp")
               .forward(req, resp);
            return;
        }

        int durationDays = 7; // default
        try {
            durationDays = Integer.parseInt(daysStr);
            if (durationDays < 1 || durationDays > 90) durationDays = 7;
        } catch (NumberFormatException ignored) {}

        try {
            // Block duplicate pending requests for same permission
            if (requestDAO.hasPendingRequest(loggedUser.getId(), permission)) {
                resp.sendRedirect(req.getContextPath()
                    + "/docs/list?error=You already have a pending request for this permission.");
                return;
            }

            AccessRequest accessReq = new AccessRequest(
                loggedUser.getId(), permission, reason, durationDays
            );
            requestDAO.save(accessReq);

            resp.sendRedirect(req.getContextPath()
                + "/docs/list?success=Your access request has been submitted. "
                + "Admin will review it shortly.");

        } catch (Exception e) {
            req.setAttribute("errorMessage",
                "Could not submit request. Please try again.");
            req.setAttribute("requestedPermission", permission);
            req.getRequestDispatcher("/views/document/request-access.jsp")
               .forward(req, resp);
        }
    }
}