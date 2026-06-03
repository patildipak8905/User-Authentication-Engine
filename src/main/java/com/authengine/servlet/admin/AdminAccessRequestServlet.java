package com.authengine.servlet.admin;

import com.authengine.dao.impl.AccessRequestDAOImpl;
import com.authengine.dao.impl.AuditDAOImpl;
import com.authengine.dao.impl.PermissionDAOImpl;
import com.authengine.dao.interfaces.IAccessRequestDAO;
import com.authengine.dao.interfaces.IAuditDAO;
import com.authengine.dao.interfaces.IPermissionDAO;
import com.authengine.model.AccessRequest;
import com.authengine.model.AuditLog;
import com.authengine.model.Permission;
import com.authengine.model.User;
import com.authengine.util.AppConstants;
import com.authengine.util.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Admin manages access requests.
 *
 * GET  /admin/requests                          → show all requests (pending first)
 * POST /admin/requests?action=approve&id=X      → approve + auto-grant permission in DB
 * POST /admin/requests?action=reject&id=X       → reject + save review note
 * POST /admin/requests?action=revoke&id=X       → revoke a previously approved permission
 *
 * FIX: Permission granting was previously commented out.
 *      Now correctly inserts into user_permissions when approved,
 *      and deletes from user_permissions when revoked.
 *
 * INDUSTRY NOTE: After the DB grant, the user's existing session will pick up
 *      the new permission on their NEXT page load because AuthenticationFilter
 *      now reloads permissions from DB on every request.
 */
public class AdminAccessRequestServlet extends HttpServlet {

    private final IAccessRequestDAO requestDAO    = new AccessRequestDAOImpl();
    private final IPermissionDAO    permissionDAO = new PermissionDAOImpl();
    private final IAuditDAO         auditDAO      = new AuditDAOImpl();

    // ── GET — show all requests ───────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            List<AccessRequest> allRequests = requestDAO.findAll();
            req.setAttribute("accessRequests", allRequests);
            req.setAttribute("pendingCount", requestDAO.countPending());

            req.getRequestDispatcher("/views/admin/access-requests.jsp")
               .forward(req, resp);

        } catch (Exception e) {
            req.setAttribute("errorMessage", "Could not load access requests: " + e.getMessage());
            req.getRequestDispatcher("/views/admin/access-requests.jsp")
               .forward(req, resp);
        }
    }

    // ── POST — approve / reject / revoke ─────────────────────

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        // Get logged-in admin from session
        User admin = SessionUtil.getLoggedInUser(req);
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
                    + "/admin/requests?error=Request+not+found.");
                return;
            }

            switch (action) {

                // ─────────────────────────────────────────────
                // APPROVE: update status + grant permission in DB
                // ─────────────────────────────────────────────
                case "approve": {

                    // 1. Mark the request as APPROVED
                    requestDAO.updateStatus(requestId, "APPROVED",
                        admin.getId(), reviewNote.isEmpty() ? "Approved by admin" : reviewNote);

                    // 2. Look up the Permission record by name
                    Permission perm = permissionDAO.findByName(accessReq.getPermissionName());

                    if (perm != null) {
                        // 3. Check if the user already has this permission
                        boolean alreadyHas = permissionDAO.hasPermission(
                            accessReq.getUserId(), accessReq.getPermissionName());

                        if (!alreadyHas) {
                            // 4. ACTUALLY GRANT the permission — inserts into user_permissions
                            permissionDAO.grantPermission(
                                accessReq.getUserId(),
                                perm.getId(),
                                admin.getId()
                            );
                        }
                    }

                    // 5. Write audit log for traceability
                    AuditLog log = new AuditLog(
                        admin.getId(),
                        AppConstants.ACTION_PERMISSION_CHANGE,
                        "/admin/requests",
                        SessionUtil.getClientIp(req),
                        AppConstants.LOG_SUCCESS
                    );
                    log.setDetails("Admin '" + admin.getFullName() +
                        "' approved request #" + requestId +
                        " — granted [" + accessReq.getPermissionName() +
                        "] to user ID " + accessReq.getUserId());
                    auditDAO.save(log);

                    resp.sendRedirect(req.getContextPath()
                        + "/admin/requests?success=Request+approved+and+permission+granted.");
                    break;
                }

                // ─────────────────────────────────────────────
                // REJECT: update status only (no permission change)
                // ─────────────────────────────────────────────
                case "reject": {

                    requestDAO.updateStatus(requestId, "REJECTED",
                        admin.getId(),
                        reviewNote.isEmpty() ? "Rejected by admin" : reviewNote);

                    // Audit log
                    AuditLog log = new AuditLog(
                        admin.getId(),
                        AppConstants.ACTION_PERMISSION_CHANGE,
                        "/admin/requests",
                        SessionUtil.getClientIp(req),
                        AppConstants.LOG_DENIED
                    );
                    log.setDetails("Admin '" + admin.getFullName() +
                        "' rejected request #" + requestId +
                        " for [" + accessReq.getPermissionName() +
                        "] from user ID " + accessReq.getUserId() +
                        (reviewNote.isEmpty() ? "" : " — Note: " + reviewNote));
                    auditDAO.save(log);

                    resp.sendRedirect(req.getContextPath()
                        + "/admin/requests?success=Request+rejected.");
                    break;
                }

                // ─────────────────────────────────────────────
                // REVOKE: remove permission from user_permissions
                // ─────────────────────────────────────────────
                case "revoke": {

                    Permission perm = permissionDAO.findByName(accessReq.getPermissionName());
                    if (perm != null) {
                        permissionDAO.revokePermission(accessReq.getUserId(), perm.getId());
                    }

                    // Update the request status back to REJECTED to show it was revoked
                    requestDAO.updateStatus(requestId, "REJECTED",
                        admin.getId(), "Permission revoked by admin");

                    // Audit log
                    AuditLog log = new AuditLog(
                        admin.getId(),
                        AppConstants.ACTION_PERMISSION_CHANGE,
                        "/admin/requests",
                        SessionUtil.getClientIp(req),
                        AppConstants.LOG_SUCCESS
                    );
                    log.setDetails("Admin '" + admin.getFullName() +
                        "' REVOKED [" + accessReq.getPermissionName() +
                        "] from user ID " + accessReq.getUserId());
                    auditDAO.save(log);

                    resp.sendRedirect(req.getContextPath()
                        + "/admin/requests?success=Permission+revoked+successfully.");
                    break;
                }

                default:
                    resp.sendRedirect(req.getContextPath() + "/admin/requests");
            }

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath()
                + "/admin/requests?error=Invalid+request+ID.");
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath()
                + "/admin/requests?error=Could+not+process+request:+" + e.getMessage());
        }
    }
}