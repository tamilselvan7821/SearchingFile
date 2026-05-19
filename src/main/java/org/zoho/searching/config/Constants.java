package org.zoho.searching.config;

/**
 * Application-wide constants.
 * Prevents magic strings/numbers scattered throughout code.
 * Single source of truth for constant values.
 */
public class Constants {

    // ==================== ROLES ====================
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_USER = "user";

    // ==================== SESSION ATTRIBUTES ====================
    public static final String SESSION_ATTR_USER_ID = "userid";
    public static final String SESSION_ATTR_USER_NAME = "userName";
    public static final String SESSION_ATTR_USER_EMAIL = "mail";
    public static final String SESSION_ATTR_ADMIN_NAME = "adminName";
    public static final String SESSION_ATTR_AUTH_CONTEXT = "authContext";
    public static final String SESSION_ATTR_CSRF_TOKEN = "csrfToken";

    // ==================== REQUEST ATTRIBUTES ====================
    public static final String REQUEST_ATTR_ERROR = "error";
    public static final String REQUEST_ATTR_MESSAGE = "message";
    public static final String REQUEST_ATTR_USER = "user";

    // ==================== SECURITY CONSTANTS ====================
    public static final int MAX_USERNAME_LENGTH = 100;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 128;
    public static final int MAX_EMAIL_LENGTH = 255;
    public static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;
    public static final int MAX_PERMANENT_BLOCK_ATTEMPTS = 10;

    // ==================== SEARCH CONSTANTS ====================
    public static final String SEARCH_TYPE_TICKET_ID = "ticketId";
    public static final String SEARCH_TYPE_GLOBAL = "any";
    public static final int DEFAULT_SEARCH_LIMIT = 50;
    public static final int MAX_SEARCH_RESULTS = 1000;
    public static final int MAX_LOGIN_ATTEMPTS = 5;

    // ==================== FILE CONSTANTS ====================
    public static final String[] ALLOWED_FILE_TYPES = {
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "text/plain"
    };

    // ==================== HTTP CONSTANTS ====================
    public static final String HEADER_CONTENT_TYPE = "Content-Type";
    public static final String HEADER_CACHE_CONTROL = "Cache-Control";
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String CONTENT_TYPE_HTML = "text/html";

    // ==================== ERROR CODES ====================
    public static final String ERROR_INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String ERROR_ACCOUNT_LOCKED = "ACCOUNT_LOCKED";
    public static final String ERROR_ACCOUNT_BLOCKED = "ACCOUNT_BLOCKED";
    public static final String ERROR_SESSION_EXPIRED = "SESSION_EXPIRED";
    public static final String ERROR_UNAUTHORIZED = "UNAUTHORIZED";
    public static final String ERROR_VALIDATION_FAILED = "VALIDATION_FAILED";
    public static final String ERROR_USER_NOT_FOUND = "USER_NOT_FOUND";
    public static final String ERROR_DUPLICATE_USER = "DUPLICATE_USER";
    public static final String ERROR_DATABASE = "DATABASE_ERROR";
    public static final String ERROR_INTERNAL_SERVER = "INTERNAL_SERVER_ERROR";

    private Constants() {
        // Utility class - no instantiation
    }
}

