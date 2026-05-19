# Enterprise Architecture Refactoring Guide
## SearchingFile - Production-Grade MVC Architecture

---

## 1. FINAL FOLDER STRUCTURE

```
src/main/java/org/zoho/searching/
│
├── config/                          # ⚙️ Application Configuration
│   ├── DatabaseConfig.java         # DB connection pool setup
│   ├── ApplicationProperties.java   # Centralized config loader
│   └── Constants.java              # Application-wide constants
│
├── security/                        # 🔐 Authentication & Authorization
│   ├── filter/
│   │   ├── AuthenticationFilter.java    # Session/Auth validation
│   │   ├── XsrfProtectionFilter.java    # CSRF token validation
│   │   └── SecurityHeadersFilter.java   # Security headers (CSP, etc)
│   ├── model/
│   │   └── AuthContext.java            # Holds auth info (user, role, permissions)
│   ├── provider/
│   │   └── AuthenticationProvider.java  # Authentication logic
│   ├── handler/
│   │   ├── LoginHandler.java           # Login business logic
│   │   └── LogoutHandler.java          # Logout business logic
│   └── util/
│       ├── PasswordUtil.java           # BCrypt hashing/verification
│       └── TokenUtil.java              # Session token generation
│
├── presentation/                    # 🎬 HTTP Layer (Controllers)
│   ├── servlet/
│   │   ├── search/
│   │   │   ├── SearchServlet.java
│   │   │   └── AdvancedSearchServlet.java
│   │   ├── document/
│   │   │   ├── DocumentUploadServlet.java
│   │   │   ├── DocumentViewServlet.java
│   │   │   └── DocumentDownloadServlet.java
│   │   ├── user/
│   │   │   ├── UserProfileServlet.java
│   │   │   ├── ChangePasswordServlet.java
│   │   │   └── UserManagementServlet.java
│   │   └── auth/
│   │       ├── LoginServlet.java
│   │       └── LogoutServlet.java
│   └── helper/
│       ├── RequestParser.java        # Parse request parameters safely
│       ├── ResponseBuilder.java      # Build standard responses
│       └── ServletHelper.java        # Common servlet utilities
│
├── application/                     # 🧠 Business Logic Layer
│   ├── service/
│   │   ├── interfaces/
│   │   │   ├── UserService.java
│   │   │   ├── SearchService.java
│   │   │   ├── DocumentService.java
│   │   │   └── AuthenticationService.java
│   │   └── impl/
│   │       ├── UserServiceImpl.java
│   │       ├── SearchServiceImpl.java
│   │       ├── DocumentServiceImpl.java
│   │       └── AuthenticationServiceImpl.java
│   ├── processor/
│   │   ├── DocumentIndexProcessor.java   # Lucene indexing logic
│   │   ├── DocumentContentExtractor.java # PDF, OCR extraction
│   │   └── SearchQueryProcessor.java     # Query parsing & transformation
│   └── factory/
│       └── ServiceFactory.java           # Service instantiation
│
├── infrastructure/                  # 🔌 Persistence Layer
│   ├── repository/
│   │   ├── interfaces/
│   │   │   ├── UserRepository.java
│   │   │   ├── DocumentRepository.java
│   │   │   └── SearchRepository.java
│   │   └── impl/
│   │       ├── UserRepositoryImpl.java
│   │       ├── DocumentRepositoryImpl.java
│   │       └── SearchRepositoryImpl.java
│   ├── index/
│   │   ├── interfaces/
│   │   │   └── IndexManager.java
│   │   └── impl/
│   │       ├── LuceneIndexManager.java
│   │       └── IndexMaintenanceTask.java
│   ├── database/
│   │   ├── ConnectionPool.java       # HikariCP connection pooling
│   │   └── TransactionManager.java   # Transaction handling
│   └── mapper/
│       ├── UserMapper.java           # DTO <-> Entity mapping
│       ├── DocumentMapper.java
│       └── SearchResultMapper.java
│
├── common/                          # 🛠️ Cross-Cutting Concerns
│   ├── dto/
│   │   ├── request/
│   │   │   ├── LoginRequest.java
│   │   │   ├── SearchRequest.java
│   │   │   ├── DocumentUploadRequest.java
│   │   │   └── CreateUserRequest.java
│   │   └── response/
│   │       ├── ApiResponse.java          # Standard response wrapper
│   │       ├── ErrorResponse.java
│   │       ├── SearchResultResponse.java
│   │       └── UserResponse.java
│   ├── model/
│   │   ├── User.java                 # Domain/Entity model
│   │   ├── Document.java
│   │   ├── SearchResult.java
│   │   └── Permission.java              # For RBAC
│   ├── validation/
│   │   ├── interfaces/
│   │   │   └── Validator.java
│   │   ├── impl/
│   │   │   ├── UserValidator.java
│   │   │   ├── SearchValidator.java
│   │   │   └── DocumentValidator.java
│   │   └── ValidationResult.java        # Validation errors
│   ├── exception/
│   │   ├── ApplicationException.java     # Base exception
│   │   ├── AuthenticationException.java
│   │   ├── AuthorizationException.java
│   │   ├── ValidationException.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── DatabaseException.java
│   │   └── ExceptionHandler.java        # Centralized exception handling
│   ├── logging/
│   │   ├── ApplicationLogger.java       # Logging wrapper
│   │   └── AuditLogger.java             # Security/audit logs
│   ├── util/
│   │   ├── DateUtil.java
│   │   ├── FileUtil.java                # File operations
│   │   ├── StringUtil.java
│   │   ├── JsonUtil.java                # JSON serialization
│   │   └── CollectionUtil.java
│   └── constant/
│       ├── ErrorCodes.java
│       ├── Messages.java
│       └── Roles.java                  # Role constants (ADMIN, USER)
│
├── Main.java                        # Application entry point

└── resources/
    ├── application.properties        # Config file (DB, paths, etc)
    ├── validation-rules.xml          # Validation configurations
    └── log4j.properties              # Logging configuration
```

