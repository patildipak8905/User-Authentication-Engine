package com.authengine.dao.interfaces;

import com.authengine.model.Document;
import java.util.List;

/**
 * Contract for all Document database operations.
 */
public interface IDocumentDAO {

    // Save uploaded document metadata
    int save(Document document) throws Exception;

    // Find document by ID
    Document findById(int id) throws Exception;

    // Get all non-deleted documents
    List<Document> findAll() throws Exception;

    // Get documents accessible by a given role
    List<Document> findByAccessLevel(String role) throws Exception;

    // Get documents uploaded by a specific user
    List<Document> findByUploadedBy(int userId) throws Exception;

    // Soft delete — marks is_deleted = 1
    void softDelete(int documentId) throws Exception;

    // Update document access level (Admin only)
    void updateAccessLevel(int documentId, String accessLevel) throws Exception;

    // Get total document count — used in admin dashboard
    int getTotalCount() throws Exception;
}