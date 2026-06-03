package com.authengine.dao.interfaces;

import com.authengine.model.Permission;
import java.util.List;

/**
 * Contract for all Permission database operations.
 */
public interface IPermissionDAO {

    // Get all permissions — used in admin panel
    List<Permission> findAll() throws Exception;

    // Find by name — used in access checks
    Permission findByName(String permissionName) throws Exception;

    // Get all permissions for a specific user
    List<Permission> findByUserId(int userId) throws Exception;

    // Grant a permission to a user
    void grantPermission(int userId, int permissionId, int grantedBy) throws Exception;

    // Revoke a permission from a user
    void revokePermission(int userId, int permissionId) throws Exception;

    // Revoke all permissions from a user — used before reassigning
    void revokeAllPermissions(int userId) throws Exception;

    // Check if user has a specific permission
    boolean hasPermission(int userId, String permissionName) throws Exception;
}