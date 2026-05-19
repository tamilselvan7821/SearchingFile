package org.zoho.searching.application.service;

import org.zoho.searching.common.exception.DatabaseException;

/**
 * Service interface for file retrieval operations.
 * Handles file path resolution and file access operations.
 * Business logic layer - no HTTP or database specifics.
 *
 * Responsibilities:
 * - Retrieve file paths for downloads/views
 * - Validate user permissions for file access
 * - Coordinate with file storage and metadata
 */
public interface FileRetrievalService {

    /**
     * Gets the file path for a specific file.
     * Verifies that the user has permission to access the file.
     *
     * @param userId Current user ID (for permission check)
     * @param fileId File ID to retrieve
     * @return Full file system path to the file
     * @throws DatabaseException If file not found or access denied
     */
    String getFilePath(String userId, String fileId) throws DatabaseException;

    /**
     * Validates if user has permission to access a file.
     * Used to prevent unauthorized access to other users' tickets.
     *
     * @param userId User ID requesting access
     * @param fileId File ID to check
     * @return true if user can access file, false otherwise
     * @throws DatabaseException If validation fails
     */
    boolean canAccessFile(String userId, String fileId) throws DatabaseException;
}

