-- =============================================================
-- SearchingFile migration script (adjusted to match live schema)
-- This script is idempotent where possible (uses IF NOT EXISTS)
-- Run against the 'searchingfile' database.
-- =============================================================

USE searchingfile;

-- -------------------------------------------------------------
-- Core tables (match live schema seen in production)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id               CHAR(36)    NOT NULL PRIMARY KEY,
    username              VARCHAR(100) NOT NULL UNIQUE,
    email                 VARCHAR(255) DEFAULT NULL,
    password_hash         VARCHAR(255) NOT NULL,
    firsttime_login       TINYINT(1)   NOT NULL DEFAULT 1,
    created_at            TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    role                  VARCHAR(50)  NOT NULL,
    is_active             TINYINT(1)   DEFAULT 1,
    failed_login_attempts INT          DEFAULT 0,
    account_locked_until  TIMESTAMP    NULL,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tickets (
    ticket_id   BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id     CHAR(36)     NOT NULL,
    subject     VARCHAR(255) DEFAULT NULL,
    description TEXT         DEFAULT NULL,
    status      VARCHAR(50)  DEFAULT 'OPEN',
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ticket_files (
    file_id       BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ticket_id     BIGINT       NOT NULL,
    user_id       CHAR(36)     NOT NULL,
    original_name VARCHAR(255) DEFAULT NULL,
    stored_name   VARCHAR(255) DEFAULT NULL,
    file_path     VARCHAR(500) DEFAULT NULL,
    mime_type     VARCHAR(100) DEFAULT NULL,
    file_size     BIGINT       DEFAULT NULL,
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ticket_id) REFERENCES tickets(ticket_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)   REFERENCES users(user_id)    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -------------------------------------------------------------
-- Optional / supporting tables (keep existing definitions)
-- -------------------------------------------------------------
-- Employee profile (keeps backward compatibility)
CREATE TABLE IF NOT EXISTS employees (
    employee_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       VARCHAR(50) NOT NULL UNIQUE,
    department    VARCHAR(100) DEFAULT 'General',
    phone         VARCHAR(20),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Technician profile
CREATE TABLE IF NOT EXISTS technicians (
    technician_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         VARCHAR(50) NOT NULL UNIQUE,
    specialization  VARCHAR(100) DEFAULT 'General IT',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Ticket comments
CREATE TABLE IF NOT EXISTS ticket_comments (
    comment_id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id   BIGINT       NOT NULL,
    user_id     VARCHAR(50)  NOT NULL,
    message     TEXT         NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ticket_id) REFERENCES tickets(ticket_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)   REFERENCES users(user_id)    ON DELETE CASCADE
);

-- Migration helpers / notes
-- If you previously used a different role naming, you can update values here.
-- UPDATE users SET role = 'employee' WHERE role = 'user';

-- Quick verification queries (no-op in scripts that enforce non-interactive runs)
SELECT 'Migration script loaded.' AS status;
SHOW TABLES;
DESCRIBE tickets;
