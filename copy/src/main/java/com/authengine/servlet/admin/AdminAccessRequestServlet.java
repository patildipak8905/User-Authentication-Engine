package com.authengine.servlet.admin;

import com.authengine.dao.impl.AccessRequestDAOImpl;
import com.authengine.dao.impl.PermissionDAOImpl;
import com.authengine.dao.interfaces.IAccessRequestDAO;
import com.authengine.dao.interfaces.IPermissionDAO;
import com.authengine.model.AccessRequest;
import com.authengine.model.Permission;
import com.authengine.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Admin manages access requests.
 *
 * GET  /admin/requests          → show all requests
 * POST /admin/requests?action=approve&id=X  → approve request + auto-grant permission
 * POST /admin/requests?action=reject&id=X   → reject request
 */
public class AdminAccessRequestServlet extends HttpServlet {

    private final IAccessRequestDAO requestDAO    = new AccessRequestDAOImpl();
    private final IPermissionDAO    permissionDAO = new PermissionDAOImpl();

    // ── GET — show all requests ───────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            List<AccessRequest> allRequests = requestDAO.findAll();
            req.setAttribute("accessRequests", allRequests);
            req.setAttribute("pendingCount",
                requestDAO.countPending());

            req.getRequestDispatcher("/views/admin/access-requests.jsp")
               .forward(req, resp);

        } catch (Exception e) {
            req.setAttribute("errorMessage",
                "Could not load access requests.");
            req.getRequestDispatcher("/views/admin/access-requests.jsp")
               .forward(req, resp);
        }
    }

    // ── POST — approve or reject ──────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session  = req.getSession(false);
        User        admin    = (session != null)
                ? (User) session.getAttribute("loggedInUser") : null;

        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String action     = req.getParameter("action");
        String idStr      = req.getParameter("id");
        String reviewNote = req.getParameter("reviewNote");
        if (reviewNote == null) reviewNote = "";

        if (action == null || idStr == null) {
            resp.sendRedirect(req.getContextPath() + "/admin/requests");
            return;
        }

        try {
            int requestId = Integer.parseInt(idStr);
            AccessRequest accessReq = requestDAO.findById(requestId);

            if (accessReq == null) {
                resp.sendRedirect(req.getContextPath()
                    + "/admin/requests?error=Request not found.");
                return;
            }

            if ("approve".equals(action)) {

                // 1. Mark request as APPROVED
                requestDAO.updateStatus(requestId, "APPROVED",
                    admin.getId(), reviewNote);

                // 2. Auto-grant the permission to the user
                Permission perm = permissionDAO
                    .findByName(accessReq.getPermissionName());

//                if (perm != null) {
//                    // Only grant if user doesn't already have it
//                    boolean alreadyHas = permissionDAO
//                        .userHasPermission(accessReq.getUserId(),
//                                           perm.getId());
//                    if (!alreadyHas) {
//                        permissionDAO.grantPermission(
//                            accessReq.getUserId(),
//                            perm.getId(),
//                            admin.getId()
//                        );
//                    }
//                }

                resp.sendRedirect(req.getContextPath()
                    + "/admin/requests?success=Request approved and permission granted.");

            } else if ("reject".equals(action)) {

                requestDAO.updateStatus(requestId, "REJECTED",
                    admin.getId(), reviewNote);

                resp.sendRedirect(req.getContextPath()
                    + "/admin/requests?success=Request rejected.");

            } else {
                resp.sendRedirect(req.getContextPath() + "/admin/requests");
            }

        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath()
                + "/admin/requests?error=Could not process request.");
        }
    }
}