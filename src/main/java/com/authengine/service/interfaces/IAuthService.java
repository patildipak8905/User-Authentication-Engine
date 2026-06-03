package com.authengine.service.interfaces;

import com.authengine.model.User;

/**
 * Contract for all Authentication business logic.
 * This is the core of the engine.
 */
public interface IAuthService {

    // Register a new user — returns generated user ID
	int register(String fullName, String email, String password, String ipAddress) throws Exception;
    // Authenticate login — returns User on success, null on failure
    User login(String email, String password, String ipAddress) throws Exception;
    // Returns error message if login fails — used in LoginServlet
    String getLoginError(String email, String password) throws Exception;

    // Check if email is already registered
    boolean isEmailTaken(String email) throws Exception;

    // Validate registration input — returns error or null if valid
    String validateRegistration(String fullName, String email,
                                String password, String confirmPassword) throws Exception;
}