package org.zoho.searching.application.factory;

import org.zoho.searching.application.service.*;
import org.zoho.searching.application.service.impl.*;
import org.zoho.searching.infrastructure.repository.*;
import org.zoho.searching.infrastructure.repository.impl.*;

/**
 * Service factory for dependency injection.
 * Singleton pattern - creates services once and reuses them.
 * 
 * Alternative to servlet context listeners:
 * - Centralized service instantiation
 * - Easy to swap implementations (e.g., for testing)
 * - Control over service lifecycle
 * 
 * In production, consider using a real DI framework.
 */
public class ServiceFactory {

    private static AuthenticationService authenticationService;
    private static SearchService searchService;
    private static UserRepository userRepository;
    private static TicketRepository ticketRepository;
    private static FileProcessingService fileProcessingService;
    private static TicketService ticketService;
    private static LuceneSearchService luceneSearchService;
    private static PasswordService passwordService;
    private static UserManagementService userManagementService;
    private static FileRetrievalService fileRetrievalService;

    static {
        // Initialize repositories (singleton)
        userRepository = new UserRepositoryImpl();
        ticketRepository = new TicketRepositoryImpl();

        // Initialize basic services with repositories (dependency injection)
        passwordService = new PasswordServiceImpl();
        authenticationService = new AuthenticationServiceImpl(userRepository);
        userManagementService = new UserManagementServiceImpl(userRepository, passwordService);
        fileRetrievalService = new FileRetrievalServiceImpl(ticketRepository);
        fileProcessingService = new FileProcessingServiceImpl();
        ticketService = new TicketServiceImpl(ticketRepository, fileProcessingService);
        luceneSearchService = new LuceneSearchServiceImpl();
        // searchService = new SearchServiceImpl(new SearchRepositoryImpl());
    }

    /**
     * Gets or creates AuthenticationService.
     * Thread-safe singleton pattern.
     */
    public static synchronized AuthenticationService getAuthenticationService() {
        if (authenticationService == null) {
            userRepository = new UserRepositoryImpl();
            authenticationService = new AuthenticationServiceImpl(userRepository);
        }
        return authenticationService;
    }

    /**
     * Gets or creates SearchService.
     */
    public static synchronized SearchService getSearchService() {
        if (searchService == null) {
            // searchService = new SearchServiceImpl(new SearchRepositoryImpl());
        }
        return searchService;
    }

    /**
     * Gets or creates UserRepository.
     * Useful if you need direct repository access (not recommended for business logic).
     */
    public static synchronized UserRepository getUserRepository() {
        if (userRepository == null) {
            userRepository = new UserRepositoryImpl();
        }
        return userRepository;
    }

    /**
     * Gets or creates TicketRepository.
     * Provides access to ticket and file metadata persistence.
     */
    public static synchronized TicketRepository getTicketRepository() {
        if (ticketRepository == null) {
            ticketRepository = new TicketRepositoryImpl();
        }
        return ticketRepository;
    }

    /**
     * Gets or creates FileProcessingService.
     * Handles file extraction and content reading for multiple formats.
     */
    public static synchronized FileProcessingService getFileProcessingService() {
        if (fileProcessingService == null) {
            fileProcessingService = new FileProcessingServiceImpl();
        }
        return fileProcessingService;
    }

    /**
     * Gets or creates TicketService.
     * Orchestrates ticket creation with file uploads and indexing.
     */
    public static synchronized TicketService getTicketService() {
        if (ticketService == null) {
            TicketRepository repo = getTicketRepository();
            FileProcessingService fpService = getFileProcessingService();
            ticketService = new TicketServiceImpl(repo, fpService);
        }
        return ticketService;
    }

    /**
     * Gets or creates LuceneSearchService.
     * Provides full-text search capabilities across indexed documents.
     */
    public static synchronized LuceneSearchService getLuceneSearchService() {
        if (luceneSearchService == null) {
            luceneSearchService = new LuceneSearchServiceImpl();
        }
        return luceneSearchService;
    }

    /**
     * Gets or creates PasswordService.
     * Handles password hashing, verification, and strength validation.
     */
    public static synchronized PasswordService getPasswordService() {
        if (passwordService == null) {
            passwordService = new PasswordServiceImpl();
        }
        return passwordService;
    }

    /**
     * Gets or creates UserManagementService.
     * Handles user registration and profile management.
     */
    public static synchronized UserManagementService getUserManagementService() {
        if (userManagementService == null) {
            userManagementService = new UserManagementServiceImpl(
                    getUserRepository(),
                    getPasswordService()
            );
        }
        return userManagementService;
    }

    /**
     * Gets or creates FileRetrievalService.
     * Handles file path resolution with permission checking.
     */
    public static synchronized FileRetrievalService getFileRetrievalService() {
        if (fileRetrievalService == null) {
            fileRetrievalService = new FileRetrievalServiceImpl(getTicketRepository());
        }
        return fileRetrievalService;
    }

    private ServiceFactory() {
        // Utility class - no instantiation
    }
}

