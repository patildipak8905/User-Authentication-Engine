package com.authengine.servlet.document;

import com.authengine.dao.impl.AccessRequestDAOImpl;
import com.authengine.dao.impl.AuditDAOImpl;
import com.authengine.dao.interfaces.IAccessRequestDAO;
import com.authengine.model.AccessRequest;
import com.authengine.model.AuditLog;
import com.authengine.model.Document;
import com.authengine.model.User;
import com.authengine.service.impl.DocumentServiceImpl;
import com.authengine.service.interfaces.IDocumentService;
import com.authengine.util.AppConstants;
import com.authengine.util.SessionUtil;
import com.authengine.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class DocumentListServlet extends HttpServlet {

    private final IDocumentService  documentService = new DocumentServiceImpl();
    private final IAccessRequestDAO requestDAO      = new AccessRequestDAOImpl();

    // ── GET — Show document list ──────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String role = SessionUtil.getUserRole(request);
            List<Document> documents = documentService.getDocumentsForRole(role);
            request.setAttribute("documents",  documents);
            request.setAttribute("totalCount", documents.size());

            // Feature 4 — pass user's own recent requests so list.jsp
            // can show a notification banner about their status
            User loggedUser = SessionUtil.getLoggedInUser(request);
            if (loggedUser != null) {
                List<AccessRequest> myRequests =
                    requestDAO.findByUserId(loggedUser.getId());
                request.setAttribute("myRequests", myRequests);
            }

            request.getRequestDispatcher("/views/document/list.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            request.setAttribute("errorMessage",
                "Could not load documents. Please try again.");
            request.getRequestDispatcher("/views/document/list.jsp")
                   .forward(request, response);
        }
    }

    // ── POST — Handle delete action ───────────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String action  = request.getParameter("action");
        String idParam = request.getParameter("docId");

        if ("delete".equals(action) && ValidationUtil.isPositiveInt(idParam)) {
            int    docId  = ValidationUtil.parseIntSafe(idParam, -1);
            String role   = SessionUtil.getUserRole(request);
            int    userId = SessionUtil.getUserId(request);

            try {
                User user = SessionUtil.getLoggedInUser(request);
                boolean canDelete = AppConstants.ROLE_ADMIN.equals(role) ||
                    (user != null && user.hasPermission(
                        AppConstants.PERM_DELETE_DOCUMENT));

                if (canDelete) {
                    documentService.deleteDocument(docId);

                    AuditDAOImpl auditDAO = new AuditDAOImpl();
                    AuditLog log = new AuditLog(
                        userId,
                        AppConstants.ACTION_DELETE_DOCUMENT,
                        "/docs/list",
                        SessionUtil.getClientIp(request),
                        AppConstants.LOG_SUCCESS
                    );
                    log.setDetails("Deleted document ID: " + docId);
                    auditDAO.save(log);

                    response.sendRedirect(request.getContextPath() +
                        "/docs/list?success=Document+deleted+successfully.");
                } else {
                    response.sendRedirect(request.getContextPath() +
                        "/views/error/403.jsp");
                }

            } catch (Exception e) {
                response.sendRedirect(request.getContextPath() +
                    "/docs/list?error=Delete+failed.+Please+try+again.");
            }

        } else {
            response.sendRedirect(request.getContextPath() + "/docs/list");
        }
    }
}