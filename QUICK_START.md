# 🚀 Quick Start Guide - Refactored Architecture

## 5-Minute Overview

Your monolithic `db.LuceneDb` class has been refactored into a clean **3-layer architecture** with separate concerns.

**NEW FILES CREATED:**
- 4 Service interfaces + 4 implementations
- 1 Repository interface + 1 implementation  
- 5 Documentation files
- 1 Updated factory

**STATUS:** ✅ Compiled successfully, ready to use

---

## The Change at a Glance

### OLD CODE
```java
LuceneDb db = LuceneDb.getInstance();
db.raiseTicket(userId, subject, desc, parts);      // 569-line monolith
db.searchByTicketId(ctx, userId, ticketId, out);   // Everything mixed
db.getFilePath(userId, fileId);
```

### NEW CODE
```java
// Get services from factory
TicketService ticketService = ServiceFactory.getTicketService();
LuceneSearchService searchService = ServiceFactory.getLuceneSearchService();
TicketRepository repo = ServiceFactory.getTicketRepository();

// Use focused services
Long ticketId = ticketService.raiseTicket(userId, subject, desc, parts);
List<TicketSearchResult> results = searchService.searchByTicketId(ticketId, userId);
String path = repo.getFilePath(userId, fileId);
```

---

## New Architecture

```
┌─────────────────────────────────┐
│  Your Servlets/Controllers      │
│  (HTTP Layer)                   │
└──────────────┬──────────────────┘
               │ (use ServiceFactory)
               ↓
┌─────────────────────────────────┐
│  Business Logic Services        │
│  - TicketService                │
│  - FileProcessingService        │
│  - LuceneSearchService          │
│  (Application Layer)            │
└──────────────┬──────────────────┘
               │ (use)
               ↓
┌─────────────────────────────────┐
│  Data Access Repositories       │
│  - TicketRepository             │
│  - UserRepository (existing)    │
│  (Infrastructure Layer)         │
└──────────────┬──────────────────┘
               │ (use)
               ↓
┌─────────────────────────────────┐
│  Database & File Storage        │
│  - MySQL                        │
│  - Filesystem                   │
│  - Lucene Index                 │
└───��─────────────────────────────┘
```

---

## Key Files You Need to Know

### 1 Interface - to Call (TicketService)
```java
// File: application/service/TicketService.java
public interface TicketService {
    Long raiseTicket(String userId, String subject, String description, 
                    Collection<Part> parts) throws Exception;
    boolean isUsernameAvailable(String username) throws DatabaseException;
}
```

### 2 Interface - to Call (LuceneSearchService)
```java
// File: application/service/LuceneSearchService.java
public interface LuceneSearchService {
    List<TicketSearchResult> searchByTicketId(String ticketId, String userId);
    List<TicketSearchResult> globalSearch(String query, String userId);
}
```

### 3 Interface - to Call (FileProcessingService)
```java
// File: application/service/FileProcessingService.java
public interface FileProcessingService {
    String extractContent(InputStream inputStream);  // Auto-detect format
}
```

### 4 Interface - Data Access (TicketRepository)
```java
// File: infrastructure/repository/TicketRepository.java
public interface TicketRepository {
    Long createTicket(String userId, String subject, String description);
    List<FileView> getFilesByTicket(String userId, String ticketId);
    String getFilePath(String userId, String fileId);
    boolean usernameExists(String username);
}
```

### 5 Factory - to Get Services
```java
// File: application/factory/ServiceFactory.java
ServiceFactory.getTicketService();           // Get ticket service
ServiceFactory.getLuceneSearchService();     // Get search service
ServiceFactory.getFileProcessingService();   // Get file processor
ServiceFactory.getTicketRepository();        // Get repository
```

---

## 10-Minute Implementation

