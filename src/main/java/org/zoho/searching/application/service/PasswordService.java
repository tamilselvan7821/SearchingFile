package org.zoho.searching.application.service;

/**
 * Service interface for password-related operations.
 * Handles password hashing, verification, and validation.
 * Pure business logic - no HTTP or database specifics.
 *
 * Responsibilities:
 * - Hash passwords using secure algorithms
 * - Verify passwords against hashes
 * - Validate password strength
 * - Generate secure random values
 */
public interface PasswordService {

    /**
     * Verifies a plain-text password against a hash.
     * Uses BCrypt for secure comparison.
     *
     * @param plainPassword Plain-text password from user input
     * @param hashedPassword Stored hashed password
     * @return true if password matches, false otherwise
     */
    boolean verifyPassword(String plainPassword, String hashedPassword);

    /**
     * Hashes a plain-text password using BCrypt.
     * Uses strong salt rounds for security.
     *
     * @param plainPassword Plain-text password to hash
     * @return Hashed password suitable for storage
     */
    String hashPassword(String plainPassword);

    /**
     * Validates password strength.
     * Requirements:
     * - At least 8 characters
     * - At least one lowercase letter
     * - At least one uppercase letter
     * - At least one digit
     * - At least one special character (@#$%^&+=!)
     *
     * @param password Password to validate
     * @return true if password meets strength requirements
     */
    boolean isPasswordStrong(String password);

    /**
     * Generates a secure random user ID.
     * Format: USR_XXXXXX (6 random alphanumeric characters)
     *
     * @return Generated user ID
     */
    String generateUserId();
}

