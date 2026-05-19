package org.zoho.searching.config;

/**
 * Centralized configuration management for the application.
 * Loads properties from application.properties file.
 * Single point of truth for all configuration values.
 */
public class ApplicationProperties {

    // Database Configuration
    public static final String DB_URL = System.getProperty("db.url", 
        "jdbc:mysql://localhost:3306/searchingfile?useSSL=false&serverTimezone=UTC");
    public static final String DB_USER = System.getProperty("db.user", "root");
    public static final String DB_PASSWORD = System.getProperty("db.password", "");
    
    // Connection Pool Configuration
    public static final int DB_POOL_SIZE = Integer.parseInt(
        System.getProperty("db.pool.size", "10"));
    public static final int DB_POOL_MAX_SIZE = Integer.parseInt(
        System.getProperty("db.pool.max.size", "20"));
    public static final long DB_POOL_TIMEOUT_MS = Long.parseLong(
        System.getProperty("db.pool.timeout.ms", "30000"));

    // File Upload Configuration
    public static final String UPLOAD_DIR = System.getProperty("upload.dir", 
        "/home/tamilselvan/tamil/balasan/searchingfile/uploads");
    public static final long MAX_FILE_SIZE = Long.parseLong(
        System.getProperty("file.max.size", String.valueOf(50 * 1024 * 1024))); // 50MB
    public static final long MAX_REQUEST_SIZE = Long.parseLong(
        System.getProperty("file.max.request.size", String.valueOf(200 * 1024 * 1024))); // 200MB

    // Lucene Configuration
    public static final String LUCENE_INDEX_PATH = System.getProperty("lucene.index.path", 
        "/home/tamilselvan/tamil/balasan/searchingfile/data/lucene_index");

    // Security Configuration
    public static final int MAX_LOGIN_ATTEMPTS = Integer.parseInt(
        System.getProperty("security.max.login.attempts", "5"));
    public static final long ACCOUNT_LOCK_DURATION_MS = Long.parseLong(
        System.getProperty("security.account.lock.duration.ms", 
            String.valueOf(30 * 60 * 1000))); // 30 minutes
    public static final int SESSION_TIMEOUT_MINUTES = Integer.parseInt(
        System.getProperty("security.session.timeout.minutes", "30"));
    public static final boolean USE_SECURE_COOKIES = Boolean.parseBoolean(
        System.getProperty("security.use.secure.cookies", "true"));

    // Logging Configuration
    public static final boolean ENABLE_AUDIT_LOGGING = Boolean.parseBoolean(
        System.getProperty("logging.audit.enabled", "true"));
    public static final String LOG_LEVEL = System.getProperty("logging.level", "INFO");

    private ApplicationProperties() {
        // Utility class - no instantiation
    }
}

