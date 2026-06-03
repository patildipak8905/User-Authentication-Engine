package com.authengine.dao.impl;

import com.authengine.dao.interfaces.IDocumentDAO;
import com.authengine.model.Document;
import com.authengine.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of IDocumentDAO.
 */
public class DocumentDAOImpl implements IDocumentDAO {

    @Override
    public int save(Document doc) throws Exception {
        String sql = "INSERT INTO documents " +
                     "(title, description, file_name, file_path, file_type, " +
                     "file_size, access_level, uploaded_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, doc.getTitle());
            ps.setString(2, doc.getDescription());
            ps.setString(3, doc.getFileName());
            ps.setString(4, doc.getFilePath());
            ps.setString(5, doc.getFileType());
            ps.setLong(6, doc.getFileSize());
            ps.setString(7, doc.getAccessLevel() != null ? doc.getAccessLevel() : "USER");
            ps.setInt(8, doc.getUploadedBy());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    @Override
    public Document findById(int id) throws Exception {
        String sql = "SELECT d.*, u.full_name AS uploaded_by_name " +
                     "FROM documents d " +
                     "LEFT JOIN users u ON d.uploaded_by = u.id " +
                     "WHERE d.id = ? AND d.is_deleted = 0";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    @Override
    public List<Document> findAll() throws Exception {
        String sql = "SELECT d.*, u.full_name AS uploaded_by_name " +
                     "FROM documents d " +
                     "LEFT JOIN users u ON d.uploaded_by = u.id " +
                     "WHERE d.is_deleted = 0 " +
                     "ORDER BY d.uploaded_at DESC";
        List<Document> list = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    @Override
    public List<Document> findByAccessLevel(String role) throws Exception {
        // Determine which access levels the role can see
        String sql;
        if ("ADMIN".equals(role)) {
            sql = "SELECT d.*, u.full_name AS uploaded_by_name " +
                  "FROM documents d LEFT JOIN users u ON d.uploaded_by = u.id " +
                  "WHERE d.is_deleted = 0 ORDER BY d.uploaded_at DESC";
        } else if ("MANAGER".equals(role)) {
            sql = "SELECT d.*, u.full_name AS uploaded_by_name " +
                  "FROM documents d LEFT JOIN users u ON d.uploaded_by = u.id " +
                  "WHERE d.is_deleted = 0 AND d.access_level IN ('PUBLIC','USER','MANAGER') " +
                  "ORDER BY d.uploaded_at DESC";
        } else {
            sql = "SELECT d.*, u.full_name AS uploaded_by_name " +
                  "FROM documents d LEFT JOIN users u ON d.uploaded_by = u.id " +
                  "WHERE d.is_deleted = 0 AND d.access_level IN ('PUBLIC','USER') " +
                  "ORDER BY d.uploaded_at DESC";
        }

        List<Document> list = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    @Override
    public List<Document> findByUploadedBy(int userId) throws Exception {
        String sql = "SELECT d.*, u.full_name AS uploaded_by_name " +
                     "FROM documents d LEFT JOIN users u ON d.uploaded_by = u.id " +
                     "WHERE d.uploaded_by = ? AND d.is_deleted = 0 " +
                     "ORDER BY d.uploaded_at DESC";
        List<Document> list = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public void softDelete(int documentId) throws Exception {
        String sql = "UPDATE documents SET is_deleted = 1 WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, documentId);
            ps.executeUpdate();
        }
    }

    @Override
    public void updateAccessLevel(int documentId, String accessLevel) throws Exception {
        String sql = "UPDATE documents SET access_level = ? WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accessLevel);
            ps.setInt(2, documentId);
            ps.executeUpdate();
        }
    }

    @Override
    public int getTotalCount() throws Exception {
        String sql = "SELECT COUNT(*) FROM documents WHERE is_deleted = 0";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Document mapRow(ResultSet rs) throws SQLException {
        Document doc = new Document();
        doc.setId(rs.getInt("id"));
        doc.setTitle(rs.getString("title"));
        doc.setDescription(rs.getString("description"));
        doc.setFileName(rs.getString("file_name"));
        doc.setFilePath(rs.getString("file_path"));
        doc.setFileType(rs.getString("file_type"));
        doc.setFileSize(rs.getLong("file_size"));
        doc.setAccessLevel(rs.getString("access_level"));
        doc.setUploadedBy(rs.getInt("uploaded_by"));
        doc.setDeleted(rs.getBoolean("is_deleted"));

        Timestamp uploadedAt = rs.getTimestamp("uploaded_at");
        if (uploadedAt != null) doc.setUploadedAt(uploadedAt.toLocalDateTime());

        try {
            doc.setUploadedByName(rs.getString("uploaded_by_name"));
        } catch (SQLException ignored) {}

        return doc;
    }
}