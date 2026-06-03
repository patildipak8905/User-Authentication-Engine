package com.authengine.dao.impl;

import com.authengine.dao.interfaces.IAccessRequestDAO;
import com.authengine.model.AccessRequest;
import com.authengine.util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation for access_requests table.
 */
public class AccessRequestDAOImpl implements IAccessRequestDAO {

    // ── Save new request ──────────────────────────────────────

    @Override
    public void save(AccessRequest req) throws Exception {
        String sql = "INSERT INTO access_requests " +
                     "(user_id, permission_name, reason, duration_days, status, requested_at) " +
                     "VALUES (?, ?, ?, ?, 'PENDING', NOW())";

        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1,    req.getUserId());
            ps.setString(2, req.getPermissionName());
            ps.setString(3, req.getReason());
            ps.setInt(4,    req.getDurationDays());
            ps.executeUpdate();
        }
    }

    // ── Find all ──────────────────────────────────────────────

    @Override
    public List<AccessRequest> findAll() throws Exception {
        String sql = "SELECT ar.*, " +
                     "u.full_name AS user_full_name, u.email AS user_email, " +
                     "r.full_name AS reviewer_name " +
                     "FROM access_requests ar " +
                     "LEFT JOIN users u ON ar.user_id   = u.id " +
                     "LEFT JOIN users r ON ar.reviewed_by = r.id " +
                     "ORDER BY ar.requested_at DESC";

        return executeQuery(sql);
    }

    // ── Find pending ──────────────────────────────────────────

    @Override
    public List<AccessRequest> findPending() throws Exception {
        String sql = "SELECT ar.*, " +
                     "u.full_name AS user_full_name, u.email AS user_email, " +
                     "r.full_name AS reviewer_name " +
                     "FROM access_requests ar " +
                     "LEFT JOIN users u ON ar.user_id    = u.id " +
                     "LEFT JOIN users r ON ar.reviewed_by = r.id " +
                     "WHERE ar.status = 'PENDING' " +
                     "ORDER BY ar.requested_at ASC";

        return executeQuery(sql);
    }

    // ── Count pending ─────────────────────────────────────────

    @Override
    public int countPending() throws Exception {
        String sql = "SELECT COUNT(*) FROM access_requests WHERE status = 'PENDING'";

        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ── Find by user ──────────────────────────────────────────

    @Override
    public List<AccessRequest> findByUserId(int userId) throws Exception {
        String sql = "SELECT ar.*, " +
                     "u.full_name AS user_full_name, u.email AS user_email, " +
                     "r.full_name AS reviewer_name " +
                     "FROM access_requests ar " +
                     "LEFT JOIN users u ON ar.user_id    = u.id " +
                     "LEFT JOIN users r ON ar.reviewed_by = r.id " +
                     "WHERE ar.user_id = ? " +
                     "ORDER BY ar.requested_at DESC";

        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return mapRows(rs);
            }
        }
    }

    // ── Find by ID ────────────────────────────────────────────

    @Override
    public AccessRequest findById(int id) throws Exception {
        String sql = "SELECT ar.*, " +
                     "u.full_name AS user_full_name, u.email AS user_email, " +
                     "r.full_name AS reviewer_name " +
                     "FROM access_requests ar " +
                     "LEFT JOIN users u ON ar.user_id    = u.id " +
                     "LEFT JOIN users r ON ar.reviewed_by = r.id " +
                     "WHERE ar.id = ?";

        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<AccessRequest> list = mapRows(rs);
                return list.isEmpty() ? null : list.get(0);
            }
        }
    }

    // ── Update status (approve / reject) ──────────────────────

    @Override
    public void updateStatus(int requestId, String status,
                             int reviewedBy, String reviewNote) throws Exception {
        String sql = "UPDATE access_requests " +
                     "SET status = ?, reviewed_by = ?, reviewed_at = NOW(), review_note = ? " +
                     "WHERE id = ?";

        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2,    reviewedBy);
            ps.setString(3, reviewNote);
            ps.setInt(4,    requestId);
            ps.executeUpdate();
        }
    }

    // ── Check duplicate pending ───────────────────────────────

    @Override
    public boolean hasPendingRequest(int userId,
                                     String permissionName) throws Exception {
        String sql = "SELECT COUNT(*) FROM access_requests " +
                     "WHERE user_id = ? AND permission_name = ? AND status = 'PENDING'";

        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1,    userId);
            ps.setString(2, permissionName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // ── Private helpers ───────────────────────────────────────

    private List<AccessRequest> executeQuery(String sql) throws Exception {
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return mapRows(rs);
        }
    }

    private List<AccessRequest> mapRows(ResultSet rs) throws Exception {
        List<AccessRequest> list = new ArrayList<>();

        while (rs.next()) {
            AccessRequest ar = new AccessRequest();
            ar.setId(rs.getInt("id"));
            ar.setUserId(rs.getInt("user_id"));
            ar.setPermissionName(rs.getString("permission_name"));
            ar.setReason(rs.getString("reason"));
            ar.setDurationDays(rs.getInt("duration_days"));
            ar.setStatus(rs.getString("status"));
            ar.setReviewNote(rs.getString("review_note"));
            ar.setUserFullName(rs.getString("user_full_name"));
            ar.setUserEmail(rs.getString("user_email"));
            ar.setReviewerName(rs.getString("reviewer_name"));

            Timestamp reqAt = rs.getTimestamp("requested_at");
            if (reqAt != null)
                ar.setRequestedAt(reqAt.toLocalDateTime());

            Timestamp revAt = rs.getTimestamp("reviewed_at");
            if (revAt != null)
                ar.setReviewedAt(revAt.toLocalDateTime());

            int reviewedBy = rs.getInt("reviewed_by");
            if (!rs.wasNull()) ar.setReviewedBy(reviewedBy);

            list.add(ar);
        }
        return list;
    }
}