### Step 1: Get the Services You Need
```java
@WebServlet("/api/ticket/create")
@MultipartConfig
public class MyServlet extends HttpServlet {
    private TicketService ticketService;
    
    public void init() {
        // Get service from factory
        this.ticketService = ServiceFactory.getTicketService();
    }
    
    protected void doPost(HttpServletRequest req, HttpServletResponse res) 
            throws ServletException, IOException {
        try {
            String userId = (String) req.getSession().getAttribute("userId");
            String subject = req.getParameter("subject");
            String description = req.getParameter("description");
            Collection<Part> parts = req.getParts();
            
            // Call the service
            Long ticketId = ticketService.raiseTicket(
                userId, subject, description, parts
            );
            
            // Success response
            res.sendRedirect("/dashboard?ticketId=" + ticketId);
        } catch (DatabaseException e) {
            res.sendError(500, "Failed to create ticket");
        } catch (Exception e) {
            res.sendError(500, "An error occurred");
        }
    }
}
```

### Step 2: Update Search Code
```java
@WebServlet("/api/search")
public class SearchServlet extends HttpServlet {
    private LuceneSearchService searchService;
    
    public void init() {
        this.searchService = ServiceFactory.getLuceneSearchService();
    }
    
    protected void doGet(HttpServletRequest req, HttpServletResponse res) {
        String userId = (String) req.getSession().getAttribute("userId");
        String query = req.getParameter("q");
        
        // Search
        List<TicketSearchResult> results = 
            searchService.globalSearch(query, userId);
        
        // Format results as needed
        res.setContentType("application/json");
        // ... output your results
    }
}
```

---

## Common Tasks - Before & After

### Create a Ticket

**OLD:**
```java
LuceneDb db = LuceneDb.getInstance();
Long ticketId = db.raiseTicket(userId, subject, description, parts);
```

**NEW:**
```java
TicketService service = ServiceFactory.getTicketService();
Long ticketId = service.raiseTicket(userId, subject, description, parts);
```

---

### Search by Ticket ID

**OLD:**
```java
LuceneDb db = LuceneDb.getInstance();
db.searchByTicketId(ctx, userId, ticketId, printWriter);
// Printed directly to output stream
```

**NEW:**
```java
LuceneSearchService service = ServiceFactory.getLuceneSearchService();
List<TicketSearchResult> results = service.searchByTicketId(ticketId, userId);
// Process results programmatically
for (TicketSearchResult result : results) {
    // Format and output as needed
}
```

---

### Extract File Content

**OLD:**
```java
LuceneDb db = LuceneDb.getInstance();
// File extraction was internal, no direct access
```

**NEW:**
```java
FileProcessingService service = ServiceFactory.getFileProcessingService();
String content = service.extractContent(inputStream);
// Handles: PDF, images (OCR), text, ZIP automatically!
```

---

### Get File Path

**OLD:**
```java
LuceneDb db = LuceneDb.getInstance();
String path = db.getFilePath(userId, fileId);
```

**NEW:**
```java
TicketRepository repo = ServiceFactory.getTicketRepository();
String path = repo.getFilePath(userId, fileId);
```

---

## Testing - Super Easy Now!

### Old (Hard)
```java
@Test
public void testTicketCreation() {
    LuceneDb db = LuceneDb.getInstance();  // Need database!
    // Can't test without: DB, filesystem, Lucene, Tesseract
}
```

### New (Easy)
```java
@Test
public void testTicketCreation() {
    // Mock the repository
    TicketRepository mockRepo = mock(TicketRepository.class);
    FileProcessingService mockFile = mock(FileProcessingService.class);
    
    when(mockRepo.createTicket(...)).thenReturn(123L);
    when(mockFile.extractContent(...)).thenReturn("text");
    
    // Create service with mocks
    TicketService service = new TicketServiceImpl(mockRepo, mockFile);
    
    // Test without database!
    Long ticketId = service.raiseTicket(...);
    assertEquals(123L, ticketId);
    
    // Verify interactions
    verify(mockRepo).createTicket(...);
}
```

---

## What Moved Where

