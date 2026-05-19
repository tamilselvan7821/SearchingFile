package org.zoho.searching.application.service.impl;

import jakarta.servlet.http.Part;
import org.zoho.searching.application.service.FileProcessingService;
import org.zoho.searching.application.service.TicketService;
import org.zoho.searching.infrastructure.repository.TicketRepository;
import org.zoho.searching.common.exception.DatabaseException;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

/**
 * Implementation of TicketService.
 * Coordinates ticket creation with file processing and Lucene indexing.
 */
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final FileProcessingService fileProcessingService;
    private static final String UPLOAD_DIR = "/home/tamilselvan/tamil/balasan/searchingfile/uploads";
    private static final String LUCENE_INDEX_PATH = "/home/tamilselvan/tamil/balasan/searchingfile/data/lucene_index";

    public TicketServiceImpl(TicketRepository ticketRepository, FileProcessingService fileProcessingService) {
        if (ticketRepository == null) {
            throw new IllegalArgumentException("TicketRepository cannot be null");
        }
        if (fileProcessingService == null) {
            throw new IllegalArgumentException("FileProcessingService cannot be null");
        }
        this.ticketRepository = ticketRepository;
        this.fileProcessingService = fileProcessingService;
    }

    @Override
    public Long raiseTicket(String userId, String subject, String description, Collection<Part> parts) throws Exception {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("userId cannot be null or empty");
        }
        if (subject == null || subject.isEmpty()) {
            throw new IllegalArgumentException("subject cannot be null or empty");
        }

        // Ensure upload directory exists
        File mainDir = new File(UPLOAD_DIR);
        if (!mainDir.exists() && !mainDir.mkdirs()) {
            throw new IOException("Failed to create upload directory");
        }

        // 1. Create ticket in database and get ticket ID
        Long ticketId = ticketRepository.createTicket(userId, subject, description);

        // 2. Create folder path for this ticket
        LocalDate today = LocalDate.now();
        String ticketFolderPath = Paths.get(UPLOAD_DIR,
            String.valueOf(today.getYear()),
            String.format("%02d", today.getMonthValue()),
            userId,
            String.valueOf(ticketId)
        ).toString();

        File ticketDir = new File(ticketFolderPath);
        if (!ticketDir.exists() && !ticketDir.mkdirs()) {
            throw new IOException("Failed to create ticket folder: " + ticketFolderPath);
        }

        // 3. Open Lucene IndexWriter
        Directory directory = FSDirectory.open(Paths.get(LUCENE_INDEX_PATH));
        IndexWriterConfig config = new IndexWriterConfig(new StandardAnalyzer());
        try (IndexWriter writer = new IndexWriter(directory, config)) {
            // 4. Process each uploaded file
            for (Part part : parts) {
                if (part.getSize() == 0) {
                    continue;
                }

                if ("files".equals(part.getName())) {
                    processUploadedFile(part, userId, ticketId, ticketFolderPath,
                                      subject, description, writer);
                } else {
                    // Index non-file data (description/subject without file)
                    indexTicketMetadata(ticketId, userId, subject, description, writer);
                }
            }
            writer.commit();
        }

        return ticketId;
    }

    /**
     * Process a single uploaded file: store it and index it.
     */
    private void processUploadedFile(Part part, String userId, Long ticketId,
                                    String ticketFolderPath, String subject,
                                    String description, IndexWriter writer) throws Exception {
        String originalFileName = part.getSubmittedFileName();
        if (originalFileName == null || originalFileName.isEmpty()) {
            return;
        }

        // Generate unique stored filename
        String storedFileName = UUID.randomUUID() + "_" + originalFileName;
        String fullFilePath = Paths.get(ticketFolderPath, storedFileName).toString();

        // 1. Save file to filesystem
        part.write(fullFilePath);

        // 2. Store file metadata in database
        ticketRepository.storeFileMetadata(ticketId, userId, originalFileName, storedFileName,
                                          fullFilePath, part.getContentType(), part.getSize());

        // 3. Extract file content
        String fileContent = fileProcessingService.extractContent(part.getInputStream());

        // 4. Index in Lucene
        Document doc = new Document();
        doc.add(new StringField("ticketId", String.valueOf(ticketId), Field.Store.YES));
        doc.add(new StringField("userId", userId, Field.Store.YES));
        doc.add(new TextField("fileName", originalFileName, Field.Store.YES));
        doc.add(new StoredField("filePath", fullFilePath));
        doc.add(new TextField("subject", subject, Field.Store.YES));
        doc.add(new TextField("description", description, Field.Store.YES));
        doc.add(new TextField("content", fileContent, Field.Store.YES));
        writer.addDocument(doc);
    }

    /**
     * Index ticket metadata when no files are attached.
     */
    private void indexTicketMetadata(Long ticketId, String userId, String subject,
                                    String description, IndexWriter writer) throws IOException {
        Document doc = new Document();
        doc.add(new StringField("ticketId", String.valueOf(ticketId), Field.Store.YES));
        doc.add(new StringField("userId", userId, Field.Store.YES));
        doc.add(new TextField("subject", subject, Field.Store.YES));
        doc.add(new TextField("description", description, Field.Store.YES));
        writer.addDocument(doc);
    }

    @Override
    public boolean isUsernameAvailable(String username) throws DatabaseException {
        if (username == null || username.isEmpty()) {
            return false;
        }
        // If username exists in database, it's NOT available
        return !ticketRepository.usernameExists(username);
    }
}

