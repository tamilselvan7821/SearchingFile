package org.zoho.searching.application.service;

import org.zoho.searching.dto.TicketSearchResult;
import org.zoho.searching.common.exception.DatabaseException;

import java.util.List;

/**
 * Service for Lucene-based search operations.
 * Handles full-text search across indexed documents.
 *
 * Responsibilities:
 * - Perform Lucene searches by various criteria
 * - Parse search queries
 * - Filter results by user permissions
 * - Format results for presentation
 */
public interface LuceneSearchService {

    /**
     * Search documents by ticket ID.
     * Returns all indexed documents belonging to a specific ticket.
     *
     * @param ticketId Ticket ID to search for
     * @param userId User ID (for permission check)
     * @return List of TicketSearchResult objects
     * @throws DatabaseException If search fails
     */
    List<TicketSearchResult> searchByTicketId(String ticketId, String userId) throws DatabaseException;

    /**
     * Perform global full-text search.
     * Searches across subject, description, filename, and file content.
     *
     * @param query Search query text
     * @param userId User ID (for permission filtering)
     * @return List of TicketSearchResult objects
     * @throws DatabaseException If search fails
     */
    List<TicketSearchResult> globalSearch(String query, String userId) throws DatabaseException;

    /**
     * Rebuilds the entire Lucene index.
     * Should only be called during maintenance windows.
     *
     * @throws DatabaseException If rebuild fails
     */
    void rebuildIndex() throws DatabaseException;
}

