# Architecture & Structure Refactoring Summary

## Problem Addressed
**The `db.LuceneDb` class had become too large and mixed multiple responsibilities:**
- Database operations (CRUD for tickets, files, users)
- File processing (PDF extraction, OCR, ZIP handling)
- Search operations (Lucene indexing and querying)
- File storage management

This violated the **Single Responsibility Principle** and made maintenance, testing, and reuse difficult.

## Solution: Layered Architecture

The codebase has been refactored into a clean 3-layer architecture:

### Layer 1: Repository Layer (Infrastructure)
**Pure database access - NO business logic**

```
infrastructure/repository/
├── UserRepository (existing)
├── SearchRepository (existing)
├── TicketRepository (NEW)
└── impl/
    ├─��� UserRepositoryImpl (existing)
    ├── TicketRepositoryImpl (NEW)
    └── UserRepositoryImpl
```

**Responsibility:**
- Execute SQL queries
- Map database rows to objects
- Handle connection errors
- Return data as-is

**Example:**
```java
public Long createTicket(String userId, String subject, String description)
public void storeFileMetadata(Long ticketId, String userId, ...)
public List<FileView> getFilesByTicket(String userId, String ticketId)
```

---

### Layer 2: Service Layer (Application)
**Business logic and orchestration - NO SQL**

```
application/service/
├── AuthenticationService (existing)
├── SearchService (existing)
├── TicketService (NEW)
├── FileProcessingService (NEW)
├── LuceneSearchService (NEW)
└── impl/
    ├── AuthenticationServiceImpl (existing)
    ├── SearchServiceImpl (existing)
    ├── TicketServiceImpl (NEW)
    ├── FileProcessingServiceImpl (NEW)
    └── LuceneSearchServiceImpl (NEW)
```

**Responsibilities by Service:**

1. **TicketService**
   - Orchestrate: Repository + FileProcessing + Lucene
   - Manage file upload workflow
   - Coordinate indexing
   - Ensure data consistency

2. **FileProcessingService**
   - Extract content from any file format
   - Support: PDF, images (with OCR), text, ZIP
   - Auto-detect format using Tika
   - Return plain text content

3. **LuceneSearchService**
   - Query Lucene index
   - Parse search expressions
   - Apply user permission filters
   - Return TicketSearchResult objects

---

### Layer 3: Presentation Layer (Controllers)
**HTTP handling - NO business logic**

```
presentation/servlet/
└── Controllers use services from ServiceFactory
```

**Usage Pattern:**
```java
TicketService ticketService = ServiceFactory.getTicketService();
Long ticketId = ticketService.raiseTicket(userId, subject, desc, parts);
```

---

## Data Flow

### Creating a Ticket

```
Controller
    ↓ (calls)
TicketService.raiseTicket()
    ├─→ TicketRepository.createTicket()  [DB: insert into tickets]
    ��─→ Part.write()  [FileSystem: save file]
    ├─→ TicketRepository.storeFileMetadata()  [DB: insert into ticket_files]
    ├─→ FileProcessingService.extractContent()  [Extract file text]
    └─→ Lucene IndexWriter.addDocument()  [Index for search]
```

### Searching Documents

```
Controller
    ↓ (calls)
LuceneSearchService.searchByTicketId()
    ├─→ Lucene IndexSearcher.search()  [Full-text search]
    └─→ Returns: List<TicketSearchResult>
```

---

## File Organization

### New Files Created

#### Repository
```
infrastructure/repository/TicketRepository.java          [Interface]
infrastructure/repository/impl/TicketRepositoryImpl.java  [Implementation]
```

#### Services
```
application/service/FileProcessingService.java           [Interface]
application/service/TicketService.java                  [Interface]
application/service/LuceneSearchService.java            [Interface]

application/service/impl/FileProcessingServiceImpl.java   [Implementation]
application/service/impl/TicketServiceImpl.java          [Implementation]
application/service/impl/LuceneSearchServiceImpl.java    [Implementation]
```

#### Configuration
```
application/factory/ServiceFactory.java                  [Updated]
```

#### Documentation
```
REFACTORING_STRUCTURE_SEPARATION.md                      [This structure]
MIGRATION_GUIDE.md                                       [How to update code]
```

---

## Code Extracted from LuceneDb

| Lines | Functionality | Moved To |
|-------|---------------|----------|
| 133-231 | `raiseTicket()` | TicketService |
| 181-191 | File metadata storage | TicketRepository |
| 233-257 | `tikaToFileReading()` | FileProcessingService |
| 258-269 | `readImage()` (OCR) | FileProcessingService |
| 270-299 | `zipExtract()` | FileProcessingService |
| 301-312 | `pdfReader()` | FileProcessingService |
| 313-320 | `convertTxtToString()` | FileProcessingService |
| 321-382 | `searchByTicketId()` | LuceneSearchService |
| 384-457 | `globalSearch()` | LuceneSearchService |
| 458-477 | `getFileView()` | TicketRepository |
| 480-495 | `getFilePath()` | TicketRepository |
| 497-507 | `checkUserName()` | TicketRepository |
| 509-567 | User credential management | UserRepository |

