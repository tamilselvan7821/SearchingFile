package org.zoho.searching.infrastructure.repository.impl;

import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.dto.TicketSearchResult;
import org.zoho.searching.infrastructure.repository.SearchRepository;
import org.zoho.searching.application.service.LuceneSearchService;
import org.zoho.searching.application.service.impl.LuceneSearchServiceImpl;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository implementation for search operations.
 *
 * NOTE: The original monolithic codebase used db.LuceneDb for both DB and index
 * operations. During refactor we introduced a LuceneSearchService which contains
 * the Lucene index access. This repository delegates search work to that
 * service to provide repository semantics for the rest of the application.
 */
public class SearchRepositoryImpl implements SearchRepository {

    private final LuceneSearchService luceneService;

    public SearchRepositoryImpl() {
        // Use the existing LuceneSearchService implementation which already
        // contains the Lucene index read logic extracted from the old LuceneDb.
        this.luceneService = new LuceneSearchServiceImpl();
    }

    @Override
    public List<Object> searchByTicketId(String ticketId, String userId, int limit) throws DatabaseException {
        List<TicketSearchResult> results = luceneService.searchByTicketId(ticketId, userId);
        return new ArrayList<>(results);
    }

    @Override
    public List<Object> globalSearch(String query, String userId, int limit) throws DatabaseException {
        List<TicketSearchResult> results = luceneService.globalSearch(query, userId);
        return new ArrayList<>(results);
    }

    @Override
    public void rebuildIndex() throws DatabaseException {
        // Delegate to service - service currently throws UnsupportedOperationException
        // until a proper rebuild implementation is added.
        luceneService.rebuildIndex();
    }

    @Override
    public void indexDocument(String documentId) throws DatabaseException {
        // TODO: Implement single-document indexing. The current refactor keeps
        // file extraction and indexing responsibilities in higher-level services.
        throw new DatabaseException("indexDocument not implemented");
    }

    @Override
    public void removeFromIndex(String documentId) throws DatabaseException {
        // TODO: Implement document removal from index based on document id.
        throw new DatabaseException("removeFromIndex not implemented");
    }
}

