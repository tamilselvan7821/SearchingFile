package org.zoho.searching.common.exception;

import org.zoho.searching.config.Constants;

/**
 * Thrown when authentication fails (invalid credentials, expired session).
 * Signals that user cannot be identified/verified.
 */
public class AuthenticationException extends ApplicationException {

    public AuthenticationException(String message) {
        super(message, Constants.ERROR_INVALID_CREDENTIALS);
    }

    public AuthenticationException(String message, String errorCode) {
        super(message, errorCode);
    }

    public AuthenticationException(String message, String errorCode, Throwable cause) {
        super(message, errorCode, cause);
    }
}

