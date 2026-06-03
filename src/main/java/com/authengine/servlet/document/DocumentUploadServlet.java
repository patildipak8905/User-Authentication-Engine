package com.authengine.servlet.document;

import com.authengine.service.impl.DocumentServiceImpl;

import com.authengine.service.interfaces.IDocumentService;
import com.authengine.util.SessionUtil;
import com.authengine.util.ValidationUtil;
import java.io.File;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.IOException;
import java.io.InputStream;
/**
 * Handles document file uploads.
 * Only accessible by MANAGER and ADMIN (enforced by AuthorizationFilter).
 *
 * GET  /docs/upload → show upload form
 * POST /docs/upload → save file and metadata
 */
@MultipartConfig(
    maxFileSize    = 10485760,  // 10 MB per file
    maxRequestSize = 20971520,  // 20 MB total request
    fileSizeThreshold = 1048576 // 1 MB before writing to disk
)
public class DocumentUploadServlet extends HttpServlet {

    private final IDocumentService documentService = new DocumentServiceImpl();

    // ── GET — Show upload form ────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/views/document/upload.jsp")
               .forward(request, response);
    }

    // ── POST — Process upload ─────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String title       = request.getParameter("title");
        String description = request.getParameter("description");
        String accessLevel = request.getParameter("accessLevel");
        int    uploadedBy  = SessionUtil.getUserId(request);

        // Get the uploaded file part
        Part filePart = request.getPart("file");

        if (filePart == null || filePart.getSize() == 0) {
            request.setAttribute("errorMessage", "Please select a file to upload.");
            request.setAttribute("titleValue", ValidationUtil.escapeHtml(title));
            request.getRequestDispatcher("/views/document/upload.jsp")
                   .forward(request, response);
            return;
        }

        String fileName = extractFileName(filePart);
        long   fileSize = filePart.getSize();
        String fileType = filePart.getContentType();

        try {
            // Validate through service layer
            String validationError = documentService.validateUpload(
                title, fileName, fileSize
            );

            if (validationError != null) {
                request.setAttribute("errorMessage", validationError);
                request.setAttribute("titleValue", ValidationUtil.escapeHtml(title));
                request.getRequestDispatcher("/views/document/upload.jsp")
                       .forward(request, response);
                return;
            }

            // Resolve the upload directory on the server
            String uploadDirPath = System.getProperty("user.home")
            	    + File.separator + "authengine-uploads";
            // Upload through service
            try (InputStream fileStream = filePart.getInputStream()) {
                int docId = documentService.uploadDocument(
                    title, description, fileName,
                    fileStream, fileSize, fileType,
                    accessLevel, uploadedBy, uploadDirPath
                );

                if (docId > 0) {
                    response.sendRedirect(request.getContextPath() +
                        "/docs/list?success=Document+uploaded+successfully.");
                } else {
                    request.setAttribute("errorMessage",
                        "Upload failed. Please try again.");
                    request.getRequestDispatcher("/views/document/upload.jsp")
                           .forward(request, response);
                }
            }

        } catch (Exception e) {
            request.setAttribute("errorMessage",
                "Upload error: " + e.getMessage());
            request.getRequestDispatcher("/views/document/upload.jsp")
                   .forward(request, response);
        }
    }

    /**
     * Extracts the original file name from the multipart Part.
     * Different browsers send this differently — this handles both.
     */
    private String extractFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        if (contentDisposition == null) return "upload";

        for (String token : contentDisposition.split(";")) {
            if (token.trim().startsWith("filename")) {
                String name = token.substring(token.indexOf('=') + 1)
                                   .trim()
                                   .replace("\"", "");
                // Handle full path sent by some browsers (IE/Edge)
                return name.contains("\\")
                    ? name.substring(name.lastIndexOf('\\') + 1)
                    : name;
            }
        }
        return "upload";
    }
}