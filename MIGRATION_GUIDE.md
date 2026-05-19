# Migration Guide: Using New Separated Services

## Overview
This guide shows how to migrate controllers and other code from using the monolithic `LuceneDb` class to using the new separated service layer.

## Quick Reference

### Ticket Creation (Raise Ticket)

#### Before (Old Code)

```java


public class TicketController {
    public void handleRaiseTicket(String userId, String subject, String description, Collection<Part> parts) {
        LuceneDb db = LuceneDb.getInstance();
        try {
            Long ticketId = db.raiseTicket(userId, subject, description, parts);
            // Handle response
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

#### After (New Code)
```java
import org.zoho.searching.application.service.TicketService;
import org.zoho.searching.application.factory.ServiceFactory;

public class TicketController {
    private final TicketService ticketService;
    
    public TicketController() {
        // Get from service factory
        this.ticketService = ServiceFactory.getTicketService();
    }
    
    public void handleRaiseTicket(String userId, String subject, String description, Collection<Part> parts) {
        try {
            Long ticketId = ticketService.raiseTicket(userId, subject, description, parts);
            // Handle response
        } catch (Exception e) {
            // Database exception properly typed
            throw new ApplicationException("Failed to create ticket", e);
        }
    }
}
```

---

## Usage Patterns

### 1. Search by Ticket ID

#### Before
```java
LuceneDb db = LuceneDb.getInstance();
db.searchByTicketId(ctx, userId, ticketId, printWriter);
```

#### After
```java
LuceneSearchService searchService = ServiceFactory.getLuceneSearchService();
List<TicketSearchResult> results = searchService.searchByTicketId(ticketId, userId);

// Format results for output
for (TicketSearchResult result : results) {
    out.println("<div style='border:1px solid #ccc;padding:10px'>");
    out.println("<b>Ticket ID:</b> " + result.ticketId + "<br>");
    out.println("<b>Subject:</b> " + result.subject + "<br>");
    out.println("<b>Description:</b> " + result.description + "<br>");
    
    if (!result.files.isEmpty()) {
        out.println("<b>Files:</b><ul>");
        for (FileInfo file : result.files) {
            out.println("<li>" + file.getFileName() + "</li>");
        }
        out.println("</ul>");
    }
    out.println("</div>");
}
```

---

### 2. Global Search

#### Before
```java
LuceneDb db = LuceneDb.getInstance();
db.globalSearch(ctx, userId, searchQuery, printWriter);
```

#### After
```java
LuceneSearchService searchService = ServiceFactory.getLuceneSearchService();
List<TicketSearchResult> results = searchService.globalSearch(searchQuery, userId);

// Format results for output
for (TicketSearchResult result : results) {
    // Same rendering as above
}
```

---

### 3. Get File Path

#### Before
```java
LuceneDb db = LuceneDb.getInstance();
String filePath = db.getFilePath(userId, fileId);
```

#### After
```java
TicketRepository ticketRepo = ServiceFactory.getTicketRepository();
String filePath = ticketRepo.getFilePath(userId, fileId);
```

---

### 4. Check Username Availability

#### Before
```java
LuceneDb db = LuceneDb.getInstance();
boolean exists = db.checkUserName(username);
```

#### After
```java
TicketService ticketService = ServiceFactory.getTicketService();
boolean available = ticketService.isUsernameAvailable(username);
```

---

## Service Injection Patterns

### Option 1: Manual Instantiation (Recommended for simplicity)
```java
public class MyController {
    private final TicketService ticketService;
    
    public MyController() {
        this.ticketService = ServiceFactory.getTicketService();
    }
}
```

### Option 2: Constructor Injection
```java
public class MyController {
    private final TicketService ticketService;
    private final LuceneSearchService searchService;
    
    public MyController(TicketService ticketService, LuceneSearchService searchService) {
        this.ticketService = ticketService;
        this.searchService = searchService;
    }
    
    // Usage in servlets
    public void doPost(HttpServletRequest req, HttpServletResponse res) {
        // Use this.ticketService and this.searchService
    }
}
```

### Option 3: Service Locator (via Factory)
```java
public class SearchUtil {
    public static void performSearch() {
        LuceneSearchService service = ServiceFactory.getLuceneSearchService();
        // Use service
    }
}
```

---

## Common Migrations

### File Processing

#### Before
File extraction was internal to `LuceneDb`.

#### After
```java
FileProcessingService fileService = ServiceFactory.getFileProcessingService();

// Extract content from any format
String content = fileService.extractContent(inputStream);

// Or specific formats
String pdfContent = fileService.extractPdfContent(inputStream);
String imageContent = fileService.extractImageContent(inputStream);
String zipContent = fileService.extractZipContent(inputStream);
```

---

## Error Handling

### DatabaseException
All repository and service operations throw `DatabaseException`:

```java
try {
    ticketService.raiseTicket(userId, subject, desc, parts);
} catch (DatabaseException e) {
    log.error("Database error: {}", e.getMessage());
    response.sendError(500, "Failed to create ticket");
} catch (Exception e) {
    log.error("Unexpected error: {}", e.getMessage());
    response.sendError(500, "An error occurred");
}
```

---

## Servlet Examples

### Ticket Creation Servlet

#### Old Implementation
```java
@WebServlet("/api/ticket/create")
@MultipartConfig
public class CreateTicketServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) {
        String userId = (String) req.getSession().getAttribute("userId");
        String subject = req.getParameter("subject");
        String description = req.getParameter("description");
        Collection<Part> parts = req.getParts();
        
