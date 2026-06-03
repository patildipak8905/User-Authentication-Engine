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
import java.io.*;
import java.nio.file.Files;

/**
 * Streams a document file to the browser for download.
 * Access check happens before any byte is sent.
 *
 * GET /docs/download?id=1
 */
public class DocumentDownloadServlet extends HttpServlet {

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

        int    docId  = ValidationUtil.parseIntSafe(idParam, -1);
        String role   = SessionUtil.getUserRole(request);
        int    userId = SessionUtil.getUserId(request);

        try {
            // Engine access check — role + permission verified
            Document document = documentService.getDocumentById(docId, role);

            if (document == null) {
                response.sendRedirect(request.getContextPath() +
                    "/views/error/403.jsp");
                return;
            }

            // Locate file on disk
            File file = new File(document.getFilePath());

            if (!file.exists() || !file.isFile()) {
                request.setAttribute("errorMessage",
                    "File not found on server.");
                request.getRequestDispatcher("/views/document/list.jsp")
                       .forward(request, response);
                return;
            }

            // Log download BEFORE streaming
            AuditLog log = new AuditLog(
                userId,
                AppConstants.ACTION_DOWNLOAD_DOCUMENT,
                "/docs/download?id=" + docId,
                SessionUtil.getClientIp(request),
                AppConstants.LOG_SUCCESS
            );
            log.setDetails("Downloaded: " + document.getFileName());
            auditDAO.save(log);

            // Set response headers for file download
            String mimeType = Files.probeContentType(file.toPath());
            if (mimeType == null) mimeType = "application/octet-stream";

            response.setContentType(mimeType);
            response.setContentLengthLong(file.length());
            response.setHeader("Content-Disposition",
                "attachment; filename=\"" + document.getFileName() + "\"");

            // Stream file bytes to browser
            try (InputStream  in  = new FileInputStream(file);
                 OutputStream out = response.getOutputStream()) {

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush();
            }

        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/docs/list");
        }
    }
}