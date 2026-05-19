package org.zoho.searching.infrastructure.repository.impl;

import org.zoho.searching.infrastructure.repository.UserRepository;
import org.zoho.searching.common.model.User;
import org.zoho.searching.common.exception.DatabaseException;
import java.sql.*;

/**
 * JDBC implementation of UserRepository.
 * Handles all SQL operations for User persistence.
 *
 * Key responsibilities:
 * - SQL query execution
 * - Result set mapping to User objects
 * - Exception handling (SQL → DatabaseException)
 * - Connection management (using DBUtil connection pool)
 *
 * Note: This implementation uses the existing DBUtil class.
 * In production, consider using HikariCP for connection pooling.
 */
public class UserRepositoryImpl implements UserRepository {

    // No hard-coded timestamp columns assumed in target schema

    @Override
    public User findByUsername(String username) throws DatabaseException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }

        // Use actual column names from existing database schema (no created_at/updated_at assumed)
        String sql = "SELECT user_id, username, email, password_hash, role, " +
                     "is_active, failed_login_attempts, account_locked_until, " +
                     "firsttime_login " +
                     "FROM users WHERE username = ?";

        try {
            // Using DBUtil to get connection (existing code)
            Connection conn = org.zoho.searching.db.DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error finding user by username: " + username,
                "USER_QUERY_ERROR",
                e
            );
        }
    }

    @Override
    public User findByUserId(String userId) throws DatabaseException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

        // Use actual column names from existing database schema (no created_at/updated_at assumed)
        String sql = "SELECT user_id, username, email, password_hash, role, " +
                     "is_active, failed_login_attempts, account_locked_until, " +
                     "firsttime_login " +
                     "FROM users WHERE user_id = ?";

        try {
            Connection conn = org.zoho.searching.db.DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, userId);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error finding user by ID: " + userId,
                "USER_QUERY_ERROR",
                e
            );
        }
    }

    @Override
    public void save(User user) throws DatabaseException {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        if (user.getUsername() == null || user.getEmail() == null) {
            throw new IllegalArgumentException("Username and email are required");
        }

        // Do not assume created_at column exists; insert only known columns
        String sql = "INSERT INTO users (user_id, username, email, password_hash, role, is_active) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = org.zoho.searching.db.DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setString(1, user.getUserId());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPasswordHash());
            stmt.setString(5, user.getRole() != null ? user.getRole() : "user");
            stmt.setBoolean(6, user.isActive());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error saving user",
                "USER_INSERT_ERROR",
                e
            );
        }
    }

    @Override
    public void update(User user) throws DatabaseException {
        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException("User and user ID cannot be null");
        }

        // Update known columns only; do not assume updated_at exists
        String sql = "UPDATE users SET username = ?, email = ?, password_hash = ?, role = ?, is_active = ? WHERE user_id = ?";

        try {
            Connection conn = org.zoho.searching.db.DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getRole());
            stmt.setBoolean(5, user.isActive());
            stmt.setString(6, user.getUserId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error updating user: " + user.getUserId(),
                "USER_UPDATE_ERROR",
                e
            );
        }
    }

    @Override
    public void increaseFailAttempt(String userId, int newAttemptCount) throws DatabaseException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

        // align with DB column: failed_login_attempts
        String sql = "UPDATE users SET failed_login_attempts = ? WHERE user_id = ?";

        try {
            Connection conn = org.zoho.searching.db.DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setInt(1, newAttemptCount);
            stmt.setString(2, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error updating failed attempts for user: " + userId,
                "USER_UPDATE_ERROR",
                e
            );
        }
    }

    @Override
    public void resetFailedAttempts(String userId) throws DatabaseException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

        // align with DB column: failed_login_attempts
        String sql = "UPDATE users SET failed_login_attempts = 0, account_locked_until = NULL WHERE user_id = ?";

        try {
            Connection conn = org.zoho.searching.db.DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error resetting failed attempts for user: " + userId,
                "USER_UPDATE_ERROR",
                e
            );
        }
    }

    @Override
    public void lockAccountTemporarily(String userId, Timestamp lockedUntil) throws DatabaseException {
        if (userId == null || lockedUntil == null) {
            throw new IllegalArgumentException("User ID and locked until timestamp are required");
        }

        String sql = "UPDATE users SET account_locked_until = ? WHERE user_id = ?";

        try {
            Connection conn = org.zoho.searching.db.DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setTimestamp(1, lockedUntil);
            stmt.setString(2, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error locking account for user: " + userId,
                "USER_UPDATE_ERROR",
                e
            );
        }
    }

    @Override
    public void blockAccountPermanently(String userId) throws DatabaseException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

        String sql = "UPDATE users SET is_active = FALSE WHERE user_id = ?";

        try {
            Connection conn = org.zoho.searching.db.DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error blocking account for user: " + userId,
                "USER_UPDATE_ERROR",
                e
            );
        }
    }

    @Override
    public void unlockAccount(String userId) throws DatabaseException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

        String sql = "UPDATE users SET account_locked_until = NULL WHERE user_id = ?";

        try {
            Connection conn = org.zoho.searching.db.DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error unlocking account for user: " + userId,
                "USER_UPDATE_ERROR",
                e
            );
        }
    }

    /**
     * Maps database ResultSet row to User domain object.
     * Centralizes ORM logic in one place for easy maintenance.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();

        user.setUserId(rs.getString("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("is_active"));
        // map to actual DB column names; created_at/updated_at not assumed present
        user.setFailedLoginAttempt(rs.getInt("failed_login_attempts"));
        user.setAccountLockedUntil(rs.getTimestamp("account_locked_until"));
        user.setFirstTimeLogin(rs.getBoolean("firsttime_login"));

        return user;
    }
}

