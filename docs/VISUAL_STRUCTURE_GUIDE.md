# Structure Refactoring - Visual Guide

## Before & After Directory Structure

### BEFORE: Monolithic db Package
```
src/main/java/org/zoho/searching/
├── db/
│   ├── DBUtil.java                 (Connection management)
│   └── LuceneDb.java              (569 lines - EVERYTHING IS HERE!)
│       ├── Database CRUD
│       ├── File processing
│       ├── Search logic
│       ├── User management
│       └── Lucene indexing
├── application/
│   └── service/
│       ├── AuthenticationService.java
│       └── ... (partial services)
└── infrastructure/
    └── repository/
        ├── UserRepository.java
        └── SearchRepository.java
```

### AFTER: Clean Layered Architecture
```
src/main/java/org/zoho/searching/
├── db/
│   ├── DBUtil.java                 (Connection management only)
│   └── LuceneDb.java              (Deprecated, can be removed)
│
├── infrastructure/
│   └── repository/                 [LAYER 1: DATA ACCESS]
│       ├── UserRepository.java     (Interface)
│       ├── SearchRepository.java   (Interface)
│       ├── TicketRepository.java   (NEW - Interface)
│       └── impl/
│           ├── UserRepositoryImpl.java
│           └── TicketRepositoryImpl.java   (NEW - Implementation)
│
├── application/
│   ├── service/                    [LAYER 2: BUSINESS LOGIC]
│   │   ├── AuthenticationService.java
│   │   ├── SearchService.java
│   │   ├── TicketService.java      (NEW - Interface)
│   │   ├── FileProcessingService.java   (NEW - Interface)
│   │   ├── LuceneSearchService.java    (NEW - Interface)
│   │   └── impl/
│   │       ├── AuthenticationServiceImpl.java
│   │       ├── SearchServiceImpl.java
│   │       ├── TicketServiceImpl.java                (NEW)
│   │       ├── FileProcessingServiceImpl.java       (NEW)
│   │       └── LuceneSearchServiceImpl.java         (NEW)
│   └── factory/
│       └── ServiceFactory.java     (Updated with new services)
│
├── presentation/
│   └── servlet/                    [LAYER 3: HTTP HANDLING]
│       └── Controllers use ServiceFactory
│
└── ... (other packages remain unchanged)
```

---

## Layer Responsibilities Visual

```
┌─────────────────────────────────────────────────────────┐
│  PRESENTATION LAYER (Controllers/Servlets)              │
│  - Handle HTTP requests/responses                       │
│  - Parse parameters                                     │
│  - Call services via ServiceFactory                     │
└────────────────┬────────────────────────────────────────┘
                 │ depends on
                 ↓
┌─────────────────────────────────────────────────────────┐
│  APPLICATION LAYER (Services)                           │
│  - TicketService       (Orchestration)                 │
│  - FileProcessingService (File extraction)             │
│  - LuceneSearchService   (Search logic)                │
│  - AuthenticationService (Auth logic)                  │
│  - SearchService       (Search coordination)           │
│                                                         │
│  ✅ Business logic only                                │
│  ❌ No SQL, no HTTP                                    │
└────────────────���────────────────────────────────────────┘
                 │ depends on
                 ↓
┌─────────────────────────────────────────────────────────┐
│  INFRASTRUCTURE LAYER (Repositories)                    │
│  - TicketRepository    (Ticket & file metadata CRUD)   │
│  - UserRepository      (User CRUD)                     │
│  - SearchRepository    (Search queries)                │
│                                                         │
│  ✅ Data access only                                   │
│  ❌ No business logic, no HTTP, no Lucene             │
└────────────────┬────────────────────────────────────────┘
                 │ depends on
                 ↓
┌─────────────────────────────────────────────────────────┐
│  DATA LAYER (DB & Filesystem)                          │
│  - MySQL Database                                      │
│  - Lucene Index                                        │
│  - File Storage                                        │
└─────────────────────────────────────────────────────────┘
```

---

## Responsibility Distribution

### LuceneDb (Old) - 569 Lines, All Mixed
```
LuceneDb {
  ❌ User queries (lines 88-132)
  ❌ Ticket creation (lines 133-231)
  ❌ File processing (lines 233-320)  ← Complex
  ❌ Search logic (lines 321-457)
  ❌ Helper methods (lines 458-568)
  
  Problems:
  - Single file does too much
  - Hard to test (everything mixed)
  - Hard to reuse (too tightly coupled)
  - Hard to maintain (too many reasons to change)
}
```

### After - Proper Separation
```
TicketRepository (60 lines)
  ✅ Only: Create ticket, store file metadata
  ✅ Only: Query file info, check username
  
TicketService (90 lines)
  ✅ Only: Orchestrate ticket creation
  ✅ Only: Coordinate services and repositories
  
FileProcessingService (80 lines)
  ✅ Only: Extract content from files
  ✅ Only: Handle various formats
  
LuceneSearchService (100 lines)
  ✅ Only: Search documents
  ✅ Only: Build and execute queries
```

---

## Data Flow - Ticket Creation

### OLD Flow (Hard to Trace)
```
Controller
    ↓
LuceneDb.raiseTicket()           [Start]
    ├─ SQL Insert
    ├─ Folder Creation
    ├─ File Write
    ├─ SQL Insert  
    ├─ Tika Processing
    ├─ Lucene Indexing
    └─ Return ID
    
❌ Everything in one method
❌ Hard to test pieces
❌ Hard to debug failures
❌ Difficult to add variations
```

