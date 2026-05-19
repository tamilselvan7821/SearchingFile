package org.zoho.searching.application.service;

import jakarta.servlet.http.Part;
import org.zoho.searching.common.exception.DatabaseException;

import java.util.Collection;

/**
 * Service for ticket-related business operations.
 * Orchestrates ticket creation, file uploads, and metadata management.
 *
 * Responsibilities:
 * - Create new tickets
 * - Handle file uploads to tickets
 * - Coordinate with file processing service
 * - Manage file storage paths
 * - Coordinate Lucene indexing
 *
 * This service bridges between controllers and repositories/utilities.
 */
public interface TicketService {

    /**
     * Creates a new ticket with attached files.
     * Coordinates:
     * - Ticket creation in database
     * - File storage on filesystem
     * - File metadata persistence
     * - Lucene indexing
     *
     * @param userId User ID who created the ticket
     * @param subject Ticket subject
     * @param description Ticket description
     * @param parts File uploads from request
     * @return Generated ticket ID
     * @throws DatabaseException If any operation fails
     */
    Long raiseTicket(String userId, String subject, String description, Collection<Part> parts) throws Exception;

    /**
     * Checks if username is already registered.
     *
     * @param username Username to check
     * @return true if username exists, false otherwise
     * @throws DatabaseException If database operation fails
     */
    boolean isUsernameAvailable(String username) throws DatabaseException;
}

