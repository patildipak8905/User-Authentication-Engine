package com.authengine.dao.interfaces;

import com.authengine.model.User;
import java.util.List;

/**
 * Contract for all User database operations.
 * Implementation is in UserDAOImpl.java
 */
public interface IUserDAO {

    // Register a new user — returns generated ID
    int save(User user) throws Exception;

    // Find user by email — used in login
    User findByEmail(String email) throws Exception;

    // Find user by ID — used in session reload and admin panel
    User findById(int id) throws Exception;

    // Get all users — used in admin panel
    List<User> findAll() throws Exception;

    // Update last login timestamp after successful login
    void updateLastLogin(int userId) throws Exception;

    // Increment failed login attempts
    void incrementFailedAttempts(int userId) throws Exception;

    // Reset failed attempts after successful login
    void resetFailedAttempts(int userId) throws Exception;

    // Lock the account until a given time
    void lockAccount(int userId, java.time.LocalDateTime lockedUntil) throws Exception;

    // Admin: change user status (ACTIVE / INACTIVE / LOCKED)
    void updateStatus(int userId, String status) throws Exception;

    // Check if email already exists — used in registration
    boolean emailExists(String email) throws Exception;

    // Get total user count — used in admin dashboard
    int getTotalCount() throws Exception;

    // Update full name and email — used in profile page
    void updateProfile(int userId, String fullName, String email) throws Exception;

    // Update password hash — used in profile page change-password
    void updatePassword(int userId, String passwordHash) throws Exception;
}