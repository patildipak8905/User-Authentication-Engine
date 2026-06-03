package com.authengine.dao.interfaces;

import com.authengine.model.Role;
import java.util.List;

/**
 * Contract for all Role database operations.
 */
public interface IRoleDAO {

    // Get all roles — used in admin panel dropdowns
    List<Role> findAll() throws Exception;

    // Find role by name — used in role assignment
    Role findByName(String roleName) throws Exception;

    // Find role by ID
    Role findById(int id) throws Exception;

    // Assign a role to a user
    void assignRoleToUser(int userId, int roleId, int assignedBy) throws Exception;

    // Remove a role from a user
    void removeRoleFromUser(int userId, int roleId) throws Exception;

    // Get all roles for a specific user
    List<Role> findRolesByUserId(int userId) throws Exception;
}