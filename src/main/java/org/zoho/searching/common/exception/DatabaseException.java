package org.zoho.searching.common.exception;

import org.zoho.searching.config.Constants;

/**
 * Thrown when database operation fails.
 * Wraps SQL exceptions and provides meaningful error messages.
 */
public class DatabaseException extends ApplicationException {

    public DatabaseException(String message) {
        super(message, Constants.ERROR_DATABASE);
    }

    public DatabaseException(String message, String errorCode) {
        super(message, errorCode);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, Constants.ERROR_DATABASE, cause);
    }

    public DatabaseException(String message, String errorCode, Throwable cause) {
        super(message, errorCode, cause);
    }
}

