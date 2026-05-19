package org.zoho.searching.common.validation;

import org.zoho.searching.common.dto.request.SearchRequest;
import org.zoho.searching.config.Constants;

/**
 * Validates search requests.
 * Ensures search parameters are valid before executing database queries.
 */
public class SearchRequestValidator {

    public static ValidationResult validate(SearchRequest request) {
        ValidationResult result = new ValidationResult();

        if (request == null) {
            result.addGlobalError("Search request cannot be null");
            return result;
        }

        // Validate search type
        if (request.getSearchType() == null || request.getSearchType().trim().isEmpty()) {
            result.addError("searchType", "Search type is required");
        } else if (!isValidSearchType(request.getSearchType())) {
            result.addError("searchType",
                "Invalid search type. Must be 'ticketId' or 'any'");
        }

        // Validate query
        if (request.getQuery() == null || request.getQuery().trim().isEmpty()) {
            result.addError("query", "Search query is required");
        } else if (request.getQuery().length() > 500) {
            result.addError("query", "Search query is too long (max 500 characters)");
        }

        // Validate pagination
        if (request.getLimit() <= 0) {
            result.addError("limit", "Limit must be greater than 0");
        } else if (request.getLimit() > Constants.MAX_SEARCH_RESULTS) {
            result.addError("limit",
                String.format("Limit cannot exceed %d", Constants.MAX_SEARCH_RESULTS));
        }

        if (request.getOffset() < 0) {
            result.addError("offset", "Offset cannot be negative");
        }

        return result;
    }

    private static boolean isValidSearchType(String type) {
        return Constants.SEARCH_TYPE_TICKET_ID.equals(type) ||
               Constants.SEARCH_TYPE_GLOBAL.equals(type);
    }
}

