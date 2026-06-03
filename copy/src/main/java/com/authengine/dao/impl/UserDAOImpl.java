package com.authengine.dao.impl;

import com.authengine.dao.interfaces.IUserDAO;
import com.authengine.dao.interfaces.IRoleDAO;
import com.authengine.dao.interfaces.IPermissionDAO;
import com.authengine.model.User;
import com.authengine.model.Role;
import com.authengine.model.Permission;
import com.authengine.util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of IUserDAO.
 * Every method opens a connection, runs a query, and closes cleanly.
 * Uses PreparedStatement everywhere — prevents SQL injection.
 */
public class UserDAOImpl implements IUserDAO {

    // ── Save (Register) ───────────────────────────────────────

    @Override
    public int save(User user) throws Exception {
        String sql = "INSERT INTO users (full_name, email, password_hash, status) " +
                     "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getStatus() != null ? user.getStatus() : "ACTIVE");

            ps.executeUpdate();

            // Return the auto-generated user ID
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    // ── Find by email (Login lookup) ──────────────────────────

    @Override
    public User findByEmail(String email) throws Exception {
        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapRow(rs);
                    // Load roles and permissions into the user object
                    loadRolesAndPermissions(user, conn);
                    return user;
                }
            }
        }
        return null;
    }

    // ── Find by ID ────────────────────────────────────────────

    @Override
    public User findById(int id) throws Exception {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapRow(rs);
                    loadRolesAndPermissions(user, conn);
                    return user;
                }
            }
        }
        return null;
    }

    // ── Find all users (Admin panel) ──────────────────────────

    @Override
    public List<User> findAll() throws Exception {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        List<User> users = new ArrayList<>();

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                User user = mapRow(rs);
                loadRolesAndPermissions(user, conn);
                users.add(user);
            }
        }
        return users;
    }

    // ── Update last login ─────────────────────────────────────

    @Override
    public void updateLastLogin(int userId) throws Exception {
        String sql = "UPDATE users SET last_login = NOW() WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    // ── Failed attempts management ────────────────────────────

    @Override
    public void incrementFailedAttempts(int userId) throws Exception {
        String sql = "UPDATE users SET failed_attempts = failed_attempts + 1 WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    @Override
    public void resetFailedAttempts(int userId) throws Exception {
        String sql = "UPDATE users SET failed_attempts = 0, locked_until = NULL WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    // ── Lock account ──────────────────────────────────────────

    @Override
    public void lockAccount(int userId, LocalDateTime lockedUntil) throws Exception {
        String sql = "UPDATE users SET status = 'LOCKED', locked_until = ? WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(lockedUntil));
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    // ── Update status (Admin) ─────────────────────────────────

    @Override
    public void updateStatus(int userId, String status) throws Exception {
        String sql = "UPDATE users SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    // ── Email exists check (Registration) ────────────────────

    @Override
    public boolean emailExists(String email) throws Exception {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    // ── Total count (Dashboard stats) ────────────────────────

    @Override
    public int getTotalCount() throws Exception {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
 // ── Update profile (name + email) ─────────────────────────

    @Override
    public void updateProfile(int userId, String fullName, String email) throws Exception {
        String sql = "UPDATE users SET full_name = ?, email = ? WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setInt(3, userId);
            ps.executeUpdate();
        }
    }

    // ── Update password ───────────────────────────────────────

    @Override
    public void updatePassword(int userId, String passwordHash) throws Exception {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";

        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    // ── Private helpers ───────────────────────────────────────

    /**
     * Maps a ResultSet row to a User object.
     * Called every time we read a user from the DB.
     */
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setStatus(rs.getString("status"));
        user.setFailedAttempts(rs.getInt("failed_attempts"));

        Timestamp lockedUntil = rs.getTimestamp("locked_until");
        if (lockedUntil != null) {
            user.setLockedUntil(lockedUntil.toLocalDateTime());
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) {
            user.setLastLogin(lastLogin.toLocalDateTime());
        }

        return user;
    }

    /**
     * Loads roles and permissions for a user using the same connection.
     * Called after mapRow() to fully populate the User object.
     */
    private void loadRolesAndPermissions(User user, Connection conn) throws SQLException {
        // Load roles
        String roleSql = "SELECT r.id, r.role_name, r.description " +
                         "FROM roles r " +
                         "JOIN user_roles ur ON r.id = ur.role_id " +
                         "WHERE ur.user_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(roleSql)) {
            ps.setInt(1, user.getId());
            try (ResultSet rs = ps.executeQuery()) {
                List<Role> roles = new ArrayList<>();
                while (rs.next()) {
                    roles.add(new Role(
                        rs.getInt("id"),
                        rs.getString("role_name"),
                        rs.getString("description")
                    ));
                }
                user.setRoles(roles);
            }
        }

        // Load permissions
        String permSql = "SELECT p.id, p.permission_name, p.description " +
                         "FROM permissions p " +
                         "JOIN user_permissions up ON p.id = up.permission_id " +
                         "WHERE up.user_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(permSql)) {
            ps.setInt(1, user.getId());
            try (ResultSet rs = ps.executeQuery()) {
                List<Permission> permissions = new ArrayList<>();
                while (rs.next()) {
                    permissions.add(new Permission(
                        rs.getInt("id"),
                        rs.getString("permission_name"),
                        rs.getString("description")
                    ));
                }
                user.setPermissions(permissions);
            }
        }
    }
}