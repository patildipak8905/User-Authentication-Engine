package com.authengine.servlet.document;

import com.authengine.dao.impl.AuditDAOImpl;
import com.authengine.dao.interfaces.IAuditDAO;
import com.authengine.model.AuditLog;
import com.authengine.model.Document;
import com.authengine.service.impl.DocumentServiceImpl;
import com.authengine.service.interfaces.IDocumentService;
import com.authengine.util.AppConstants;
import com.authengine.util.SessionUtil;
import com.authengine.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Shows details of a single document.
 * Engine checks access before showing anything.
 *
 * GET /docs/view?id=1
 */
public class DocumentViewServlet extends HttpServlet {

    private final IDocumentService documentService = new DocumentServiceImpl();
    private final IAuditDAO        auditDAO        = new AuditDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");

        if (!ValidationUtil.isPositiveInt(idParam)) {
            response.sendRedirect(request.getContextPath() + "/docs/list");
            return;
        }

        int    docId = ValidationUtil.parseIntSafe(idParam, -1);
        String role  = SessionUtil.getUserRole(request);
        int    userId= SessionUtil.getUserId(request);

        try {
            // Service performs role-based access check internally
            Document document = documentService.getDocumentById(docId, role);

            if (document == null) {
                // Document not found OR access denied
                response.sendRedirect(request.getContextPath() +
                    "/views/error/403.jsp");
                return;
            }

            // Log the view action
            AuditLog log = new AuditLog(
                userId,
                AppConstants.ACTION_VIEW_DOCUMENT,
                "/docs/view?id=" + docId,
                SessionUtil.getClientIp(request),
                AppConstants.LOG_SUCCESS
            );
            log.setDetails("Viewed: " + document.getTitle());
            auditDAO.save(log);

            request.setAttribute("document", document);
            request.getRequestDispatcher("/views/document/view.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            request.setAttribute("errorMessage",
                "Could not load document.");
            request.getRequestDispatcher("/views/document/list.jsp")
                   .forward(request, response);
        }
    }
}