package org.zoho.searching.application.service.impl;

import org.zoho.searching.application.service.AuthenticationService;
import org.zoho.searching.common.dto.request.LoginRequest;
import org.zoho.searching.common.dto.response.LoginResponse;
import org.zoho.searching.common.exception.AuthenticationException;
import org.zoho.searching.common.model.User;
import org.zoho.searching.common.security.PasswordUtil;
import org.zoho.searching.config.Constants;
import org.zoho.searching.config.ApplicationProperties;
import org.zoho.searching.infrastructure.repository.UserRepository;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Implementation of AuthenticationService.
 * Pure business logic for authentication without HTTP/database specifics.
 * 
 * Responsibilities:
 * - Validate credentials
 * - Manage failed login attempts
 * - Handle account lockouts
 * - Convert between DTOs and models
 * - Throw domain exceptions (not SQL exceptions)
 */
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;

    /**
     * Constructor with dependency injection.
     * Repository is provided externally (testable approach).
     */
    public AuthenticationServiceImpl(UserRepository userRepository) {
        if (userRepository == null) {
            throw new IllegalArgumentException("UserRepository cannot be null");
        }
        this.userRepository = userRepository;
    }

    @Override
    public LoginResponse authenticate(LoginRequest request) throws AuthenticationException {
        // Find user by username
        User user = userRepository.findByUsername(request.getUsername());
        
        if (user == null) {
            throw new AuthenticationException(
                "Invalid username or password",
                Constants.ERROR_INVALID_CREDENTIALS
            );
        }

        // Check if account is active
        if (!user.isActive()) {
            throw new AuthenticationException(
                "Your account is blocked. Contact administrator.",
                Constants.ERROR_ACCOUNT_BLOCKED
            );
        }

        // Check if account is temporarily locked
        if (user.getAccountLockedUntil() != null) {
            Timestamp now = Timestamp.valueOf(LocalDateTime.now());
            if (user.getAccountLockedUntil().after(now)) {
                long remainingMs = user.getAccountLockedUntil().getTime() - now.getTime();
                long remainingMinutes = remainingMs / (60 * 1000);
                long remainingSeconds = (remainingMs / 1000) % 60;
                
                throw new AuthenticationException(
                    String.format(
                        "Account locked. Try again after %d minutes %d seconds",
                        remainingMinutes, remainingSeconds
                    ),
                    Constants.ERROR_ACCOUNT_LOCKED
                );
            }
        }

        // Verify password
        if (!PasswordUtil.verifyPassword(request.getPassword(), user.getPasswordHash())) {
            // Increment failed login attempts
            user.setFailedLoginAttempt(user.getFailedLoginAttempt() + 1);
            
            if (user.getFailedLoginAttempt() == Constants.MAX_LOGIN_ATTEMPTS) {
                // Lock account for 30 minutes
                Timestamp lockUntil = Timestamp.valueOf(
                    LocalDateTime.now().plusMinutes(30)
                );
                userRepository.lockAccountTemporarily(user.getUserId(), lockUntil);
                
                throw new AuthenticationException(
                    "Too many failed attempts. Account locked for 30 minutes.",
                    Constants.ERROR_ACCOUNT_LOCKED
                );
            } else if (user.getFailedLoginAttempt() >= Constants.MAX_PERMANENT_BLOCK_ATTEMPTS) {
                // Permanently block account
                userRepository.blockAccountPermanently(user.getUserId());
                
                throw new AuthenticationException(
                    "Account blocked due to security policy. Contact administrator.",
                    Constants.ERROR_ACCOUNT_BLOCKED
                );
            } else {
                // Just increment counter
                userRepository.increaseFailAttempt(
                    user.getUserId(),
                    user.getFailedLoginAttempt()
                );
            }

            throw new AuthenticationException(
                "Invalid username or password",
                Constants.ERROR_INVALID_CREDENTIALS
            );
        }

        // Password is correct - reset failed attempts and return success
        if (user.getFailedLoginAttempt() > 0) {
            userRepository.resetFailedAttempts(user.getUserId());
        }

        // Unlock account if it was temporarily locked
        if (user.getAccountLockedUntil() != null) {
            userRepository.unlockAccount(user.getUserId());
        }

        return new LoginResponse(
            user.getUserId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole()
        );
    }

    @Override
    public User getUserById(String userId) throws AuthenticationException {
        User user = userRepository.findByUserId(userId);
        if (user == null) {
            throw new AuthenticationException(
                "User not found: " + userId,
                Constants.ERROR_USER_NOT_FOUND
            );
        }
        return user;
    }

    @Override
    public boolean isAccountLocked(String userId) {
        try {
            User user = userRepository.findByUserId(userId);
            if (user == null || !user.isActive()) {
                return true;
            }
            
            if (user.getAccountLockedUntil() == null) {
                return false;
            }
            
            Timestamp now = Timestamp.valueOf(LocalDateTime.now());
            return user.getAccountLockedUntil().after(now);
        } catch (Exception e) {
            // Fail secure - consider account locked on error
            return true;
        }
    }

    @Override
    public boolean unlockTemporaryLock(String userId) {
        try {
            User user = userRepository.findByUserId(userId);
            if (user != null && user.getAccountLockedUntil() != null) {
                userRepository.unlockAccount(userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void recordSuccessfulLogin(String userId) {
        try {
            // You might want to log this to audit table
            // auditRepository.log(userId, "LOGIN_SUCCESS", ...);
        } catch (Exception e) {
            // Non-critical - don't fail login if audit fails
        }
    }

    @Override
    public void recordFailedLogin(String userId) {
        try {
            // You might want to log this to audit table
            // auditRepository.log(userId, "LOGIN_FAILED", ...);
        } catch (Exception e) {
            // Non-critical - don't fail on audit error
        }
    }
}

