package org.zoho.searching.common.validation;

import org.zoho.searching.common.dto.request.LoginRequest;
import org.zoho.searching.config.Constants;

/**
 * Validates user login requests.
 * Checks for required fields, format, and length constraints.
 */
public class LoginRequestValidator {

    /**
     * Validates login request.
     * Returns ValidationResult with all found errors.
     */
    public static ValidationResult validate(LoginRequest request) {
        ValidationResult result = new ValidationResult();

        if (request == null) {
            result.addGlobalError("Request cannot be null");
            return result;
        }

        // Validate username
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            result.addError("username", "Username is required");
        } else if (request.getUsername().length() > Constants.MAX_USERNAME_LENGTH) {
            result.addError("username", 
                String.format("Username cannot exceed %d characters", Constants.MAX_USERNAME_LENGTH));
        } else if (!request.getUsername().matches("^[a-zA-Z0-9_@.\\-]+$")) {
            result.addError("username", "Username contains invalid characters");
        }

        // Validate password
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            result.addError("password", "Password is required");
        } else if (request.getPassword().length() < Constants.MIN_PASSWORD_LENGTH) {
            result.addError("password", 
                String.format("Password must be at least %d characters", Constants.MIN_PASSWORD_LENGTH));
        } else if (request.getPassword().length() > Constants.MAX_PASSWORD_LENGTH) {
            result.addError("password", 
                String.format("Password cannot exceed %d characters", Constants.MAX_PASSWORD_LENGTH));
        }

        return result;
    }
}

