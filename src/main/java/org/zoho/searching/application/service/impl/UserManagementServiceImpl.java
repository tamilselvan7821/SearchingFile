package org.zoho.searching.application.service.impl;

import org.zoho.searching.application.service.UserManagementService;
import org.zoho.searching.application.service.PasswordService;
import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.common.model.User;
import org.zoho.searching.infrastructure.repository.UserRepository;

/**
 * Implementation of UserManagementService.
 * Coordinates user registration, profile updates, and password management.
 * Pure business logic with no HTTP or database specifics.
 *
 * Responsibilities:
 * - Validate input during registration
 * - Coordinate with password service for hashing
 * - Coordinate with repository for persistence
 * - Enforce business rules for user management
 */
public class UserManagementServiceImpl implements UserManagementService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;

    /**
     * Constructor with dependency injection.
     * Both dependencies are required and validated.
     *
     * @param userRepository Repository for user persistence
     * @param passwordService Service for password operations
     * @throws IllegalArgumentException If any dependency is null
     */
    public UserManagementServiceImpl(
            UserRepository userRepository,
            PasswordService passwordService) {
        if (userRepository == null) {
            throw new IllegalArgumentException("UserRepository cannot be null");
        }
        if (passwordService == null) {
            throw new IllegalArgumentException("PasswordService cannot be null");
        }
        this.userRepository = userRepository;
        this.passwordService = passwordService;
    }

    @Override
    public String registerUser(User user) throws DatabaseException {
        if (user == null) {
            throw new IllegalArgumentException("User object cannot be null");
        }

        // Validate required fields
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }

        // Check username availability
        if (!isUsernameAvailable(user.getUsername())) {
            throw new DatabaseException(
                    "Username already exists: " + user.getUsername(),
                    "USERNAME_EXISTS"
            );
        }

        // Generate user ID if not provided
        if (user.getUserId() == null || user.getUserId().isEmpty()) {
            user.setUserId(passwordService.generateUserId());
        }

        // Hash the password
        String hashedPassword = passwordService.hashPassword(user.getPasswordHash());
        user.setPasswordHash(hashedPassword);

        // Set default role if not specified
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("user");
        }

        // Set active status
        user.setActive(true);

        // Set first time login flag
        user.setFirstTimeLogin(true);

        // Save to repository
        userRepository.save(user);

        return user.getUserId();
    }

    @Override
    public boolean isUsernameAvailable(String username) throws DatabaseException {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }

        User existingUser = userRepository.findByUsername(username);
        return existingUser == null;
    }

    @Override
    public void updatePassword(String userId, String newHashedPassword) throws DatabaseException {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (newHashedPassword == null || newHashedPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        User user = getUserById(userId);
        user.setPasswordHash(newHashedPassword);
        userRepository.update(user);
    }

    @Override
    public void updateUserProfile(User user) throws DatabaseException {
        if (user == null) {
            throw new IllegalArgumentException("User object cannot be null");
        }
        if (user.getUserId() == null || user.getUserId().isEmpty()) {
            throw new IllegalArgumentException("User ID is required for update");
        }

        // Verify user exists
        getUserById(user.getUserId());

        // Update in repository
        userRepository.update(user);
    }

    @Override
    public User getUserById(String userId) throws DatabaseException {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

        User user = userRepository.findByUserId(userId);
        if (user == null) {
            throw new DatabaseException(
                    "User not found: " + userId,
                    "USER_NOT_FOUND"
            );
        }
        return user;
    }

    @Override
    public void markFirstLoginComplete(String userId) throws DatabaseException {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

        User user = getUserById(userId);
        user.setFirstTimeLogin(false);
        userRepository.update(user);
    }

    @Override
    public String generateUserId() {
        return passwordService.generateUserId();
    }
}

