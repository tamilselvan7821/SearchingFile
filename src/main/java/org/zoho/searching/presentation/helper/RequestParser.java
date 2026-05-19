package org.zoho.searching.presentation.helper;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Helper for parsing and extracting HTTP request data safely.
 * Prevents common mistakes like:
 * - Null pointer exceptions on missing parameters
 * - Type conversion errors
 * - Whitespace issues
 */
public class RequestParser {

    /**
     * Gets string parameter safely.
     * Returns null if parameter doesn't exist.
     * Optionally trims whitespace.
     */
    public static String getStringParameter(HttpServletRequest request, String paramName) {
        String value = request.getParameter(paramName);
        return value != null ? value.trim() : null;
    }

    /**
     * Gets string parameter with default value.
     */
    public static String getStringParameter(HttpServletRequest request, String paramName, String defaultValue) {
        String value = getStringParameter(request, paramName);
        return value != null && !value.isEmpty() ? value : defaultValue;
    }

    /**
     * Gets integer parameter safely.
     * Returns defaultValue if parsing fails.
     */
    public static int getIntParameter(HttpServletRequest request, String paramName, int defaultValue) {
        try {
            String value = request.getParameter(paramName);
            return value != null ? Integer.parseInt(value.trim()) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Gets string parameter and validates it's not blank.
     */
    public static String getRequiredStringParameter(HttpServletRequest request, String paramName) throws IllegalArgumentException {
        String value = getStringParameter(request, paramName);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Required parameter missing: " + paramName);
        }
        return value;
    }

    /**
     * Gets user ID from session.
     * Returns null if not logged in.
     */
    public static String getUserIdFromSession(HttpServletRequest request) {
        Object userIdObj = request.getSession(false) != null ? 
            request.getSession(false).getAttribute("userid") : null;
        return userIdObj != null ? userIdObj.toString() : null;
    }

    /**
     * Gets context path for URL building.
     */
    public static String getContextPath(HttpServletRequest request) {
        return request.getContextPath();
    }

    private RequestParser() {
        // Utility class - no instantiation
    }
}