---

## Benefits

### 1. Maintainability ⬆️
- Each class has **one reason to change**
- Easier to locate and fix bugs
- Clear separation of concerns

### 2. Testability ⬆️
- Unit test services with mock repositories
- Mock file processing for testing
- Don't need database for service tests

**Example:**
```java
@Test
public void testTicketCreation() {
    TicketRepository mockRepo = mock(TicketRepository.class);
    FileProcessingService mockProcessor = mock(FileProcessingService.class);
    TicketService service = new TicketServiceImpl(mockRepo, mockProcessor);
    
    when(mockRepo.createTicket(...)).thenReturn(123L);
    
    Long ticketId = service.raiseTicket(...);
    assertEquals(123L, ticketId);
}
```

### 3. Reusability ⬆️
- Same service used by multiple controllers
- FileProcessingService can be used independently
- SearchService usable in different contexts

### 4. Scalability ⬆️
- Easy to add new file formats
- New search capabilities without affecting existing code
- Can add caching, async processing, etc.

### 5. Team Productivity ⬆️
- Developers can work on different layers independently
- Clear interfaces for integration points
- Reduced code conflicts

---

## Backward Compatibility

### Current State
- ✅ Old `LuceneDb` class still exists
- ✅ New services available alongside old code
- ✅ Both can coexist during migration

### Migration Timeline
1. **Phase 1** (Current): New services available
   - ServiceFactory updated
   - Documentation complete
   
2. **Phase 2** (Recommended): Controllers migrated
   - Update servlets to use ServiceFactory
   - Run integration tests
   - Deploy gradually
   
3. **Phase 3** (Future): Deprecate LuceneDb
   - Remove old code
   - Consider Spring Boot

---

## ServiceFactory

All services are instantiated through a centralized factory:

```java
ServiceFactory.getTicketService()          // TicketService
ServiceFactory.getFileProcessingService()  // FileProcessingService
ServiceFactory.getLuceneSearchService()    // LuceneSearchService
ServiceFactory.getTicketRepository()       // TicketRepository
ServiceFactory.getAuthenticationService()  // (existing)
ServiceFactory.getUserRepository()         // (existing)
```

Benefits:
- ✅ Centralized instance creation
- ✅ Easy to swap implementations for testing
- ✅ Lazy initialization supported
- ✅ Ready for Spring/Guice migration

---

## Dependency Graph

```
Controllers
    ↓ depends on
Services (TicketService, LuceneSearchService, etc.)
    ↓ depend on
Repositories (TicketRepository, UserRepository)
    ↓ depend on
DBUtil & Lucene Index
    ↓
Database & Filesystem
```

**Advantage:** Each layer only knows about layers below it.

---

## Exception Handling

All operations throw `DatabaseException`:

```java
public interface TicketRepository {
    Long createTicket(...) throws DatabaseException;
    void storeFileMetadata(...) throws DatabaseException;
}

public interface TicketService {
    Long raiseTicket(...) throws Exception;  // Can throw any type
    boolean isUsernameAvailable(...) throws DatabaseException;
}
```

Benefits:
- ✅ Consistent error handling
- ✅ Non-SQL exceptions bubble up
- ✅ Clear contract of what can fail

---

## Configuration

### File Storage Paths
```java
private static final String UPLOAD_DIR = "/home/tamilselvan/tamil/balasan/searchingfile/uploads";
private static final String LUCENE_INDEX_PATH = "/home/tamilselvan/tamil/balasan/searchingfile/data/lucene_index";
```

### Database Connection
```java
connection = DBUtil.getConnection();  // From existing infrastructure
```

### OCR (Tesseract)
```java
tesseract.setDatapath("/usr/share/tesseract-ocr/4.00/tessdata");
tesseract.setLanguage("eng");
tesseract.setTessVariable("user_defined_dpi", "300");
```

---

## Next Steps

1. **Review & Verify**
   - [ ] Check new files compile without errors
   - [ ] Verify imports are correct
   - [ ] Test ServiceFactory instantiation

2. **Migrate Controllers** (See MIGRATION_GUIDE.md)
   - [ ] Update all servlets to use ServiceFactory
   - [ ] Add error handling
   - [ ] Test each migration

3. **Add Tests**
   - [ ] Unit tests for each service
   - [ ] Repository tests with mock DB
   - [ ] Integration tests with real DB

4. **Deploy**
   - [ ] Deploy to staging
   - [ ] Run full system test
   - [ ] Monitor for errors
   - [ ] Gradual production rollout

5. **Future**
   - [ ] Deprecate LuceneDb
   - [ ] Consider Spring Framework integration
   - [ ] Add caching layer
   - [ ] Add async processing

---

## Questions?

See the detailed migration guide for:
- Code examples
- Testing patterns
- Servlet updates
- Dependency injection options

