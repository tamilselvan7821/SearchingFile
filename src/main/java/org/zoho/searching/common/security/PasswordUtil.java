package org.zoho.searching.common.security;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Password utility using BCrypt for secure hashing and verification.
 * NEVER use MD5, SHA1, or plain text passwords.
 * BCrypt automatically handles salt generation and stretching.
 */
public class PasswordUtil {

    // BCrypt cost (4-31). Higher = slower but more secure. 12 is good balance.
    private static final int BCRYPT_COST = 12;

    /**
     * Hashes password using BCrypt.
     * Should be called when creating new user or changing password.
     *
     * @param rawPassword Plain text password from user
     * @return Hashed password ready to store in database
     */
    public static String hashPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(BCRYPT_COST));
    }

    /**
     * Verifies password against stored hash.
     * Used during login to verify user credentials.
     *
     * @param rawPassword Plain text password from login form
     * @param storedHash Hashed password from database
     * @return true if password matches hash, false otherwise
     */
    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, storedHash);
        } catch (Exception e) {
            // Log error but don't expose
            return false;
        }
    }

    private PasswordUtil() {
        // Utility class - no instantiation
    }
}