---

## 2. LAYER-BY-LAYER ARCHITECTURE EXPLANATION

### 🎬 **PRESENTATION LAYER** (Servlet Controllers)
**Responsibility:** HTTP request/response handling ONLY

**NEVER:**
- ❌ Database queries
- ❌ Business logic
- ❌ Lucene indexing
- ❌ Password verification

**ALWAYS:**
- ✅ Parse HTTP request → create Request DTO
- ✅ Call service layer
- ✅ Handle service response → format HTTP response
- ✅ Delegate validation to validation layer
- ✅ Catch and convert exceptions to HTTP responses

```java
// Example Flow:
HttpServletRequest → RequestParser → RequestDTO → Service 
→ ResponseDTO → ResponseBuilder → HttpServletResponse
```

---

### 🧠 **APPLICATION LAYER** (Services)
**Responsibility:** Pure business logic

**NEVER:**
- ❌ Direct HTTP handling
- ❌ SQL queries
- ❌ Repository instantiation (use factory/DI)

**ALWAYS:**
- ✅ Orchestrate repositories to fetch/persist data
- ✅ Implement domain logic (password checking, search logic)
- ✅ Use validators
- ✅ Throw domain exceptions
- ✅ Return domain models or response DTOs

```java
Service Flow:
RequestDTO → Validation → Business Logic → Repository calls 
→ Mapper → ResponseDTO
```

---

### 🔌 **INFRASTRUCTURE LAYER** (Repositories + Mappers)
**Responsibility:** Data persistence and transformation

**NEVER:**
- ❌ Business logic
- ❌ HTTP concerns

**ALWAYS:**
- ✅ Database CRUD operations using prepared statements
- ✅ Connection pool management
- ✅ Transaction handling
- ✅ Lucene index operations
- ✅ Map between Entity and DTO

```java
Repository Flow:
Service → Repository (fetch/save) → Entity ↔ Mapper ↔ DTO
```

---

### 🛠️ **COMMON LAYER** (Support Infrastructure)
**Responsibility:** Cross-cutting concerns

- **DTOs:** Data transfer between layers
- **Validators:** Input validation rules
- **Exceptions:** Centralized exception hierarchy
- **Mappers:** Entity ↔ DTO conversion
- **Utils:** Reusable utilities
- **Logging:** Centralized logging

---

### 🔐 **SECURITY LAYER** (Filters + Authentication)
**Responsibility:** Session management and authorization

