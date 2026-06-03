package com.authengine.servlet.document;

import com.authengine.dao.impl.AccessRequestDAOImpl;
import com.authengine.dao.interfaces.IAccessRequestDAO;
import com.authengine.model.AccessRequest;
import com.authengine.model.User;
import com.authengine.util.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Shows the logged-in user their own access request history.
 *
 * GET /docs/my-requests
 *   → Loads all requests submitted by the current user and forwards
 *     to the my-requests.jsp view.
 *
 * This page is visible to ALL roles (USER, MANAGER, ADMIN).
 * Admins are more likely to use /admin/requests, but this page
 * shows what they themselves have requested.
 */
public class MyRequestsServlet extends HttpServlet {

    private final IAccessRequestDAO requestDAO = new AccessRequestDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        User loggedUser = SessionUtil.getLoggedInUser(req);

        // Safety check — AuthenticationFilter already handles unauthenticated users
        if (loggedUser == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        try {
            List<AccessRequest> myRequests =
                requestDAO.findByUserId(loggedUser.getId());

            // Summary counts for the page header
            long pendingCount  = myRequests.stream()
                .filter(AccessRequest::isPending).count();
            long approvedCount = myRequests.stream()
                .filter(AccessRequest::isApproved).count();
            long rejectedCount = myRequests.stream()
                .filter(AccessRequest::isRejected).count();

            req.setAttribute("myRequests",    myRequests);
            req.setAttribute("pendingCount",  (int) pendingCount);
            req.setAttribute("approvedCount", (int) approvedCount);
            req.setAttribute("rejectedCount", (int) rejectedCount);

            req.getRequestDispatcher("/views/admin/my-requests.jsp")
               .forward(req, resp);

        } catch (Exception e) {
            req.setAttribute("errorMessage",
                "Could not load your requests. Please try again.");
            req.getRequestDispatcher("/views/admin/my-requests.jsp")
               .forward(req, resp);
        }
    }
}
