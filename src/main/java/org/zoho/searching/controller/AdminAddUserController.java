package org.zoho.searching.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.zoho.searching.application.factory.ServiceFactory;
import org.zoho.searching.application.service.UserManagementService;
import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.common.model.User;

import java.io.BufferedReader;
import java.io.IOException;

public class AdminAddUserController extends HttpServlet {

    private UserManagementService userManagementService;

    @Override
    public void init() throws ServletException {
        super.init();
        userManagementService = ServiceFactory.getUserManagementService();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        response.setContentType("text/plain; charset=UTF-8");
        try {
            // Parse JSON request body
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            String json = sb.toString();

            // Deserialize to User object
            ObjectMapper mapper = new ObjectMapper();
            User user = mapper.readValue(json, User.class);

            // Validate required fields
            if (user.getUsername() == null || user.getUsername().isEmpty()) {
                response.getWriter().println("Username is required");
                return;
            }
            if (user.getPasswordHash() == null || user.getPasswordHash().isEmpty()) {
                response.getWriter().println("Password is required");
                return;
            }

            // Register user through service layer
            String userId = userManagementService.registerUser(user);
            response.getWriter().println("Successfully user added. User ID: " + userId);

        } catch (DatabaseException e) {
            // Handle business logic exceptions
            if ("USERNAME_EXISTS".equals(e.getErrorCode())) {
                response.getWriter().println("Username already registered...");
            } else {
                response.getWriter().println("Registration failed: " + e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            // Handle validation errors
            response.getWriter().println("Invalid input: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Server error occurred");
        }
    }

}
