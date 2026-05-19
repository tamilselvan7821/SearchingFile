package org.zoho.searching.presentation.servlet.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.zoho.searching.common.dto.response.ApiResponse;
import org.zoho.searching.presentation.helper.ResponseBuilder;

import java.io.IOException;

/**
 * REFACTORED Logout Servlet
 * 
 * Simple operation but best practices:
 * - Invalidate session
 * - Clear all attributes
 * - Send JSON response for AJAX clients
 * - Add security headers
 */
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        ResponseBuilder.addSecurityHeaders(response);

        try {
            // Invalidate session
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }

            // Send success response
            ApiResponse<?> apiResponse = ApiResponse.success(null, "Logout successful");
            ResponseBuilder.sendJsonSuccess(response, apiResponse);

        } catch (Exception e) {
            getServletContext().log("Logout error", e);
            ResponseBuilder.sendJsonError(
                response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "An error occurred during logout",
                "LOGOUT_ERROR"
            );
        }
    }
}

