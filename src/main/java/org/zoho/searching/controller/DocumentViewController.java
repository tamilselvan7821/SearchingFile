package org.zoho.searching.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.zoho.searching.application.factory.ServiceFactory;
import org.zoho.searching.application.service.FileRetrievalService;
import org.zoho.searching.common.exception.DatabaseException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DocumentViewController extends HttpServlet {

    private FileRetrievalService fileRetrievalService;

    @Override
    public void init() throws ServletException {
        super.init();
        fileRetrievalService = ServiceFactory.getFileRetrievalService();
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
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

            // Get file ID from request
            String fileId = request.getParameter("id");
            if (fileId == null || fileId.isEmpty()) {
                response.getWriter().println("File ID is required");
                return;
            }

            // Get file path through service (permission check is included)
            try {
                String path = fileRetrievalService.getFilePath(userId, fileId);

                if (path == null || path.isEmpty()) {
                    response.getWriter().println("File not found");
                    return;
                }

                // Stream file with appropriate MIME type
                File file = new File(path);
                if (!file.exists()) {
                    response.getWriter().println("File no longer exists");
                    return;
                }

                String mimeType = Files.probeContentType(file.toPath());
                if (mimeType == null) {
                    mimeType = "application/octet-stream";
                }

                response.setContentType(mimeType);
                response.setHeader("Content-Disposition", "inline; filename=\"" + file.getName() + "\"");
                Files.copy(Path.of(path), response.getOutputStream());

            } catch (DatabaseException e) {
                response.setStatus(403);
                response.getWriter().println("Access denied: " + e.getMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Document view failed");
        }
    }
}
