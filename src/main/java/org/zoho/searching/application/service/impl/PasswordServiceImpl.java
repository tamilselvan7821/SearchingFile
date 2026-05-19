package org.zoho.searching.application.service.impl;

import org.zoho.searching.application.service.PasswordService;
import org.mindrot.jbcrypt.BCrypt;
import java.util.UUID;

/**
 * Implementation of PasswordService.
 * Provides secure password operations using BCrypt hashing.
 * Pure business logic with no HTTP or database specifics.
 *
 * Security features:
 * - BCrypt with 12 salt rounds for password hashing
 * - Constant-time comparison to prevent timing attacks
 * - Enforced password strength requirements
 */
public class PasswordServiceImpl implements PasswordService {

    // BCrypt salt strength - higher value = more secure but slower
    private static final int BCRYPT_ROUNDS = 12;

    // Regex pattern for password strength validation
    private static final String PASSWORD_STRENGTH_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";

    /**
     * Default constructor - no dependencies required.
     * This service is stateless and can be instantiated freely.
     */
    public PasswordServiceImpl() {
    }

    @Override
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            // Log the error but don't expose it
            return false;
        }
    }

    @Override
    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
    }

    @Override
    public boolean isPasswordStrong(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        return password.matches(PASSWORD_STRENGTH_PATTERN);
    }

    @Override
    public String generateUserId() {
        return "USR_" + UUID.randomUUID().toString().toUpperCase().substring(0, 6);
    }
}

