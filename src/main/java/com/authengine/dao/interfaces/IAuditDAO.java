package com.authengine.dao.interfaces;

import com.authengine.model.AuditLog;
import java.util.List;

/**
 * Contract for all AuditLog database operations.
 */
public interface IAuditDAO {

    // Insert a new log entry
    void save(AuditLog log) throws Exception;

    // Get all logs — Admin panel
    List<AuditLog> findAll() throws Exception;

    // Get logs for a specific user
    List<AuditLog> findByUserId(int userId) throws Exception;

    // Get logs by action type (LOGIN, LOGOUT, etc.)
    List<AuditLog> findByAction(String action) throws Exception;

    // Get recent N logs — used in admin dashboard
    List<AuditLog> findRecent(int limit) throws Exception;

    // Get total log count
    int getTotalCount() throws Exception;
}