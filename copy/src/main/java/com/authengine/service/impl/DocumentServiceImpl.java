package com.authengine.service.impl;

import com.authengine.dao.impl.AuditDAOImpl;
import com.authengine.dao.impl.DocumentDAOImpl;
import com.authengine.dao.interfaces.IAuditDAO;
import com.authengine.dao.interfaces.IDocumentDAO;
import com.authengine.model.AuditLog;
import com.authengine.model.Document;
import com.authengine.service.interfaces.IDocumentService;
import com.authengine.util.AppConstants;
import com.authengine.util.ValidationUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

/**
 * Business logic for document access and uploads.
 * Enforces access level rules before returning documents.
 */
public class DocumentServiceImpl implements IDocumentService {

    private final IDocumentDAO documentDAO = new DocumentDAOImpl();
    private final IAuditDAO    auditDAO    = new AuditDAOImpl();

    // ── GET DOCUMENTS FOR ROLE ────────────────────────────────

    @Override
    public List<Document> getDocumentsForRole(String role) throws Exception {
        return documentDAO.findByAccessLevel(role);
    }

    // ── GET SINGLE DOCUMENT (with access check) ───────────────

    @Override
    public Document getDocumentById(int id, String role) throws Exception {
        Document doc = documentDAO.findById(id);

        if (doc == null) return null;

        // Engine access decision — can this role see this document?
        if (!doc.isAccessibleByRole(role)) return null;

        return doc;
    }

    // ── UPLOAD DOCUMENT ───────────────────────────────────────

    @Override
    public int uploadDocument(String title, String description,
                              String fileName, InputStream fileStream,
                              long fileSize, String fileType,
                              String accessLevel, int uploadedBy,
                              String uploadDirPath) throws Exception {

        // 1. Sanitize file name to prevent directory traversal
        String safeFileName = ValidationUtil.sanitizeFileName(fileName);

        // 2. Generate unique name to prevent overwriting existing files
        String uniqueFileName = UUID.randomUUID().toString() + "_" + safeFileName;

        // 3. Build full file path
        String fullPath = uploadDirPath + File.separator + uniqueFileName;

        // 4. Save actual file to disk
        File uploadDir = new File(uploadDirPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        try (FileOutputStream fos = new FileOutputStream(fullPath)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fileStream.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }

        // 5. Save document metadata to DB
        Document doc = new Document(
            title.trim(),
            uniqueFileName,
            fullPath,
            fileType,
            fileSize,
            uploadedBy
        );
        doc.setDescription(description);
        doc.setAccessLevel(accessLevel != null ? accessLevel : AppConstants.ACCESS_USER);

        int docId = documentDAO.save(doc);

        // 6. Log the upload
        if (docId > 0) {
            AuditLog log = new AuditLog(
                uploadedBy,
                AppConstants.ACTION_UPLOAD_DOCUMENT,
                "/docs/upload",
                null,
                AppConstants.LOG_SUCCESS
            );
            log.setDetails("Uploaded: " + safeFileName);
            auditDAO.save(log);
        }

        return docId;
    }

    // ── DELETE DOCUMENT ───────────────────────────────────────

    @Override
    public void deleteDocument(int documentId) throws Exception {
        documentDAO.softDelete(documentId);
    }

    // ── VALIDATE UPLOAD INPUT ─────────────────────────────────

    @Override
    public String validateUpload(String title, String fileName,
                                 long fileSize) throws Exception {

        if (ValidationUtil.isEmpty(title)) {
            return "Document title is required.";
        }

        if (title.trim().length() > 200) {
            return "Title must be under 200 characters.";
        }

        if (ValidationUtil.isEmpty(fileName)) {
            return "Please select a file to upload.";
        }

        if (!ValidationUtil.isAllowedFileType(fileName)) {
            return "File type not allowed. Allowed types: PDF, DOC, DOCX, TXT, XLSX, PPTX.";
        }

        if (!ValidationUtil.isAllowedFileSize(fileSize)) {
            return "File size exceeds the 10MB limit.";
        }

        return null; // null = valid
    }

    // ── GET TOTAL COUNT ───────────────────────────────────────

    @Override
    public int getTotalCount() throws Exception {
        return documentDAO.getTotalCount();
    }
}