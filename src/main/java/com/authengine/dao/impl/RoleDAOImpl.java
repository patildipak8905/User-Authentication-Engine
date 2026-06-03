package com.authengine.dao.impl;

import com.authengine.dao.interfaces.IRoleDAO;
import com.authengine.model.Role;
import com.authengine.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of IRoleDAO.
 */
public class RoleDAOImpl implements IRoleDAO {

    @Override
    public List<Role> findAll() throws Exception {
        String sql = "SELECT * FROM roles ORDER BY id";
        List<Role> roles = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) roles.add(mapRow(rs));
        }
        return roles;
    }

    @Override
    public Role findByName(String roleName) throws Exception {
        String sql = "SELECT * FROM roles WHERE role_name = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    @Override
    public Role findById(int id) throws Exception {
        String sql = "SELECT * FROM roles WHERE id = ?";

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
    public void assignRoleToUser(int userId, int roleId, int assignedBy) throws Exception {
        String sql = "INSERT IGNORE INTO user_roles (user_id, role_id, assigned_by) " +
                     "VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, roleId);
            ps.setInt(3, assignedBy);
            ps.executeUpdate();
        }
    }

    @Override
    public void removeRoleFromUser(int userId, int roleId) throws Exception {
        String sql = "DELETE FROM user_roles WHERE user_id = ? AND role_id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, roleId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Role> findRolesByUserId(int userId) throws Exception {
        String sql = "SELECT r.* FROM roles r " +
                     "JOIN user_roles ur ON r.id = ur.role_id " +
                     "WHERE ur.user_id = ?";
        List<Role> roles = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) roles.add(mapRow(rs));
            }
        }
        return roles;
    }

    private Role mapRow(ResultSet rs) throws SQLException {
        Role role = new Role();
        role.setId(rs.getInt("id"));
        role.setRoleName(rs.getString("role_name"));
        role.setDescription(rs.getString("description"));
        return role;
    }
}