**Key Features:**
- Session validation on every protected request
- Role-based authorization
- CSRF protection
- Security headers (CSP, X-Frame-Options, etc)
- Audit logging for security events

---

---

## 3. REQUEST LIFECYCLE & DATA FLOW

```
HTTP REQUEST
    ↓
┌─────────────────────────────────────┐
│    SecurityFilter (AuthFilter)      │  Authentication & Session validation
│    - Validate session               │  Block unauthorized requests
└─────────────────────────────────────┘
    ↓ (if authorized)
┌─────────────────────────────────────┐
│  Servlet Controller (Presentation)  │  
│  - Parse HTTP request               │  HTTP layer - trivial to rewrite
│  - Create RequestDTO                │
└─────────────────────────────────────┘
    ↓
┌─────────────────────────────────────┐
│  RequestValidator (Common)          │  Input validation & sanitization
│  - Validate request fields          │  
│  - Check business rules             │
└─────────────────────────────────────┘
    ↓ (if valid)
┌─────────────────────────────────────┐
│  Service Layer (Application)        │  Pure business logic
│  - Authenticate user                │  Each method is testable
│  - Apply business rules             │  No HTTP/DB code here
│  - Orchestrate repositories         │
│  - Return ResponseDTO               │
└─────────────────────────────────────┘
    ↓
┌─────────────────────────────────────┐
│  Repository Layer (Infrastructure)  │  Data persistence
│  - Query database                   │  SQL execution
│  - Manage Lucene index              │
│  - Return entities                  │
└─────────────────────────────────────┘
    ↓ (build response)
┌─────────────────────────────────────┐
│  Mapper (Infrastructure)            │  Transform to DTOs
│  Entity → ResponseDTO               │
└─────────────────────────────────────┘
    ↓ (back to service)
┌─────────────────────────────────────┐
│  ResponseBuilder (Presentation)     │  Format HTTP response
│  - Add headers                      │
│  - JSON serialization (if needed)   │
│  - Status code                      │
└─────────────────────────────────────┘
    ↓
HTTP RESPONSE
```

---

## 4. SECURITY ARCHITECTURE

### Authentication Flow
```
Login Request
    ↓
AuthenticationProvider.authenticate(username, password)
    ↓
UserRepository.findByUsername(username)
    ↓
PasswordUtil.verify(password, stored_hash)
    ↓
Create Session → Store in session object
    ↓
Set JSESSIONID cookie (HttpOnly, Secure)
    ↓
Redirect to dashboard
```

### Authorization & Session Management
```
Every Protected Request
    ↓
AuthFilter checks:
  - HttpSession exists?
  - userid attribute set?
  - Session not expired? (TTL)
    ↓ (if fails)
  Redirect to login or return 401
    ↓ (if passes)
  Store AuthContext in request
    ↓
Controller accesses AuthContext to get user info
```

### CSRF Protection Strategy
```
GET state-changing page → Generate CSRF token → Store in session
    ↓
User submits form → Include CSRF token
    ↓
Controller validates token matches session
    ↓
Token regenerated after use (prevent token reuse)
```

---

## 5. PRODUCTION BEST PRACTICES

### Database Connection Management
```java
// OLD (❌ Don't do this):
Connection conn = DriverManager.getConnection(...);  // Creates NEW connection

// NEW (✅ Do this):
DataSource ds = ConnectionPool.getDataSource();      // Reuse from pool
Connection conn = ds.getConnection();                // 50x faster
```

### Transaction Handling
```java
// ALL database operations should be transactional:
TransactionManager tm = new TransactionManager();
try {
    tm.begin();
    repository.save(user);
    repository.updateAudit(action);
    tm.commit();
} catch (Exception e) {
    tm.rollback();
    throw new DatabaseException(e);
}
```

### Logging & Monitoring
```java
// Security events - always log:
- Login attempts (success/failure)
- Failed password attempts
- Account lockouts
- Admin actions
- Document access

// Performance events:
- Slow queries (> 1 second)
- Search execution time
- File upload time
```

### Error Handling Pattern
```java
// NEVER expose internal exceptions to client:
❌ catch (SQLException e) { response.getWriter().println(e.getMessage()); }

// DO THIS:
✅ catch (SQLException e) {
    logger.error("Database error", e);
    throw new ApplicationException("Unable to process request", ErrorCodes.DB_ERROR);
}

// Client sees:
{
  "success": false,
  "errorCode": "DB_ERROR",
  "message": "Unable to process request"
}
```

