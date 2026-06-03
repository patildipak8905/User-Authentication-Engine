package com.authengine.dao.impl;

import com.authengine.dao.interfaces.IAuditDAO;
import com.authengine.model.AuditLog;
import com.authengine.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of IAuditDAO.
 */
public class AuditDAOImpl implements IAuditDAO {

    @Override
    public void save(AuditLog log) throws Exception {
        String sql = "INSERT INTO activity_logs " +
                     "(user_id, action, resource, ip_address, " +
                     "user_agent, status, details) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // user_id can be null for failed login attempts
            if (log.getUserId() > 0) ps.setInt(1, log.getUserId());
            else                     ps.setNull(1, Types.INTEGER);

            ps.setString(2, log.getAction());
            ps.setString(3, log.getResource());
            ps.setString(4, log.getIpAddress());
            ps.setString(5, log.getUserAgent());
            ps.setString(6, log.getStatus());
            ps.setString(7, log.getDetails());

            ps.executeUpdate();
        }
    }

    @Override
    public List<AuditLog> findAll() throws Exception {
        String sql = "SELECT al.*, u.email AS user_email, u.full_name AS user_full_name " +
                     "FROM activity_logs al " +
                     "LEFT JOIN users u ON al.user_id = u.id " +
                     "ORDER BY al.created_at DESC";
        List<AuditLog> list = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    @Override
    public List<AuditLog> findByUserId(int userId) throws Exception {
        String sql = "SELECT al.*, u.email AS user_email, u.full_name AS user_full_name " +
                     "FROM activity_logs al " +
                     "LEFT JOIN users u ON al.user_id = u.id " +
                     "WHERE al.user_id = ? ORDER BY al.created_at DESC";
        List<AuditLog> list = new ArrayList<>();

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
    public List<AuditLog> findByAction(String action) throws Exception {
        String sql = "SELECT al.*, u.email AS user_email, u.full_name AS user_full_name " +
                     "FROM activity_logs al " +
                     "LEFT JOIN users u ON al.user_id = u.id " +
                     "WHERE al.action = ? ORDER BY al.created_at DESC";
        List<AuditLog> list = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, action);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public List<AuditLog> findRecent(int limit) throws Exception {
        String sql = "SELECT al.*, u.email AS user_email, u.full_name AS user_full_name " +
                     "FROM activity_logs al " +
                     "LEFT JOIN users u ON al.user_id = u.id " +
                     "ORDER BY al.created_at DESC LIMIT ?";
        List<AuditLog> list = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public int getTotalCount() throws Exception {
        String sql = "SELECT COUNT(*) FROM activity_logs";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private AuditLog mapRow(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setId(rs.getInt("id"));

        int userId = rs.getInt("user_id");
        if (!rs.wasNull()) log.setUserId(userId);

        log.setAction(rs.getString("action"));
        log.setResource(rs.getString("resource"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setUserAgent(rs.getString("user_agent"));
        log.setStatus(rs.getString("status"));
        log.setDetails(rs.getString("details"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) log.setCreatedAt(createdAt.toLocalDateTime());

        try {
            log.setUserEmail(rs.getString("user_email"));
            log.setUserFullName(rs.getString("user_full_name"));
        } catch (SQLException ignored) {}

        return log;
    }
}