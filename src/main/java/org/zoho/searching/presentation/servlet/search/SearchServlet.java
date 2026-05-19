package org.zoho.searching.presentation.servlet.search;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.zoho.searching.application.factory.ServiceFactory;
import org.zoho.searching.application.service.SearchService;
import org.zoho.searching.common.dto.request.SearchRequest;
import org.zoho.searching.common.dto.response.ApiResponse;
import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.common.validation.SearchRequestValidator;
import org.zoho.searching.common.validation.ValidationResult;
import org.zoho.searching.config.Constants;
import org.zoho.searching.presentation.helper.RequestParser;
import org.zoho.searching.presentation.helper.ResponseBuilder;

import java.io.IOException;
import java.util.List;

/**
 * REFACTORED Search Servlet - Enterprise Version
 *
 * Demonstrates:
 * - Clean separation: HTTP → Service → Repository
 * - Input validation before service call
 * - Proper error handling with error codes
 * - JSON response format
 * - User ID extraction from session
 */
public class SearchServlet extends HttpServlet {

    private SearchService searchService;

    @Override
    public void init() throws ServletException {
        this.searchService = ServiceFactory.getSearchService();
        super.init();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        ResponseBuilder.addSecurityHeaders(response);

        try {
            // 1. GET USER ID FROM SESSION
            String userId = RequestParser.getUserIdFromSession(request);
            if (userId == null) {
                ResponseBuilder.sendJsonError(
                    response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "User not authenticated",
                    Constants.ERROR_SESSION_EXPIRED
                );
                return;
            }

            // 2. PARSE: Extract search parameters
            String searchType = RequestParser.getStringParameter(request, "type");
            String query = RequestParser.getStringParameter(request, "value");
            int limit = RequestParser.getIntParameter(request, "limit", Constants.DEFAULT_SEARCH_LIMIT);
            int offset = RequestParser.getIntParameter(request, "offset", 0);

            SearchRequest searchRequest = new SearchRequest(searchType, query);
            searchRequest.setLimit(limit);
            searchRequest.setOffset(offset);

            // 3. VALIDATE: Check search parameters
            ValidationResult validationResult = SearchRequestValidator.validate(searchRequest);
            if (!validationResult.isValid()) {
                ResponseBuilder.sendJsonError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid search parameters: " + validationResult.getAllErrors().get(0),
                    Constants.ERROR_VALIDATION_FAILED
                );
                return;
            }

            // 4. SEARCH: Call service layer
            List<?> results;
            if (Constants.SEARCH_TYPE_TICKET_ID.equals(searchType)) {
                results = searchService.searchByTicketId(searchRequest, userId);
            } else {
                results = searchService.globalSearch(searchRequest, userId);
            }

            // 5. RESPONSE: Send results
            ApiResponse<List<?>> apiResponse = ApiResponse.success(results);
            ResponseBuilder.sendJsonSuccess(response, apiResponse);

        } catch (DatabaseException e) {
            getServletContext().log("Search database error", e);
            ResponseBuilder.sendJsonError(
                response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Search operation failed",
                Constants.ERROR_DATABASE
            );
        } catch (Exception e) {
            getServletContext().log("Search error", e);
            ResponseBuilder.sendJsonError(
                response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "An error occurred during search",
                Constants.ERROR_INTERNAL_SERVER
            );
        }
    }
}

