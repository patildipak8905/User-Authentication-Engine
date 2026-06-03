package com.authengine.servlet.document;

import com.authengine.model.Document;
import com.authengine.service.impl.DocumentServiceImpl;
import com.authengine.service.interfaces.IDocumentService;
import com.authengine.util.SessionUtil;
import com.authengine.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.Files;

/**
 * Serves a document INLINE for viewing in the browser.
 * Content-Disposition: inline  → browser displays it
 * Content-Disposition: attachment → browser downloads it
 *
 * This servlet uses INLINE so the file shows inside our modal iframe.
 * No download headers are set — user cannot save from here.
 *
 * GET /docs/preview?id=1
 */
public class DocumentPreviewServlet extends HttpServlet {

    private final IDocumentService documentService = new DocumentServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");

        if (!ValidationUtil.isPositiveInt(idParam)) {
            response.sendError(404);
            return;
        }

        int    docId = ValidationUtil.parseIntSafe(idParam, -1);
        String role  = SessionUtil.getUserRole(request);

        try {
            // Access check — same as view
            Document document = documentService.getDocumentById(docId, role);

            if (document == null) {
                response.sendError(403, "Access denied");
                return;
            }

            File file = new File(document.getFilePath());

            if (!file.exists() || !file.isFile()) {
                response.sendError(404, "File not found");
                return;
            }

            // Detect MIME type
            String mimeType = Files.probeContentType(file.toPath());
            if (mimeType == null) mimeType = "application/octet-stream";

            // Set headers for INLINE display — key difference from download
            response.setContentType(mimeType);
            response.setContentLengthLong(file.length());
            response.setHeader("Content-Disposition",
                "inline; filename=\"" + document.getFileName() + "\"");

            // Prevent caching
            response.setHeader("Cache-Control", "no-store");

            // Stream file to browser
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
            response.sendError(500, "Preview error");
        }
    }
}