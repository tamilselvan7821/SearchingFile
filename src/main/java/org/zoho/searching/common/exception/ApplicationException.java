package org.zoho.searching.common.exception;

/**
 * Base exception class for all application exceptions.
 * All domain exceptions should extend this class.
 * Enables consistent exception handling across application.
 */
public class ApplicationException extends RuntimeException {

    private final String errorCode;
    private final Object[] args;

    /**
     * Creates exception with error code (for i18n) and message.
     * 
     * @param message User-friendly message
     * @param errorCode Machine-readable error identifier
     */
    public ApplicationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.args = new Object[0];
    }

    /**
     * Creates exception with error code and message formatting arguments.
     * 
     * @param message Message template with {} placeholders
     * @param errorCode Machine-readable error identifier
     * @param args Values for template placeholders
     */
    public ApplicationException(String message, String errorCode, Object... args) {
        super(message);
        this.errorCode = errorCode;
        this.args = args;
    }

    /**
     * Creates exception with cause.
     * 
     * @param message User-friendly message
     * @param errorCode Machine-readable error identifier
     * @param cause Root cause exception
     */
    public ApplicationException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.args = new Object[0];
    }

    /**
     * Creates exception with cause and formatting arguments.
     */
    public ApplicationException(String message, String errorCode, Throwable cause, Object... args) {
        super(message, cause);
        this.errorCode = errorCode;
        this.args = args;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Object[] getArgs() {
        return args;
    }
}

