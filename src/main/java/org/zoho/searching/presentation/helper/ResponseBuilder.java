package org.zoho.searching.presentation.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.zoho.searching.common.dto.response.ApiResponse;

import java.io.IOException;

/**
 * Helper for building HTTP responses.
 * Centralizes response formatting and serialization.
 * 
 * Usage:
 * ResponseBuilder.sendJsonResponse(response, ApiResponse.success(data));
 * ResponseBuilder.sendJsonError(response, 400, "Invalid input");
 */
public class ResponseBuilder {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Sends JSON response with status code and data.
     */
    public static <T> void sendJsonResponse(HttpServletResponse response, int statusCode, ApiResponse<T> apiResponse) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(statusCode);
        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
    }

    /**
     * Sends success JSON response (200 OK).
     */
    public static <T> void sendJsonSuccess(HttpServletResponse response, ApiResponse<T> apiResponse) throws IOException {
        sendJsonResponse(response, HttpServletResponse.SC_OK, apiResponse);
    }

    /**
     * Sends error JSON response.
     */
    public static void sendJsonError(HttpServletResponse response, int statusCode, String message, String errorCode) throws IOException {
        ApiResponse<?> apiResponse = ApiResponse.error(message, errorCode);
        sendJsonResponse(response, statusCode, apiResponse);
    }

    /**
     * Adds security headers to response.
     * Prevents common web vulnerabilities.
     */
    public static void addSecurityHeaders(HttpServletResponse response) {
        response.setHeader("X-Content-Type-Options", "nosniff");           // Prevent MIME type sniffing
        response.setHeader("X-Frame-Options", "DENY");                    // Prevent clickjacking
        response.setHeader("X-XSS-Protection", "1; mode=block");          // Enable XSS filter
        response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains"); // Force HTTPS
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
    }

    private ResponseBuilder() {
        // Utility class - no instantiation
    }
}

