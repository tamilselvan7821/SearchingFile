package org.zoho.searching.infrastructure.repository;

import org.zoho.searching.dto.FileView;
import org.zoho.searching.common.exception.DatabaseException;
import jakarta.servlet.http.Part;
import java.util.Collection;

/**
 * Repository interface for Ticket persistence operations.
 * Handles all database operations related to tickets and files.
 * Separate from other repositories to follow Single Responsibility Principle.
 */
public interface TicketRepository {

    /**
     * Creates a new ticket with the given details.
     *
     * @param userId User ID who created the ticket
     * @param subject Ticket subject
     * @param description Ticket description
     * @return Generated ticket ID
     * @throws DatabaseException If database operation fails
     */
    Long createTicket(String userId, String subject, String description) throws DatabaseException;

    /**
     * Stores file metadata in database.
     *
     * @param ticketId Ticket ID the file belongs to
     * @param userId User ID (owner)
     * @param originalName Original filename
     * @param storedName Stored filename (typically UUID + original name)
     * @param filePath Full filesystem path to the file
     * @param mimeType MIME type of the file
     * @param fileSize Size in bytes
     * @throws DatabaseException If database operation fails
     */
    void storeFileMetadata(Long ticketId, String userId, String originalName,
                          String storedName, String filePath, String mimeType,
                          long fileSize) throws DatabaseException;

    /**
     * Retrieves file view information (file ID and original name) for a ticket.
     *
     * @param userId User ID
     * @param ticketId Ticket ID
     * @return List of FileView objects containing file details
     * @throws DatabaseException If database operation fails
     */
    java.util.List<FileView> getFilesByTicket(String userId, String ticketId) throws DatabaseException;

    /**
     * Retrieves the full filesystem path to a file.
     *
     * @param userId User ID
     * @param fileId File ID
     * @return Full path to the file
     * @throws DatabaseException If database operation fails
     */
    String getFilePath(String userId, String fileId) throws DatabaseException;

    /**
     * Checks if a username already exists in the database.
     *
     * @param username Username to check
     * @return true if username exists, false otherwise
     * @throws DatabaseException If database operation fails
     */
    boolean usernameExists(String username) throws DatabaseException;
}