| Old Code | New Location |
|----------|--------------|
| `LuceneDb.raiseTicket()` | `TicketServiceImpl` |
| `LuceneDb.searchByTicketId()` | `LuceneSearchServiceImpl` |
| `LuceneDb.globalSearch()` | `LuceneSearchServiceImpl` |
| `LuceneDb.tikaToFileReading()` | `FileProcessingServiceImpl` |
| `LuceneDb.readImage()` | `FileProcessingServiceImpl` |
| `LuceneDb.zipExtract()` | `FileProcessingServiceImpl` |
| `LuceneDb.pdfReader()` | `FileProcessingServiceImpl` |
| `LuceneDb.getFileView()` | `TicketRepositoryImpl` |
| `LuceneDb.getFilePath()` | `TicketRepositoryImpl` |
| `LuceneDb.checkUserName()` | `TicketRepositoryImpl` |

---

## Cheat Sheet - ServiceFactory

```java
// Get ticket service
TicketService ticketService = ServiceFactory.getTicketService();
ticketService.raiseTicket(userId, subject, desc, parts);
ticketService.isUsernameAvailable(username);

// Get file processor
FileProcessingService fileProc = ServiceFactory.getFileProcessingService();
fileProc.extractContent(stream);
fileProc.extractPdfContent(stream);
fileProc.extractImageContent(stream);
fileProc.extractZipContent(stream);

// Get search service
LuceneSearchService search = ServiceFactory.getLuceneSearchService();
search.searchByTicketId(ticketId, userId);
search.globalSearch(query, userId);

// Get repository (rarely needed directly)
TicketRepository repo = ServiceFactory.getTicketRepository();
repo.createTicket(userId, subject, desc);
repo.getFilePath(userId, fileId);
repo.getFilesByTicket(userId, ticketId);
```

---

## Files to Read

| Read This | Takes | Why |
|-----------|-------|-----|
| **FILE_INVENTORY.md** | 5 min | Complete overview of what was done |
| **VISUAL_STRUCTURE_GUIDE.md** | 10 min | See diagrams and visuals |
| **MIGRATION_GUIDE.md** | 20 min | See examples for each service |
| **ARCHITECTURE_REFACTORING.md** | 15 min | Understand design decisions |

---

## Deployment Steps

1. **Deploy Code** ✅ (Already done - new files compiled)
2. **Update Controllers** 📝 Start with one servlet
3. **Test** ✅ Run your tests
4. **Monitor** 📊 Check logs in production
5. **Migrate More** 📈 Do other servlets
6. **Cleanup** 🧹 Eventually remove old code

---

## Backward Compatibility

- ✅ Old `LuceneDb` still works
- ✅ New code can coexist with old
- ✅ No breaking changes
- ✅ No database changes

**You can migrate gradually!**

---

## Questions?

| Question | Answer |
|----------|--------|
| Will old code still work? | ✅ YES - completely compatible |
| Do I have to change everything at once? | ✅ NO - migrate gradually |
| Can I test the new code? | ✅ YES - much easier with mocks |
| Is there a performance impact? | ✅ NO - same underlying code |
| Where is documentation? | ✅ See FILE_INVENTORY.md |

---

## Next Steps

1. **Read:** This document (you just did! ✅)
2. **Review:** New Java files in your IDE
3. **Study:** VISUAL_STRUCTURE_GUIDE.md
4. **Learn:** MIGRATION_GUIDE.md
5. **Plan:** Which servlet to update first
6. **Code:** Update one servlet
7. **Test:** Verify it works
8. **Repeat:** Do remaining servlets

---

## Success Looks Like

```
✅ ServiceFactory.getTicketService() returns service
✅ service.raiseTicket(...) creates ticket with files
✅ LuceneSearchService finds your tickets
✅ FileProcessingService extracts PDF/image/text content
✅ Tests pass with mocked services
✅ Code is cleaner and more maintainable
✅ Team can understand architecture easily
```

---

## TL;DR

- **Before:** One giant 569-line LuceneDb class doing everything
- **After:** 8 focused files organized in 3 layers
- **Result:** Cleaner, testable, maintainable code
- **Effort:** Update your servlets to use ServiceFactory
- **Time:** 5 minutes per servlet, gradual migration possible

**Ready to go!** 🚀

---

*Start with VISUAL_STRUCTURE_GUIDE.md for diagrams*