### Validation Pattern
```java
// Validate input early:
1. Syntax validation (required, format, length)
2. Business rule validation (unique username, valid role)
3. Semantic validation (specific domain rules)

// Return all errors at once (not one-by-one):
ValidationResult result = validator.validate(request);
if (!result.isValid()) {
    throw new ValidationException(result.getErrors());
}
```

---

## 6. REFACTORING STRATEGY (Phase-based, NO downtime)

### ✅ Phase 1: Foundation (Compatible with old code)
1. Create config layer
2. Create exception hierarchy
3. Create validator interfaces
4. Create DTOs for requests/responses
5. **Keep old code working** - no changes to controllers yet

### ✅ Phase 2: Security & Filters
1. Create AuthenticationProvider
2. Create SecurityFilters (upgraded from existing AuthFilter)
3. Implement session management
4. **Old code still runs** - new security layer works in parallel

### ✅ Phase 3: Repository Layer
1. Create Repository interfaces
2. Create Repository implementations (using DBUtil)
3. Extract repository logic from LuceneDb
4. **Keep LuceneDb working** - repos are new

### ✅ Phase 4: Service Layer
1. Create service interfaces
2. Create service implementations
3. Move business logic from controllers to services
4. Move business logic from LuceneDb to services
5. **Old code still works** - services are new

### ✅ Phase 5: Controller Refactoring
1. Refactor one controller at a time
2. New controller calls service layer
3. Old controller still available during refactoring
4. Test both before removing old

### ✅ Phase 6: Decommissioning
1. Remove old LuceneDb class (all logic migrated)
2. Remove old controllers (all refactored)
3. Cleanup
4. Run integration tests

---

## 7. COMMON MISTAKES TO AVOID

### ❌ MISTAKE 1: Service calls repository in loop
```java
// WRONG - N+1 queries:
for (String userId : userIds) {
    User user = userRepository.findById(userId);  // ← Separate query each time!
}

// CORRECT:
List<User> users = userRepository.findByIds(userIds);  // Single query
```

### ❌ MISTAKE 2: Mixing layers
```java
// WRONG - Controller doing repo work:
public class SearchController {
    protected void doGet(...) {
        Connection conn = DriverManager.getConnection(...);  // ← NO!
        ResultSet rs = conn.executeQuery(...);  // ← NO!
    }
}

// CORRECT:
SearchService service = ServiceFactory.getSearchService();
List<SearchResult> results = service.search(query);
```

### ❌ MISTAKE 3: No transaction rollback
```java
// WRONG:
try {
    repository.saveUser(user);
    repository.saveAudit(action);  // ← If this fails, user saved but no audit!
} catch (Exception e) {}

// CORRECT:
try {
    tm.begin();
    repository.saveUser(user);
    repository.saveAudit(action);
    tm.commit();
} catch (Exception e) {
    tm.rollback();  // ← Back to clean state
    throw new DatabaseException(e);
}
```

### ❌ MISTAKE 4: Throwing generic Exception
```java
// WRONG:
throw new Exception("Database error");  // Can't distinguish cause

// CORRECT:
throw new DatabaseException("User not found", ErrorCodes.USER_NOT_FOUND);
throw new AuthenticationException("Invalid credentials");
throw new ValidationException(errors);
```

### ❌ MISTAKE 5: Direct SQL in controller
```java
// WRONG:
String sql = "SELECT * FROM users WHERE username = '" + username + "'";  // SQL Injection!

// CORRECT:
User user = userRepository.findByUsername(username);
```

### ❌ MISTAKE 6: Magic numbers & hardcoded values
```java
// WRONG:
if (attempts >= 5) { lockAccount(); }  // What is 5?
Thread.sleep(30000);  // What is 30 seconds?

// CORRECT:
public static final int MAX_LOGIN_ATTEMPTS = 5;
public static final long ACCOUNT_LOCK_DURATION_MS = 30 * 60 * 1000;  // 30 minutes

if (attempts >= MAX_LOGIN_ATTEMPTS) { lockAccount(); }
```

