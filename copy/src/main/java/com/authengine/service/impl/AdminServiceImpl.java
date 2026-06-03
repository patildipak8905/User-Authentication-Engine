package com.authengine.service.impl;

import com.authengine.dao.impl.*;
import com.authengine.dao.interfaces.*;
import com.authengine.model.*;
import com.authengine.service.interfaces.IAdminService;
import com.authengine.util.AppConstants;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for the Admin control panel.
 * All user management, permission assignment, and log viewing goes here.
 */
public class AdminServiceImpl implements IAdminService {

    private final IUserDAO       userDAO       = new UserDAOImpl();
    private final IRoleDAO       roleDAO       = new RoleDAOImpl();
    private final IPermissionDAO permissionDAO = new PermissionDAOImpl();
    private final IDocumentDAO   documentDAO   = new DocumentDAOImpl();
    private final IAuditDAO      auditDAO      = new AuditDAOImpl();

    // ── USER MANAGEMENT ───────────────────────────────────────

    @Override
    public List<User> getAllUsers() throws Exception {
        return userDAO.findAll();
    }

    @Override
    public User getUserById(int id) throws Exception {
        return userDAO.findById(id);
    }

    @Override
    public void lockUser(int userId) throws Exception {
        // Lock for 24 hours when admin manually locks
        LocalDateTime lockUntil = LocalDateTime.now().plusHours(24);
        userDAO.lockAccount(userId, lockUntil);

        // Log the action
        AuditLog log = new AuditLog(
            0,
            AppConstants.ACTION_USER_LOCKED,
            "/admin/users",
            null,
            AppConstants.LOG_SUCCESS
        );
        log.setDetails("Admin locked user ID: " + userId);
        auditDAO.save(log);
    }

    @Override
    public void unlockUser(int userId) throws Exception {
        userDAO.updateStatus(userId, AppConstants.STATUS_ACTIVE);
        userDAO.resetFailedAttempts(userId);

        AuditLog log = new AuditLog(
            0,
            AppConstants.ACTION_USER_UNLOCKED,
            "/admin/users",
            null,
            AppConstants.LOG_SUCCESS
        );
        log.setDetails("Admin unlocked user ID: " + userId);
        auditDAO.save(log);
    }

    @Override
    public void deactivateUser(int userId) throws Exception {
        userDAO.updateStatus(userId, AppConstants.STATUS_INACTIVE);
    }

    // ── ROLE MANAGEMENT ───────────────────────────────────────

    @Override
    public List<Role> getAllRoles() throws Exception {
        return roleDAO.findAll();
    }

    @Override
    public void assignRole(int userId, int roleId, int adminId) throws Exception {
        roleDAO.assignRoleToUser(userId, roleId, adminId);

        AuditLog log = new AuditLog(
            adminId,
            AppConstants.ACTION_PERMISSION_CHANGE,
            "/admin/permissions",
            null,
            AppConstants.LOG_SUCCESS
        );
        log.setDetails("Assigned role ID " + roleId + " to user ID " + userId);
        auditDAO.save(log);
    }

    @Override
    public void removeRole(int userId, int roleId) throws Exception {
        roleDAO.removeRoleFromUser(userId, roleId);
    }

    // ── PERMISSION MANAGEMENT ─────────────────────────────────

    @Override
    public List<Permission> getAllPermissions() throws Exception {
        return permissionDAO.findAll();
    }

    @Override
    public void grantPermission(int userId, int permissionId,
                                int adminId) throws Exception {
        permissionDAO.grantPermission(userId, permissionId, adminId);

        AuditLog log = new AuditLog(
            adminId,
            AppConstants.ACTION_PERMISSION_CHANGE,
            "/admin/permissions",
            null,
            AppConstants.LOG_SUCCESS
        );
        log.setDetails("Granted permission ID " + permissionId +
                       " to user ID " + userId);
        auditDAO.save(log);
    }

    @Override
    public void revokePermission(int userId, int permissionId) throws Exception {
        permissionDAO.revokePermission(userId, permissionId);
    }

    /**
     * Replaces all permissions for a user in one operation.
     * Used in the admin permission edit form — checkboxes submitted together.
     */
    @Override
    public void updateUserPermissions(int userId, List<Integer> permissionIds,
                                      int adminId) throws Exception {
        // 1. Revoke all existing permissions
        permissionDAO.revokeAllPermissions(userId);

        // 2. Grant only the newly selected ones
        if (permissionIds != null) {
            for (int permId : permissionIds) {
                permissionDAO.grantPermission(userId, permId, adminId);
            }
        }

        // 3. Log the change
        AuditLog log = new AuditLog(
            adminId,
            AppConstants.ACTION_PERMISSION_CHANGE,
            "/admin/permissions",
            null,
            AppConstants.LOG_SUCCESS
        );
        log.setDetails("Updated permissions for user ID " + userId +
                       " — " + (permissionIds != null ? permissionIds.size() : 0) +
                       " permission(s) assigned");
        auditDAO.save(log);
    }

    // ── AUDIT LOGS ────────────────────────────────────────────

    @Override
    public List<AuditLog> getAllLogs() throws Exception {
        return auditDAO.findAll();
    }

    @Override
    public List<AuditLog> getRecentLogs(int limit) throws Exception {
        return auditDAO.findRecent(limit);
    }

    @Override
    public List<AuditLog> getLogsByUser(int userId) throws Exception {
        return auditDAO.findByUserId(userId);
    }

    // ── DASHBOARD STATS ───────────────────────────────────────

    /**
     * Returns key counts shown on the admin dashboard.
     * Keys: totalUsers, totalDocuments, totalLogs
     */
    @Override
    public Map<String, Integer> getDashboardStats() throws Exception {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalUsers",     userDAO.getTotalCount());
        stats.put("totalDocuments", documentDAO.getTotalCount());
        stats.put("totalLogs",      auditDAO.getTotalCount());
        return stats;
    }
}