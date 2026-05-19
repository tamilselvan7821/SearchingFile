package org.zoho.searching.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.zoho.searching.application.factory.ServiceFactory;
import org.zoho.searching.application.service.UserManagementService;
import org.zoho.searching.application.service.PasswordService;
import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.common.model.User;

import java.io.IOException;

public class UpdatePasswordController extends HttpServlet {

    private UserManagementService userManagementService;
    private PasswordService passwordService;

    @Override
    public void init() throws ServletException {
        super.init();
        userManagementService = ServiceFactory.getUserManagementService();
        passwordService = ServiceFactory.getPasswordService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Get password inputs
            String currentPassword = request.getParameter("currentPwd");
            String newPassword = request.getParameter("newPwd");
            String confirmPassword = request.getParameter("confirmPwd");

            // Validate inputs
            if (currentPassword == null || currentPassword.isEmpty() ||
                newPassword == null || newPassword.isEmpty() ||
                confirmPassword == null || confirmPassword.isEmpty()) {
                request.setAttribute("error", "All password fields are required");
                request.getRequestDispatcher("updateDashboard.jsp").forward(request, response);
                return;
            }

            // Check if new passwords match
            if (!newPassword.equals(confirmPassword)) {
                request.setAttribute("error", "New password and confirm password do not match");
                request.getRequestDispatcher("updateDashboard.jsp").forward(request, response);
                return;
            }

            // Validate password strength
            if (!passwordService.isPasswordStrong(newPassword)) {
                request.setAttribute("error", "Password must be at least 8 characters with uppercase, lowercase, digit, and special character");
                request.getRequestDispatcher("updateDashboard.jsp").forward(request, response);
                return;
            }

            // Get user from session
            HttpSession session = request.getSession(false);
            if (session == null) {
                request.getRequestDispatcher("index.jsp").forward(request, response);
                return;
            }

            String userId = (String) session.getAttribute("userid");
            if (userId == null) {
                request.getRequestDispatcher("index.jsp").forward(request, response);
                return;
            }

            // Get user and verify current password
            User user = userManagementService.getUserById(userId);
            if (!passwordService.verifyPassword(currentPassword, user.getPasswordHash())) {
                request.setAttribute("error", "Current password is incorrect");
                request.getRequestDispatcher("updateDashboard.jsp").forward(request, response);
                return;
            }

            // Update password through service
            String hashedPassword = passwordService.hashPassword(newPassword);
            userManagementService.updatePassword(userId, hashedPassword);

            // Mark first login complete if this is the first password update
            if (user.isFirstTimeLogin()) {
                userManagementService.markFirstLoginComplete(userId);
            }

            // Invalidate session and redirect to login
            session.invalidate();
            response.sendRedirect("index.jsp");

        } catch (DatabaseException e) {
            e.printStackTrace();
            request.setAttribute("error", "Database error: " + e.getMessage());
            request.getRequestDispatcher("updateDashboard.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Server error occurred");
        }
    }
}
