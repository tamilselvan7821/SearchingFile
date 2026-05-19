package org.zoho.searching.infrastructure.repository;

import org.zoho.searching.common.exception.DatabaseException;
import java.util.List;

/**
 * Repository interface for search/document indexing operations.
 * Handles Lucene index searches and document retrieval.
 * Separate from UserRepository to follow Single Responsibility Principle.
 */
public interface SearchRepository {

    /**
     * Searches documents by ticket ID.
     * Uses Lucene full-text search on indexed documents.
     * 
     * @param ticketId Ticket ID to search for
     * @param userId User ID (for permission filtering)
     * @param limit Maximum results to return
     * @return List of search results
     * @throws DatabaseException If search operation fails
     */
    List<Object> searchByTicketId(String ticketId, String userId, int limit) throws DatabaseException;

    /**
     * Performs global search across all document fields.
     * Searches across content, metadata, filename, etc.
     * 
     * @param query Search query
     * @param userId User ID (for permission filtering)
     * @param limit Maximum results to return
     * @return List of search results
     * @throws DatabaseException If search operation fails
     */
    List<Object> globalSearch(String query, String userId, int limit) throws DatabaseException;

    /**
     * Rebuilds entire Lucene index.
     * Should only be done during maintenance windows.
     * 
     * @throws DatabaseException If rebuild fails
     */
    void rebuildIndex() throws DatabaseException;

    /**
     * Indexes a single document.
     * Called after document upload.
     * 
     * @param documentId Document to index
     * @throws DatabaseException If indexing fails
     */
    void indexDocument(String documentId) throws DatabaseException;

    /**
     * Removes document from index.
     * Called after document deletion.
     * 
     * @param documentId Document to remove from index
     * @throws DatabaseException If removal fails
     */
    void removeFromIndex(String documentId) throws DatabaseException;
}

