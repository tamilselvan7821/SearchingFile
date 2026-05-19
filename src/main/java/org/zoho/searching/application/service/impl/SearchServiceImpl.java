package org.zoho.searching.application.service.impl;

import org.zoho.searching.application.service.SearchService;
import org.zoho.searching.common.dto.request.SearchRequest;
import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.infrastructure.repository.SearchRepository;

import java.util.List;

/**
 * Implementation of SearchService.
 * Orchestrates search repository with business logic.
 */
public class SearchServiceImpl implements SearchService {

    private final SearchRepository searchRepository;

    public SearchServiceImpl(SearchRepository searchRepository) {
        if (searchRepository == null) {
            throw new IllegalArgumentException("SearchRepository cannot be null");
        }
        this.searchRepository = searchRepository;
    }

    @Override
    public List<?> searchByTicketId(SearchRequest request, String userId) throws DatabaseException {
        if (request == null || request.getQuery() == null) {
            throw new IllegalArgumentException("Search request and query cannot be null");
        }
        
        return searchRepository.searchByTicketId(
            request.getQuery(),
            userId,
            request.getLimit()
        );
    }

    @Override
    public List<?> globalSearch(SearchRequest request, String userId) throws DatabaseException {
        if (request == null || request.getQuery() == null) {
            throw new IllegalArgumentException("Search request and query cannot be null");
        }
        
        return searchRepository.globalSearch(
            request.getQuery(),
            userId,
            request.getLimit()
        );
    }

    @Override
    public Object getSearchFilters(String userId) {
        // TODO: Implement search filter retrieval
        // Different users/roles may have different available filters
        return null;
    }
}

