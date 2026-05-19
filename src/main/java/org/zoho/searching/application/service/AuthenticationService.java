package org.zoho.searching.application.service;

import org.zoho.searching.common.dto.request.LoginRequest;
import org.zoho.searching.common.dto.response.LoginResponse;
import org.zoho.searching.common.exception.AuthenticationException;
import org.zoho.searching.common.model.User;

/**
 * Service interface for authentication operations.
 * Handles user authentication and user account management.
 * Business logic layer - no HTTP or database specifics here.
 * 
 * This service:
 * - Validates credentials
 * - Manages failed login attempts
 * - Handles account lockouts
 * - Never exposes sensitive data
 */
public interface AuthenticationService {

    /**
     * Authenticates user with username and password.
     * Checks credentials, account status, and failed attempts.
     * Updates failed attempt counters on failure.
     * 
     * @param request LoginRequest containing username and password
     * @return LoginResponse with user info if successful
     * @throws AuthenticationException If authentication fails (with specific reason)
     */
    LoginResponse authenticate(LoginRequest request) throws AuthenticationException;

    /**
     * Gets user details by ID.
     * Used for session restoration or user profile queries.
     * 
     * @param userId User ID
     * @return User object
     * @throws AuthenticationException If user not found
     */
    User getUserById(String userId) throws AuthenticationException;

    /**
     * Checks if account is locked/blocked.
     * Temporary locks (< 30 min) are auto-release-able.
     * Permanent blocks (> 10 failed attempts) require admin intervention.
     * 
     * @param userId User ID
     * @return true if account is currently inaccessible
     */
    boolean isAccountLocked(String userId);

    /**
     * Unlocks temporarily locked account.
     * Can only unlock temporary locks, not permanent blocks.
     * 
     * @param userId User ID
     * @return true if unlock successful, false if not locked
     */
    boolean unlockTemporaryLock(String userId);

    /**
     * Records successful login for audit/security purposes.
     * 
     * @param userId User ID
     */
    void recordSuccessfulLogin(String userId);

    /**
     * Records failed login attempt.
     * Used to track brute force attacks.
     * 
     * @param userId User ID
     */
    void recordFailedLogin(String userId);
}

