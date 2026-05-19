package org.zoho.searching.controller;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.zoho.searching.application.factory.ServiceFactory;
import org.zoho.searching.application.service.LuceneSearchService;
import org.zoho.searching.common.exception.DatabaseException;
import org.zoho.searching.dto.TicketSearchResult;
import org.zoho.searching.dto.FileView;
import org.zoho.searching.infrastructure.repository.TicketRepository;

import java.io.IOException;
import java.util.List;

public class SearchController extends HttpServlet {

    private LuceneSearchService luceneSearchService;

    @Override
    public void init() {
        luceneSearchService = ServiceFactory.getLuceneSearchService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");

        // Validate session
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userid") == null) {
            response.setStatus(401);
            response.getWriter().println("{\"error\":\"Unauthorized\"}");
            return;
        }

        String userId = (String) session.getAttribute("userid");
        String type = request.getParameter("type");
        String value = request.getParameter("value");

        // Validate input parameters
        if (type == null || type.isEmpty() || value == null || value.isEmpty()) {
            response.getWriter().println("{\"error\":\"Invalid search parameters\"}");
            return;
        }

        try {
            List<TicketSearchResult> results = null;

            // Perform search based on type
            if ("ticketId".equals(type)) {
                results = luceneSearchService.searchByTicketId(value, userId);
            } else if ("any".equals(type)) {
                results = luceneSearchService.globalSearch(value, userId);
            } else {
                response.getWriter().println("{\"error\":\"Invalid search type\"}");
                return;
            }

            // Build JSON results including clickable file links
            StringBuilder sb = new StringBuilder();
            sb.append('{');
            sb.append("\"success\":true,");
            sb.append("\"count\":").append(results == null ? 0 : results.size()).append(',');
            sb.append("\"results\":");
            sb.append('[');

            TicketRepository ticketRepo = ServiceFactory.getTicketRepository();
            boolean firstTicket = true;
            if (results != null) {
                for (TicketSearchResult tr : results) {
                    if (!firstTicket) sb.append(',');
                    firstTicket = false;

                    sb.append('{');
                    sb.append("\"ticketId\":\"").append(escapeJson(tr.ticketId)).append("\",");
                    sb.append("\"subject\":\"").append(escapeJson(tr.subject)).append("\",");
                    sb.append("\"description\":\"").append(escapeJson(tr.description)).append("\",");

                    // Files: replace filePath from index with actual file ids and view/download URLs
                    sb.append("\"files\":[");
                    boolean firstFile = true;
                    try {
                        List<FileView> fileViews = ticketRepo.getFilesByTicket((String) session.getAttribute("userid"), tr.ticketId);
                        if (fileViews != null) {
                            for (FileView fv : fileViews) {
                                if (!firstFile) sb.append(',');
                                firstFile = false;
                                sb.append('{');
                                sb.append("\"fileId\":").append(fv.getFileId()).append(',');
                                sb.append("\"fileName\":\"").append(escapeJson(fv.getFileName())).append("\",");
                                String ctx = request.getContextPath();
                                sb.append("\"viewUrl\":\"").append(escapeJson(ctx + "/file/view?id=" + fv.getFileId())).append("\",");
                                sb.append("\"downloadUrl\":\"").append(escapeJson(ctx + "/file/download?id=" + fv.getFileId())).append("\"");
                                sb.append('}');
                            }
                        }
                    } catch (Exception e) {
                        // If repository fails, return empty files list for that ticket
                    }
                    sb.append(']');

                    sb.append('}');
                }
            }

            sb.append(']');
            sb.append('}');

            response.getWriter().println(sb.toString());

        } catch (DatabaseException e) {
            response.getWriter().println("{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            response.getWriter().println("{\"error\":\"An error occurred during search\"}");
        }
    }

    private String escapeJson(String in) {
        if (in == null) return "";
        return in.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}

