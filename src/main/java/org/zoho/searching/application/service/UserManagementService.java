package org.zoho.searching.application.service;

import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.common.model.User;

/**
 * Service interface for user management operations.
 * Handles user registration, profile updates, and user data management.
 * Business logic layer - no HTTP or database specifics.
 *
 * Responsibilities:
 * - Register new users
 * - Update user information (name, email, etc.)
 * - Update password
 * - Check username availability
 * - Manage user roles
 */
public interface UserManagementService {

    /**
     * Registers a new user in the system.
     * Validates input and creates new user record.
     *
     * @param user User object with registration details
     * @return Generated user ID
     * @throws DatabaseException If registration fails or username exists
     */
    String registerUser(User user) throws DatabaseException;

    /**
     * Checks if username is available for registration.
     *
     * @param username Username to check
     * @return true if username is available, false if already taken
     * @throws DatabaseException If database operation fails
     */
    boolean isUsernameAvailable(String username) throws DatabaseException;

    /**
     * Updates user's password.
     * Password should already be hashed before calling this method.
     *
     * @param userId User ID
     * @param newHashedPassword Hashed password
     * @throws DatabaseException If update fails
     */
    void updatePassword(String userId, String newHashedPassword) throws DatabaseException;

    /**
     * Updates user profile information.
     *
     * @param user User object with updated information
     * @throws DatabaseException If update fails
     */
    void updateUserProfile(User user) throws DatabaseException;

    /**
     * Gets user details by ID.
     *
     * @param userId User ID
     * @return User object
     * @throws DatabaseException If user not found
     */
    User getUserById(String userId) throws DatabaseException;

    /**
     * Marks first-time login as complete.
     * Called after user updates password on first login.
     *
     * @param userId User ID
     * @throws DatabaseException If update fails
     */
    void markFirstLoginComplete(String userId) throws DatabaseException;

    /**
     * Generates a unique user ID for new registrations.
     *
     * @return Generated user ID
     */
    String generateUserId();
}

