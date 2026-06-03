package com.authengine.dao.impl;

import com.authengine.dao.interfaces.IPermissionDAO;
import com.authengine.model.Permission;
import com.authengine.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of IPermissionDAO.
 */
public class PermissionDAOImpl implements IPermissionDAO {

    @Override
    public List<Permission> findAll() throws Exception {
        String sql = "SELECT * FROM permissions ORDER BY id";
        List<Permission> list = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    @Override
    public Permission findByName(String permissionName) throws Exception {
        String sql = "SELECT * FROM permissions WHERE permission_name = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, permissionName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    @Override
    public List<Permission> findByUserId(int userId) throws Exception {
        String sql = "SELECT p.* FROM permissions p " +
                     "JOIN user_permissions up ON p.id = up.permission_id " +
                     "WHERE up.user_id = ?";
        List<Permission> list = new ArrayList<>();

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
    public void grantPermission(int userId, int permissionId, int grantedBy) throws Exception {
        String sql = "INSERT IGNORE INTO user_permissions " +
                     "(user_id, permission_id, granted_by) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, permissionId);
            ps.setInt(3, grantedBy);
            ps.executeUpdate();
        }
    }

    @Override
    public void revokePermission(int userId, int permissionId) throws Exception {
        String sql = "DELETE FROM user_permissions " +
                     "WHERE user_id = ? AND permission_id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, permissionId);
            ps.executeUpdate();
        }
    }

    @Override
    public void revokeAllPermissions(int userId) throws Exception {
        String sql = "DELETE FROM user_permissions WHERE user_id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean hasPermission(int userId, String permissionName) throws Exception {
        String sql = "SELECT COUNT(*) FROM user_permissions up " +
                     "JOIN permissions p ON up.permission_id = p.id " +
                     "WHERE up.user_id = ? AND p.permission_name = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, permissionName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    private Permission mapRow(ResultSet rs) throws SQLException {
        Permission p = new Permission();
        p.setId(rs.getInt("id"));
        p.setPermissionName(rs.getString("permission_name"));
        p.setDescription(rs.getString("description"));
        return p;
    }
}