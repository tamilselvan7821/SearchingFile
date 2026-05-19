package org.zoho.searching.application.service.impl;

import org.zoho.searching.application.service.LuceneSearchService;
import org.zoho.searching.dto.TicketSearchResult;
import org.zoho.searching.common.exception.DatabaseException;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.Term;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import java.nio.file.Paths;
import java.util.*;

/**
 * Implementation of LuceneSearchService.
 * Performs full-text search operations using Lucene index.
 */
public class LuceneSearchServiceImpl implements LuceneSearchService {

    private static final String LUCENE_INDEX_PATH = "/home/tamilselvan/tamil/balasan/searchingfile/data/lucene_index";

    @Override
    public List<TicketSearchResult> searchByTicketId(String ticketId, String userId) throws DatabaseException {
        if (ticketId == null || ticketId.isEmpty()) {
            throw new IllegalArgumentException("ticketId cannot be null or empty");
        }
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("userId cannot be null or empty");
        }

        List<TicketSearchResult> results = new ArrayList<>();

        try (Directory dir = FSDirectory.open(Paths.get(LUCENE_INDEX_PATH));
             DirectoryReader reader = DirectoryReader.open(dir)) {

            IndexSearcher searcher = new IndexSearcher(reader);

            // Build query: must match both ticketId AND userId
            Query ticketQuery = new TermQuery(new Term("ticketId", ticketId));
            Query userQuery = new TermQuery(new Term("userId", userId));
            BooleanQuery query = new BooleanQuery.Builder()
                .add(ticketQuery, BooleanClause.Occur.MUST)
                .add(userQuery, BooleanClause.Occur.MUST)
                .build();

            TopDocs topDocs = searcher.search(query, 100);

            if (topDocs.totalHits.value == 0) {
                return results;
            }

            // Aggregate results by ticket
            Map<String, TicketSearchResult> resultMap = new LinkedHashMap<>();
            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                Document doc = searcher.doc(scoreDoc.doc);

                String docTicketId = doc.get("ticketId");
                String subject = doc.get("subject");
                String description = doc.get("description");
                String fileName = doc.get("fileName");
                String filePath = doc.get("filePath");

                TicketSearchResult result = resultMap.computeIfAbsent(docTicketId,
                    k -> new TicketSearchResult(docTicketId, subject, description));

                if (fileName != null) {
                    result.addFile(fileName, filePath);
                }
            }

            results.addAll(resultMap.values());

        } catch (Exception e) {
            throw new DatabaseException("Failed to search by ticket ID: " + e.getMessage(), e);
        }

        return results;
    }

    @Override
    public List<TicketSearchResult> globalSearch(String query, String userId) throws DatabaseException {
        if (query == null || query.isEmpty()) {
            throw new IllegalArgumentException("query cannot be null or empty");
        }
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("userId cannot be null or empty");
        }

        List<TicketSearchResult> results = new ArrayList<>();

        try (Directory dir = FSDirectory.open(Paths.get(LUCENE_INDEX_PATH));
             DirectoryReader reader = DirectoryReader.open(dir)) {

            IndexSearcher searcher = new IndexSearcher(reader);

            // Build multi-field query
            String[] fields = {
                "subject",
                "description",
                "fileName",
                "content"
            };

            MultiFieldQueryParser parser = new MultiFieldQueryParser(fields, new StandardAnalyzer());
            Query textQuery = parser.parse(query);

            // Add user filter
            Query userQuery = new TermQuery(new Term("userId", userId));
            BooleanQuery finalQuery = new BooleanQuery.Builder()
                .add(textQuery, BooleanClause.Occur.MUST)
                .add(userQuery, BooleanClause.Occur.MUST)
                .build();

            TopDocs topDocs = searcher.search(finalQuery, 100);

            if (topDocs.totalHits.value == 0) {
                return results;
            }

            // Aggregate by ticket
            Map<String, TicketSearchResult> resultMap = new LinkedHashMap<>();
            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                Document doc = searcher.doc(scoreDoc.doc);

                String ticketId = doc.get("ticketId");
                String subject = doc.get("subject");
                String description = doc.get("description");
                String fileName = doc.get("fileName");
                String filePath = doc.get("filePath");

                TicketSearchResult result = resultMap.computeIfAbsent(ticketId,
                    k -> new TicketSearchResult(ticketId, subject, description));

                if (fileName != null) {
                    result.addFile(fileName, filePath);
                }
            }

            results.addAll(resultMap.values());

        } catch (Exception e) {
            throw new DatabaseException("Failed to perform global search: " + e.getMessage(), e);
        }

        return results;
    }

    @Override
    public void rebuildIndex() throws DatabaseException {
        // TODO: Implement index rebuild
        // This should:
        // 1. Clear existing index
        // 2. Query all tickets from database
        // 3. Extract content from files
        // 4. Rebuild complete index
        throw new UnsupportedOperationException("Index rebuild not yet implemented");
    }
}