### NEW Flow (Clear Separation)
```
Controller
    ↓ calls
TicketService.raiseTicket()
    │
    ├─→ TicketRepository.createTicket()
    │   └─ SQL: INSERT tickets
    │
    ├─→ FileProcessor.extractContent()
    │   └─ Tika/OCR/PDF parsing
    │
    ├─→ TicketRepository.storeFileMetadata()
    │   └─ SQL: INSERT ticket_files
    │
    └─→ Lucene IndexWriter.addDocument()
        └─ Index in Lucene
        
✅ Each piece is independent
✅ Easy to test (mock each component)
✅ Easy to debug (trace exact failure)
✅ Easy to extend (add new steps)
```

---

## Code Size Comparison

### Before
```
LuceneDb.java: 569 lines

class LuceneDb {  // ← Too large!
  - Connection handling
  - User data access
  - Ticket creation
  - PDF extraction
  - Image OCR
  - ZIP processing
  - Text extraction
  - Lucene search
  - File management
}
```

### After
```
TicketRepositoryImpl.java:        ~120 lines  (DB only)
TicketServiceImpl.java:           ~130 lines  (Orchestration)
FileProcessingServiceImpl.java:    ~95 lines  (File extraction)
LuceneSearchServiceImpl.java:      ~125 lines  (Search)

Total: ~470 lines in organized, understandable pieces
+ Much better code clarity
+ Much easier to maintain
+ Much easier to test
```

---

## Feature Mapping

```
┌─────────────────────┬──────────────────┬──────────────────┐
│ Feature             │ OLD (LuceneDb)   │ NEW              │
├─────────────────────┼──────────────────┼──────────────────┤
│ Create Ticket       │ raiseTicket()    │ TicketService    │
│                     │                  ��                  │
│ Get File List       │ getFileView()    │ TicketRepository │
│                     │ (in same class)  │                  │
│ Get File Path       │ getFilePath()    │ TicketRepository │
│                     │                  │                  │
│ Extract Content     │ tikaToFileReading│ FileProcessing   │
│  - Auto-detect      │ readImage()      │ Service          │
│  - PDF              │ zipExtract()     │                  │
│  - OCR              │ pdfReader()      │                  │
│  - ZIP              │ convertTxtToString()                │
│                     │                  │                  │
│ Search by Ticket    │ searchByTicketId │ LuceneSearch     │
│                     │                  │ Service          │
│ Global Search       │ globalSearch()   │ LuceneSearch     │
│                     │                  │ Service          │
│ Check Username      │ checkUserName()  │ TicketRepository │
│                     │                  │                  │
│ User Management     │ findByUsername() │ UserRepository   │
│                     │ findByUserId()   │ (existing)       │
│                     │ updatePassword() │                  │
└─────────────────────┴──────────────────┴──────────────────┘
```

---

## Service Dependencies

```
TicketService
  ↓ depends on
  ├→ TicketRepository
  │   └→ DBUtil
  │       └→ MySQL Connection
  │
  └→ FileProcessingService
      ├→ Apache Tika
      ├→ Tesseract OCR
      ├→ PDFBox
      └→ File I/O

LuceneSearchService
  ├→ Lucene
  └→ StandardAnalyzer

FileProcessingService
  ├→ Tika
  ├→ Tesseract
  ├→ PDFBox
  └→ ImageIO
```

---

## Testing Isolation

### Before - Hard to Test
```
@Test
public void testTicketCreation() {
  LuceneDb db = LuceneDb.getInstance();
  
  // ❌ Can't test without:
  // - Real database
  // - Real filesystem
  // - Real Lucene index
  // - Tesseract installation
  
  long id = db.raiseTicket(userId, subject, desc, parts);
  // Everything tested together - can't isolate failures
}
```

### After - Easy to Test
```
@Test
public void testTicketCreation() {
  TicketRepository mockRepo = mock(TicketRepository.class);
  FileProcessingService mockFile = mock(FileProcessingService.class);
  
  // ✅ Can test with mocks
  when(mockRepo.createTicket(...)).thenReturn(123L);
  when(mockFile.extractContent(...)).thenReturn("text");
  
  TicketService service = new TicketServiceImpl(mockRepo, mockFile);
  long id = service.raiseTicket(userId, subject, desc, Collections.emptyList());
  
  // ✅ Test only service logic
  // ✅ Verify interactions with dependencies
  verify(mockRepo).createTicket(userId, subject, desc);
}
```

---

## Deployment Phases

### Phase 1: Deploy New Code
```
✅ New services created
✅ Old LuceneDb still works
✅ ServiceFactory updated
✅ Controllers still use old code

No breaking changes - safe deployment
```

### Phase 2: Migrate Controllers
```
📝 Update servlets one by one
📝 Run tests after each update
📝 Monitor logs for errors

Gradual migration - low risk
```

### Phase 3: Cleanup
```
🗑️ Deprecate LuceneDb
🗑️ Remove old imports
🗑️ Final testing

Completely refactored codebase
```

---

## Key Metrics

| Metric | Before | After | Change |
|--------|--------|-------|--------|
| Classes | 1 giant | 7 focused | +600% more files, But -85% per file |
| Lines per class | 569 | 50-150 | ⬇️ Much smaller |
| Testability | ❌ Hard | ✅ Easy | Better isolation |
| Reusability | ❌ Low | ✅ High | Each service independent |
| Maintainability | ❌ Low | ✅ High | Clear responsibilities |
| Extensibility | ❌ Hard | ✅ Easy | Add features without touching old code |

---

## Migration Check List

- [ ] Review new files for correctness
- [ ] Verify ServiceFactory compiles
- [ ] Update one controller as pilot
- [ ] Run unit tests
- [ ] Run integration tests
- [ ] Deploy to staging
- [ ] Verify functionality in staging
- [ ] Deploy to production gradually
- [ ] Monitor logs for errors
- [ ] Document transition
- [ ] Plan LuceneDb deprecation

