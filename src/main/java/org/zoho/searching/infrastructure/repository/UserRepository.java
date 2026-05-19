package org.zoho.searching.infrastructure.repository;

import org.zoho.searching.common.model.User;
import org.zoho.searching.common.exception.DatabaseException;

/**
 * Repository interface for User persistence operations.
 * Defines contract for all user-related database operations.
 * Implementations handle SQL execution and transactions.
 * 
 * This interface allows:
 * - Easy mocking in tests
 * - Swapping implementations without changing service code
 * - Clear contract of what operations are available
 */
public interface UserRepository {

    /**
     * Finds user by unique username.
     * 
     * @param username Username to search for
     * @return User object if found, null if not found
     * @throws DatabaseException If database operation fails
     */
    User findByUsername(String username) throws DatabaseException;

    /**
     * Finds user by unique user ID.
     * 
     * @param userId User ID to search for
     * @return User object if found, null if not found
     * @throws DatabaseException If database operation fails
     */
    User findByUserId(String userId) throws DatabaseException;

    /**
     * Saves new user to database.
     * Should validate that username/email don't already exist.
     * 
     * @param user User object to save (userId will be generated if null)
     * @throws DatabaseException If database operation fails
     * @throws IllegalArgumentException If required fields are null
     */
    void save(User user) throws DatabaseException;

    /**
     * Updates existing user.
     * 
     * @param user User object with updated fields
     * @throws DatabaseException If database operation fails
     * @throws IllegalArgumentException If user ID is null
     */
    void update(User user) throws DatabaseException;

    /**
     * Increments failed login attempt counter for user.
     * 
     * @param userId User ID
     * @param newAttemptCount New attempt count
     * @throws DatabaseException If database operation fails
     */
    void increaseFailAttempt(String userId, int newAttemptCount) throws DatabaseException;

    /**
     * Resets failed login attempt counter to 0.
     * Called after successful login.
     * 
     * @param userId User ID
     * @throws DatabaseException If database operation fails
     */
    void resetFailedAttempts(String userId) throws DatabaseException;

    /**
     * Locks user account until specified timestamp.
     * Used for temporary lockout after multiple failed attempts.
     * 
     * @param userId User ID
     * @param lockedUntil When account should be unlocked
     * @throws DatabaseException If database operation fails
     */
    void lockAccountTemporarily(String userId, java.sql.Timestamp lockedUntil) throws DatabaseException;

    /**
     * Permanently blocks user account.
     * Used for severe security violations.
     * 
     * @param userId User ID
     * @throws DatabaseException If database operation fails
     */
    void blockAccountPermanently(String userId) throws DatabaseException;

    /**
     * Unlocks a temporarily locked account.
     * 
     * @param userId User ID
     * @throws DatabaseException If database operation fails
     */
    void unlockAccount(String userId) throws DatabaseException;
}

