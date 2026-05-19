package org.zoho.searching.controller;

import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;
import org.zoho.searching.application.factory.ServiceFactory;
import org.zoho.searching.application.service.TicketService;
import org.zoho.searching.common.exception.DatabaseException;

import java.io.IOException;
import java.util.Collection;
import java.util.logging.Logger;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 10,
        maxRequestSize = 1024 * 1024 * 50
)
public class UserViewController extends HttpServlet {

    private static final Logger logger = Logger.getLogger(UserViewController.class.getName());
    private TicketService ticketService;

    @Override
    public void init() {
        ticketService = ServiceFactory.getTicketService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/plain");

        try {
            // Validate session
            HttpSession session = request.getSession(false);
            if (session == null) {
                response.setStatus(401);
                response.getWriter().println("Unauthorized");
                return;
            }

            String userId = (String) session.getAttribute("userid");
            if (userId == null) {
                response.setStatus(401);
                response.getWriter().println("Unauthorized");
                return;
            }

            // Get form fields
            String subject = request.getParameter("subject");
            String description = request.getParameter("description");

            // Validate subject
            if (subject == null || subject.isEmpty()) {
                response.getWriter().println("Subject is required");
                return;
            }

            // Get uploaded files
            Collection<Part> parts = request.getParts();

            // Raise ticket through service layer
            try {
                Long ticketId = ticketService.raiseTicket(userId, subject, description, parts);

                if (ticketId == 0 || ticketId == null) {
                    response.getWriter().println("Ticket submission failed");
                    return;
                }

                response.getWriter().println("Ticket submitted successfully. Ticket Id: " + ticketId);

            } catch (DatabaseException e) {
                response.getWriter().println("Ticket submission failed: " + e.getMessage());
            }

        } catch (Exception e) {
            logger.severe("Error uploading ticket: " + e.getMessage());
            response.setStatus(500);
            response.getWriter().println("Upload failed: " + e.getMessage());
        }
    }
}