        LuceneDb db = LuceneDb.getInstance();
        try {
            Long ticketId = db.raiseTicket(userId, subject, description, parts);
            res.sendRedirect("/dashboard?ticketId=" + ticketId);
        } catch (Exception e) {
            res.sendError(500, "Error: " + e.getMessage());
        }
    }
}
```

#### New Implementation
```java
@WebServlet("/api/ticket/create")
@MultipartConfig
public class CreateTicketServlet extends HttpServlet {
    private TicketService ticketService;
    
    public void init() {
        this.ticketService = ServiceFactory.getTicketService();
    }
    
    protected void doPost(HttpServletRequest req, HttpServletResponse res) {
        try {
            String userId = (String) req.getSession().getAttribute("userId");
            String subject = req.getParameter("subject");
            String description = req.getParameter("description");
            Collection<Part> parts = req.getParts();
            
            Long ticketId = ticketService.raiseTicket(userId, subject, description, parts);
            res.sendRedirect("/dashboard?ticketId=" + ticketId);
        } catch (DatabaseException e) {
            log.error("Database error creating ticket", e);
            res.sendError(500, "Failed to create ticket");
        } catch (Exception e) {
            log.error("Error creating ticket", e);
            res.sendError(500, "An error occurred");
        }
    }
}
```

---

### Search Servlet

#### New Implementation
```java
@WebServlet("/api/search")
public class SearchServlet extends HttpServlet {
    private LuceneSearchService searchService;
    
    public void init() {
        this.searchService = ServiceFactory.getLuceneSearchService();
    }
    
    protected void doGet(HttpServletRequest req, HttpServletResponse res) {
        try {
            String userId = (String) req.getSession().getAttribute("userId");
            String query = req.getParameter("q");
            String ticketId = req.getParameter("ticketId");
            
            res.setContentType("application/json");
            List<TicketSearchResult> results;
            
            if (ticketId != null && !ticketId.isEmpty()) {
                results = searchService.searchByTicketId(ticketId, userId);
            } else {
                results = searchService.globalSearch(query, userId);
            }
            
            // Convert to JSON and send
            JsonUtils.toJson(results, res.getWriter());
        } catch (DatabaseException e) {
            res.setStatus(500);
            res.getWriter().write("{\"error\": \"Search failed\"}");
        }
    }
}
```

---

## Testing

### Unit Testing Services

```java
@Test
public class TicketServiceTest {
    private TicketService ticketService;
    private TicketRepository mockRepository;
    private FileProcessingService mockFileProcessor;
    
    @Before
    public void setup() {
        mockRepository = mock(TicketRepository.class);
        mockFileProcessor = mock(FileProcessingService.class);
        ticketService = new TicketServiceImpl(mockRepository, mockFileProcessor);
    }
    
    @Test
    public void testRaiseTicketSuccess() throws Exception {
        when(mockRepository.createTicket("user1", "Subject", "Desc"))
            .thenReturn(123L);
        when(mockFileProcessor.extractContent(any()))
            .thenReturn("File content");
        
        Long ticketId = ticketService.raiseTicket("user1", "Subject", "Desc", Collections.emptyList());
        
        assertEquals(123L, ticketId.longValue());
        verify(mockRepository).createTicket("user1", "Subject", "Desc");
    }
}
```

---

## Configuration

### Database Connection
Still managed by `DBUtil.getConnection()` from the existing infrastructure.

### File Paths
Configure in service implementations:
- `UPLOAD_DIR` - Base directory for file uploads
- `LUCENE_INDEX_PATH` - Lucene index location

### Tesseract (OCR)
Configured in `FileProcessingServiceImpl`:
```java
tesseract.setDatapath("/usr/share/tesseract-ocr/4.00/tessdata");
tesseract.setLanguage("eng");
```

---

## Deprecation Timeline

### Current Status (Phase 1)
- ✅ New services available
- ✅ ServiceFactory updated
- ⏳ `LuceneDb` still available for backward compatibility

### Recommended (Phase 2)
- Migrate controllers to use ServiceFactory
- Add test coverage for new services
- Document all changes

### Future (Phase 3)
- Deprecate `LuceneDb` class
- Remove direct database access from controllers
- Consider Spring Boot integration

---

## FAQ

**Q: Can I still use `LuceneDb`?**
A: Not recommended. Use services from `ServiceFactory` instead.

**Q: Do I need to update all controllers at once?**
A: No, you can migrate incrementally. Both old and new approaches can coexist during migration.

**Q: What if I need custom file processing?**
A: Extend `FileProcessingService` or implement your own in the same structure.

**Q: How do I handle transactions?**
A: Services handle individual operations. For multi-step transactions, add business logic to the service layer.

**Q: Can I use dependency injection frameworks?**
A: Yes! Replace `ServiceFactory` with Spring, Guice, or similar.

