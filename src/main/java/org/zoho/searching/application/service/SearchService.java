package org.zoho.searching.application.service;

import org.zoho.searching.common.dto.request.SearchRequest;
import org.zoho.searching.common.exception.DatabaseException;
import java.util.List;

/**
 * Service interface for search operations.
 * Provides high-level search functionality with user permissions.
 * Orchestrates repository and validation layers.
 */
public interface SearchService {

    /**
     * Searches by ticket ID.
     * Applies user permission filters.
     *
     * @param request SearchRequest with ticket ID query
     * @param userId Current user ID (for permission filtering)
     * @return List of search results visible to user
     * @throws DatabaseException If search operation fails
     */
    List<?> searchByTicketId(SearchRequest request, String userId) throws DatabaseException;

    /**
     * Performs global search across all documents.
     * Applies user permission filters.
     *
     * @param request SearchRequest with search query
     * @param userId Current user ID (for permission filtering)
     * @return List of search results visible to user
     * @throws DatabaseException If search operation fails
     */
    List<?> globalSearch(SearchRequest request, String userId) throws DatabaseException;

    /**
     * Gets search filters available to user.
     * Different roles/departments may have different filter options.
     *
     * @param userId Current user ID
     * @return Available search filters
     */
    Object getSearchFilters(String userId);
}

