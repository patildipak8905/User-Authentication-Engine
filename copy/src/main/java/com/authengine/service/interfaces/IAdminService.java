package com.authengine.service.interfaces;

import com.authengine.model.AuditLog;
import com.authengine.model.Permission;
import com.authengine.model.Role;
import com.authengine.model.User;

import java.util.List;
import java.util.Map;

/**
 * Contract for all Admin panel business logic.
 */
public interface IAdminService {

    // ── User management ───────────────────────────────────────
    List<User> getAllUsers() throws Exception;
    User getUserById(int id) throws Exception;
    void lockUser(int userId) throws Exception;
    void unlockUser(int userId) throws Exception;
    void deactivateUser(int userId) throws Exception;

    // ── Role management ───────────────────────────────────────
    List<Role> getAllRoles() throws Exception;
    void assignRole(int userId, int roleId, int adminId) throws Exception;
    void removeRole(int userId, int roleId) throws Exception;

    // ── Permission management ─────────────────────────────────
    List<Permission> getAllPermissions() throws Exception;
    void grantPermission(int userId, int permissionId, int adminId) throws Exception;
    void revokePermission(int userId, int permissionId) throws Exception;
    void updateUserPermissions(int userId, List<Integer> permissionIds,
                               int adminId) throws Exception;

    // ── Audit logs ────────────────────────────────────────────
    List<AuditLog> getAllLogs() throws Exception;
    List<AuditLog> getRecentLogs(int limit) throws Exception;
    List<AuditLog> getLogsByUser(int userId) throws Exception;

    // ── Dashboard stats ───────────────────────────────────────
    Map<String, Integer> getDashboardStats() throws Exception;
}