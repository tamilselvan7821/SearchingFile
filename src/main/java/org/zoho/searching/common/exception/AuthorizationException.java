package org.zoho.searching.common.exception;

import org.zoho.searching.config.Constants;

/**
 * Thrown when user lacks permissions for requested operation.
 * User is authenticated but not authorized for this action.
 */
public class AuthorizationException extends ApplicationException {

    public AuthorizationException(String message) {
        super(message, Constants.ERROR_UNAUTHORIZED);
    }

    public AuthorizationException(String message, String errorCode) {
        super(message, errorCode);
    }

    public AuthorizationException(String message, Throwable cause) {
        super(message, Constants.ERROR_UNAUTHORIZED, cause);
    }
}

