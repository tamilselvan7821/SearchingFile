package org.zoho.searching.presentation.servlet.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.zoho.searching.application.factory.ServiceFactory;
import org.zoho.searching.application.service.AuthenticationService;
import org.zoho.searching.common.dto.request.LoginRequest;
import org.zoho.searching.common.dto.response.ApiResponse;
import org.zoho.searching.common.dto.response.LoginResponse;
import org.zoho.searching.common.exception.AuthenticationException;
import org.zoho.searching.common.validation.LoginRequestValidator;
import org.zoho.searching.common.validation.ValidationResult;
import org.zoho.searching.config.Constants;
import org.zoho.searching.presentation.helper.RequestParser;
import org.zoho.searching.presentation.helper.ResponseBuilder;

import java.io.IOException;

/**
 * REFACTORED Login Servlet - Enterprise Version
 * 
 * Demonstrates proper layer separation:
 * - Servlet: Parse HTTP request, validate DTO, call service
 * - Service: Business logic (validation, authentication)
 * - Repository: Database operations
 * 
 * New architecture:
 * - ✅ No database code here
 * - ✅ No business logic here
 * - ✅ No exception swallowing
 * - ✅ Easy to test (can mock service)
 * - ✅ Clear error handling
 * - ✅ Consistent response format
 */
public class LoginServlet extends HttpServlet {

    private AuthenticationService authenticationService;

    @Override
    public void init() throws ServletException {
        // Get service from factory (lazy initialization)
        this.authenticationService = ServiceFactory.getAuthenticationService();
        super.init();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        ResponseBuilder.addSecurityHeaders(response);

        try {
            // 1. PARSE: Extract request parameters
            LoginRequest loginRequest = new LoginRequest(
                RequestParser.getStringParameter(request, "username"),
                RequestParser.getStringParameter(request, "password")
            );

            // 2. VALIDATE: Check input format/constraints
            ValidationResult validationResult = LoginRequestValidator.validate(loginRequest);
            if (!validationResult.isValid()) {
                ResponseBuilder.sendJsonError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Validation failed: " + validationResult.getAllErrors().get(0),
                    Constants.ERROR_VALIDATION_FAILED
                );
                return;
            }

            // 3. AUTHENTICATE: Call service layer
            LoginResponse loginResponse = authenticationService.authenticate(loginRequest);

            // 4. SESSION: Create session and store user ID
            HttpSession session = request.getSession(true);
            session.setAttribute(Constants.SESSION_ATTR_USER_ID, loginResponse.getUserId());
            session.setAttribute(Constants.SESSION_ATTR_USER_NAME, loginResponse.getUserName());
            session.setAttribute(Constants.SESSION_ATTR_USER_EMAIL, loginResponse.getUserEmail());

            // 5. RESPONSE: Send success response
            ApiResponse<LoginResponse> apiResponse = ApiResponse.success(
                loginResponse,
                "Login successful"
            );
            ResponseBuilder.sendJsonSuccess(response, apiResponse);

        } catch (AuthenticationException e) {
            // Authentication-specific error (invalid credentials, account locked, etc)
            ResponseBuilder.sendJsonError(
                response,
                HttpServletResponse.SC_UNAUTHORIZED,
                e.getMessage(),
                e.getErrorCode()
            );
        } catch (Exception e) {
            // Unexpected error
            getServletContext().log("Login error", e);
            ResponseBuilder.sendJsonError(
                response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "An error occurred during login",
                Constants.ERROR_INTERNAL_SERVER
            );
        }
    }
}

