package org.zoho.searching.infrastructure.repository.impl;

import org.zoho.searching.infrastructure.repository.TicketRepository;
import org.zoho.searching.dto.FileView;
import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.db.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of TicketRepository.
 * Handles all database operations for tickets and file metadata.
 * Pure JDBC-based persistence layer - no business logic here.
 */
public class TicketRepositoryImpl implements TicketRepository {

    private final Connection connection;

    public TicketRepositoryImpl() {
        this.connection = DBUtil.getConnection();
        if (this.connection == null) {
            throw new DatabaseException("Failed to obtain database connection");
        }
    }

    @Override
    public Long createTicket(String userId, String subject, String description) throws DatabaseException {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("userId cannot be null or empty");
        }
        if (subject == null || subject.isEmpty()) {
            throw new IllegalArgumentException("subject cannot be null or empty");
        }

        String sql = "INSERT INTO tickets (user_id, subject, description) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, userId);
            ps.setString(2, subject);
            ps.setString(3, description != null ? description : "");
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create ticket: " + e.getMessage(), e);
        }
        throw new DatabaseException("Failed to generate ticket ID");
    }

    @Override
    public void storeFileMetadata(Long ticketId, String userId, String originalName,
                                 String storedName, String filePath, String mimeType,
                                 long fileSize) throws DatabaseException {
        if (ticketId == null || ticketId <= 0) {
            throw new IllegalArgumentException("ticketId must be positive");
        }
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("userId cannot be null or empty");
        }

        String sql = "INSERT INTO ticket_files (ticket_id, user_id, original_name, stored_name, file_path, mime_type, file_size) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, ticketId);
            ps.setString(2, userId);
            ps.setString(3, originalName);
            ps.setString(4, storedName);
            ps.setString(5, filePath);
            ps.setString(6, mimeType);
            ps.setLong(7, fileSize);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to store file metadata: " + e.getMessage(), e);
        }
    }

    @Override
    public List<FileView> getFilesByTicket(String userId, String ticketId) throws DatabaseException {
        List<FileView> fileViews = new ArrayList<>();

        if (userId == null || userId.isEmpty() || ticketId == null || ticketId.isEmpty()) {
            return fileViews; // Return empty list for invalid inputs
        }

        String sql = "SELECT file_id, original_name FROM ticket_files WHERE ticket_id = ? AND user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            Long ticketIdLong = Long.parseLong(ticketId);
            ps.setLong(1, ticketIdLong);
            ps.setString(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FileView fileView = new FileView();
                    fileView.setFileId(rs.getLong("file_id"));
                    fileView.setFileName(rs.getString("original_name"));
                    fileViews.add(fileView);
                }
            }
        } catch (SQLException | NumberFormatException e) {
            throw new DatabaseException("Failed to retrieve files for ticket: " + e.getMessage(), e);
        }
        return fileViews;
    }

    @Override
    public String getFilePath(String userId, String fileId) throws DatabaseException {
        if (userId == null || userId.isEmpty() || fileId == null || fileId.isEmpty()) {
            return "";
        }

        String sql = "SELECT file_path FROM ticket_files WHERE user_id = ? AND file_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            Long fileIdLong = Long.parseLong(fileId);
            ps.setString(1, userId);
            ps.setLong(2, fileIdLong);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("file_path");
                }
            }
        } catch (SQLException | NumberFormatException e) {
            throw new DatabaseException("Failed to retrieve file path: " + e.getMessage(), e);
        }
        return "";
    }

    @Override
    public boolean usernameExists(String username) throws DatabaseException {
        if (username == null || username.isEmpty()) {
            return false;
        }

        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check username existence: " + e.getMessage(), e);
        }
    }
}

