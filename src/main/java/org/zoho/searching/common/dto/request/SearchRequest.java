package org.zoho.searching.common.dto.request;

/**
 * Request DTO for search operations.
 * Type-safe query parameters.
 */
public class SearchRequest {
    private String searchType;      // "ticketId", "any"
    private String query;           // Search term
    private int limit;              // Result limit
    private int offset;             // Pagination offset

    public SearchRequest() {
        this.limit = 50;
        this.offset = 0;
    }

    public SearchRequest(String searchType, String query) {
        this.searchType = searchType;
        this.query = query;
        this.limit = 50;
        this.offset = 0;
    }

    public String getSearchType() {
        return searchType;
    }

    public void setSearchType(String searchType) {
        this.searchType = searchType;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }
}

