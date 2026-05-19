package org.zoho.searching.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.zoho.searching.application.factory.ServiceFactory;
import org.zoho.searching.application.service.AuthenticationService;
import org.zoho.searching.common.dto.request.LoginRequest;
import org.zoho.searching.common.dto.response.LoginResponse;
import org.zoho.searching.common.exception.AuthenticationException;
import org.zoho.searching.common.model.User;

import java.io.IOException;

public class LoginServletController extends HttpServlet {

    private AuthenticationService authenticationService;

    @Override
    public void init() throws ServletException {
        super.init();
        authenticationService = ServiceFactory.getAuthenticationService();
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        try {
            // Extract credentials from request
            String username = request.getParameter("userName");
            String password = request.getParameter("password");

            // Perform authentication through service layer
            LoginRequest loginRequest = new LoginRequest(username, password);
            LoginResponse loginResponse = authenticationService.authenticate(loginRequest);

            // Get full user details for additional attributes
            User user = authenticationService.getUserById(loginResponse.getUserId());

            // Create session and set attributes
            HttpSession session = request.getSession(true);
            session.setAttribute("userid", loginResponse.getUserId());
            session.setAttribute("userName", loginResponse.getUserName());
            session.setAttribute("mail", loginResponse.getUserEmail());

            // Redirect based on user role and first login status
            if (user.isFirstTimeLogin()) {
                response.sendRedirect("updateDashboard.jsp");
            } else if ("user".equals(loginResponse.getUserRole())) {
                response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
            } else if ("admin".equals(loginResponse.getUserRole())) {
                session.setAttribute("adminName", loginResponse.getUserName());
                response.sendRedirect(request.getContextPath() + "/admin.jsp");
            }

        } catch (AuthenticationException e) {
            // Handle authentication failures with appropriate error messages
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("index.jsp").forward(request, response);
        } catch (Exception e) {
            // Handle unexpected errors
            e.printStackTrace();
            request.setAttribute("error", "An unexpected error occurred. Please try again.");
            request.getRequestDispatcher("index.jsp").forward(request, response);
        }
    }
}