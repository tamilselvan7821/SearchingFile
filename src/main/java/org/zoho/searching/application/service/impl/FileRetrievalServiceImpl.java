package org.zoho.searching.application.service.impl;

import org.zoho.searching.application.service.FileRetrievalService;
import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.infrastructure.repository.TicketRepository;

/**
 * Implementation of FileRetrievalService.
 * Handles file path resolution with permission checking.
 * Pure business logic with no HTTP specifics.
 *
 * Responsibilities:
 * - Retrieve file paths from ticket repository
 * - Validate user permissions before returning paths
 * - Handle access control
 */
public class FileRetrievalServiceImpl implements FileRetrievalService {

    private final TicketRepository ticketRepository;

    /**
     * Constructor with dependency injection.
     * TicketRepository is required.
     *
     * @param ticketRepository Repository for ticket/file operations
     * @throws IllegalArgumentException If repository is null
     */
    public FileRetrievalServiceImpl(TicketRepository ticketRepository) {
        if (ticketRepository == null) {
            throw new IllegalArgumentException("TicketRepository cannot be null");
        }
        this.ticketRepository = ticketRepository;
    }

    @Override
    public String getFilePath(String userId, String fileId) throws DatabaseException {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (fileId == null || fileId.isEmpty()) {
            throw new IllegalArgumentException("File ID cannot be null or empty");
        }

        // Verify user has permission to access this file
        if (!canAccessFile(userId, fileId)) {
            throw new DatabaseException(
                    "Access denied to file: " + fileId,
                    "ACCESS_DENIED"
            );
        }

        // Retrieve and return the file path
        return ticketRepository.getFilePath(userId, fileId);
    }

    @Override
    public boolean canAccessFile(String userId, String fileId) throws DatabaseException {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (fileId == null || fileId.isEmpty()) {
            throw new IllegalArgumentException("File ID cannot be null or empty");
        }

        try {
            // Try to retrieve the file path - if successful, user has access
            // This works because getFilePath uses WHERE user_id = ? and file_id = ?
            // If no result is found, an exception will be thrown
            String filePath = ticketRepository.getFilePath(userId, fileId);
            return filePath != null && !filePath.isEmpty();
        } catch (Exception e) {
            // File not found for this user = no access
            return false;
        }
    }
}