### ❌ MISTAKE 7: Leaking passwords/secrets
```java
// WRONG:
logger.info("User login: " + user.getPasswordHash());  // Logs password!

// CORRECT:
logger.info("User login attempted for: " + user.getUserId());
```

### ❌ MISTAKE 8: No input validation
```java
// WRONG:
String username = request.getParameter("username");
user.setUsername(username);  // Could be null, 1000 chars, SQL injection, etc

// CORRECT:
ValidationResult result = userValidator.validate(request);
if (!result.isValid()) {
    throw new ValidationException(result.getErrors());
}
User user = mapper.requestToUser(request);
```

---

## 8. HOW TO MIGRATE YOUR SPECIFIC CODEBASE

### Step 1: Identify what's in each layer (your current code)
```
CONTROLLER LAYER:
- LoginServletController → Move login logic to AuthenticationService
- SearchController → Move search logic to SearchService
- DocumentViewController → Move to DocumentService
- etc.

DB LAYER (LuceneDb - The Giant):
- storeUser() → UserRepository.save()
- findByUsername() → UserRepository.findByUsername()
- searchByTicketId() → SearchRepository / SearchService
- globalSearch() → SearchRepository / SearchService
- All file operations → DocumentRepository / DocumentService
- All Lucene operations → LuceneIndexManager + SearchService
```

### Step 2: Create domain models (Entities)
```java
// Current User DTO becomes User entity + separate request/response DTOs
User {
    userId, name, email, passwordHash, role, isActive, ...
}
```

### Step 3: Create request/response DTOs
```java
// For controllers to receive data
LoginRequest { username, password }
LoginResponse { success, userId, message }
SearchRequest { query, type, filters }
SearchResponse { results, totalCount }
```

### Step 4: Create ValidationResult pattern
```java
// To collect all validation errors
ValidationResult {
    isValid(), 
    getErrors() → Map<String, List<String>>
}
```

### Step 5: Create Service interfaces
```java
UserService {
    User getUserById(userId)
    User authenticate(username, password)
    void createUser(userRequest)
    void updateUser(userId, userRequest)
}

SearchService {
    List<SearchResult> searchByTicketId(query, userId)
    List<SearchResult> globalSearch(query, userId)
}

DocumentService {
    void uploadDocument(file, userId)
    FileContent getDocument(docId, userId)
    void deleteDocument(docId, userId)
}
```

---

## 9. SECURITY CONSIDERATIONS

### Session Management
- Session timeout: 30 minutes of inactivity
- Regenerate session ID after login
- Use HttpOnly and Secure flags on cookies
- Store only user ID in session (not sensitive data)

### Database Security
- Use connection pool (not single connection)
- Enable SSL for database connections
- Least privilege database user
- Parameterized queries ALWAYS (PreparedStatement)

### File Upload Security
- Validate file type (whitelist, not blacklist)
- Scan uploaded files for malware (optional)
- Store outside web root
- Implement file size limits
- Sanitize filenames

### Password Security
- BCrypt with salt (never MD5 or SHA1)
- Account lockout after N failed attempts
- Password history (can't reuse recent passwords)
- Enforce password requirements

---

## 10. TESTING STRATEGY

### Unit Testing
```
Service tests (no DB): 
- UserServiceTest.testAuthenticate()
- SearchServiceTest.testValidSearch()

Validator tests:
- UserValidatorTest.testValidate()

Mapper tests:
- UserMapperTest.testDtoToEntity()
```

### Integration Testing
```
Repository tests (with test DB):
- UserRepositoryTest.testFindByUsername()
- SearchRepositoryTest.testSearch()

Filter tests:
- AuthFilterTest.testUnauthorizedAccess()
```

### End-to-End Testing
```
Full servlet tests:
- Login → Dashboard entire flow
- Search workflow
- Document upload workflow
```

---

## NEXT STEPS

1. Start with **Phase 1** (Config + Exceptions + DTOs)
2. Review and test each phase
3. Once foundation solid, move to **Phase 2** (Security)
4. Then **Phase 3-5** (Services & DAOs)
5. Migration happens gradually, no big bang refactor
6. Old code coexists with new code during transition

This approach maintains 99.9% uptime during refactoring! 🚀

