package com.authengine.service.interfaces;

import com.authengine.model.Document;
import java.io.InputStream;
import java.util.List;

/**
 * Contract for all Document business logic.
 */
public interface IDocumentService {

    // Get documents visible to the given role
    List<Document> getDocumentsForRole(String role) throws Exception;

    // Get single document — checks access before returning
    Document getDocumentById(int id, String role) throws Exception;

    // Upload a new document — saves file to disk and metadata to DB
    int uploadDocument(String title, String description, String fileName,
                       InputStream fileStream, long fileSize, String fileType,
                       String accessLevel, int uploadedBy,
                       String uploadDirPath) throws Exception;

    // Soft delete a document
    void deleteDocument(int documentId) throws Exception;

    // Validate upload input — returns error or null if valid
    String validateUpload(String title, String fileName, long fileSize) throws Exception;

    // Get total document count
    int getTotalCount() throws Exception;
}