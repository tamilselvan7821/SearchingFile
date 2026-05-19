package org.zoho.searching.dto;

import java.util.ArrayList;
import java.util.List;

public class TicketSearchResult {
    public String ticketId;
    public String subject;
    public String description;
    public List<FileInfo> files = new ArrayList<>();

    public TicketSearchResult(String ticketId, String subject, String description) {
        this.ticketId = ticketId;
        this.subject = subject;
        this.description = description;
    }

    public void addFile(String fileName, String filePath) {
        files.add(new FileInfo(fileName, filePath));
    }
}
