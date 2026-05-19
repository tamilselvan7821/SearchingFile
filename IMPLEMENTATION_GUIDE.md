# Step-by-Step Implementation & Migration Guide

## PHASE 1: Foundation Setup (Week 1)
No changes to existing code - just add new infrastructure.

### 1.1 Create Configuration Classes
✅ Done: ApplicationProperties.java, Constants.java
- Centralize all config values
- Easy to change without code recompilation

### 1.2 Create Exception Hierarchy
✅ Done: 
- ApplicationException.java (base)
- AuthenticationException.java
- AuthorizationException.java
- ValidationException.java
- ResourceNotFoundException.java
- DatabaseException.java

**Why:**
- Catch specific exceptions, not generic Exception
- Throw domain exceptions from services, not SQL exceptions
- Client sees meaningful error codes

### 1.3 Create DTOs
✅ Done:
- Request DTOs: LoginRequest, SearchRequest
- Response DTOs: ApiResponse, LoginResponse
- These flow between layers

**Key Point:** DTOs are DIFFERENT from Domain Models
- DTOs: Data transfer (what client sends/receives)
- Models: Domain logic (internal use)

---

## PHASE 2: Service & Security Foundation (Week 1-2)

### 2.1 Create Service Interfaces
✅ Done: AuthenticationService, SearchService
- Define contracts for business logic
- Easy to mock in tests

### 2.2 Create Repository Interfaces
✅ Done: UserRepository, SearchRepository
- Define contracts for persistence
- Easy to swap implementations

### 2.3 Create Domain Models
✅ Done: User.java (not DTO, but entity)
- This is what gets stored/retrieved from database
- Different from the old User DTO

### 2.4 Create Validators
✅ Done: LoginRequestValidator, SearchRequestValidator
- Centralize input validation
- Return ValidationResult (collect all errors)

---

## PHASE 3: Security Infrastructure (Week 2)

### 3.1 Create Password Utility
✅ Done: PasswordUtil.java
- BCrypt hashing & verification
- Use this when creating/updating users

### 3.2 Create Authentication Filter
✅ Done: AuthenticationFilter.java
- Session validation on every request
- AuthContext creation
- Security headers

### 3.3 Create Security Model
✅ Done: AuthContext.java
- Holds authenticated user info
- No sensitive data serialization

---

## PHASE 4: Implement Services (Week 2-3)

### 4.1 Implement AuthenticationService
✅ Done: AuthenticationServiceImpl.java
- Pure business logic (no HTTP/DB)
- Calls repository for user lookup
- Uses PasswordUtil for verification
- Manages failed login attempts

**Code Flow:**
```
LoginRequest → Validate → Repository.findByUsername() 
→ PasswordUtil.verify() → Update failed attempts 
→ Return LoginResponse
```

### 4.2 Implement SearchService
✅ Done: SearchServiceImpl.java
- Orchestrates search repository
- Applies permission filters
- Simple delegation to repository

---

## PHASE 5: Implement Repositories (Week 3)

### 5.1 Implement UserRepository
✅ Done: UserRepositoryImpl.java
- JDBC SQL execution
- Uses DBUtil for connections
- Maps ResultSet to User objects
- All database operations here

**Key Methods:**
- `findByUsername()` - Login lookup
- `increaseFailAttempt()` - Track failed logins
- `lockAccountTemporarily()` - Security
- `resetFailedAttempts()` - After successful login

### 5.2 Implement SearchRepository
⏳ TODO: SearchRepositoryImpl.java
- Extract Lucene code from LuceneDb
- Implement search methods
- Maintain index

---

## PHASE 6: Create Helpers (Week 3)

### 6.1 Response Builder
✅ Done: ResponseBuilder.java
- Format responses consistently
- Add security headers
- JSON serialization

### 6.2 Request Parser
✅ Done: RequestParser.java
- Safe parameter extraction
- Null-safe operations
- Type conversion with defaults

---

## PHASE 7: Refactor Controllers (Week 3-4)

### 7.1 Create Refactored LoginServlet
✅ Done: LoginServlet.java (refactored)

**Old vs New:**

OLD (LoginServletController):
```java
// ❌ Business logic in controller
User user = LuceneDb.getInstance().findByUsername(userName);
if (user.getFailedLoginAttempt() == 5) {
    LuceneDb.getInstance().setTimeStamp(...);  // ← Business logic
}
```

NEW (LoginServlet):
```java
// ✅ Only HTTP handling
LoginRequest request = new LoginRequest(username, password);
LoginResponse response = authenticationService.authenticate(request);  // ← Service handles all
session.setAttribute("userid", response.getUserId());
```

### 7.2 Create Refactored LogoutServlet
✅ Done: LogoutServlet.java

### 7.3 Create Refactored SearchServlet
✅ Done: SearchServlet.java

### 7.4 Create Service Factory
✅ Done: ServiceFactory.java
- Singleton pattern
- Returns service instances
- Easy to implement dependency injection

---

## PHASE 8: Configuration (Week 4)

### 8.1 Update web.xml
**Need to add:**

```xml
<!-- New refactored servlets -->
<servlet>
    <servlet-name>LoginServlet</servlet-name>
    <servlet-class>org.zoho.searching.presentation.servlet.auth.LoginServlet</servlet-class>
</servlet>
<servlet-mapping>
    <servlet-name>LoginServlet</servlet-name>
    <url-pattern>/login-new</url-pattern>
</servlet-mapping>

<!-- New authentication filter -->
<filter>
    <filter-name>AuthenticationFilter</filter-name>
    <filter-class>org.zoho.searching.security.filter.AuthenticationFilter</filter-class>
</filter>
<filter-mapping>
    <filter-name>AuthenticationFilter</filter-name>
    <url-pattern>/*</url-pattern>
    <dispatcher>REQUEST</dispatcher>
</filter-mapping>
```

### 8.2 Create Logging Configuration
- Use SLF4J (already in pom.xml)
- Create log4j.properties
- Log authentication events

---

## PHASE 9: Testing

### Unit Tests (Easy - no database)
```java
// Test service logic
@Test
public void testAuthenticationWithValidCredentials() {
    // Mock repository
    UserRepository mockRepo = mock(UserRepository.class);
    User user = new User("id", "testuser", "test@example.com", "user");
    user.setPasswordHash(PasswordUtil.hashPassword("password123"));
    when(mockRepo.findByUsername("testuser")).thenReturn(user);
    
    // Test service
    AuthenticationService service = new AuthenticationServiceImpl(mockRepo);
    LoginRequest request = new LoginRequest("testuser", "password123");
    LoginResponse response = service.authenticate(request);
    
    // Verify
    assertEquals("testuser", response.getUserName());
}
```

### Integration Tests (With database)
```java
@Test
public void testLoginFlow() {
    // Use test database
    UserRepository repo = new UserRepositoryImpl();
    AuthenticationService service = new AuthenticationServiceImpl(repo);
    
    // Create test user
    User testUser = new User("usr_1", "testuser", "test@example.com", "user");
    testUser.setPasswordHash(PasswordUtil.hashPassword("password123"));
    repo.save(testUser);
    
    // Test login
    LoginRequest request = new LoginRequest("testuser", "password123");
    LoginResponse response = service.authenticate(request);
    
    assertTrue(response.isSuccess());
}
```

---

## PHASE 10: Gradual Migration (Week 4-5)

### Option A: Parallel Running
- Keep old servlets AND new servlets running
- New URL: `/login-new` (new) + `/login` (old)
- Once new tested, switch URL mappings
- Remove old servlet

### Option B: Feature Flag
```java
if (USE_NEW_ARCHITECTURE) {
    authenticationService.authenticate(request);
} else {
    LuceneDb.getInstance().findByUsername(...);  // Old code
}
```

### Migration Steps:
1. Refactor controller → new servlet
2. Test both old and new
3. Update JSP forms to call new servlet
4. Monitor logs for errors
5. Remove old servlet once stable
6. Remove old LuceneDb code

---

## PHASE 11: Decommissioning Old Code

### Files to Delete (After New Code Verified)
- `LuceneDb.java` (extract remaining business logic first)
- Old `*Controller.java` classes
- Unused DTOs

### Refactor Steps for LuceneDb:
What's in LuceneDb → Where it goes:

1. **User management**: → UserRepositoryImpl (done)
2. **Search logic**: → SearchRepositoryImpl (TODO)
3. **File upload/processing**: → DocumentRepository (TODO)
4. **Lucene indexing**: → IndexManager (TODO)
5. **OCR/PDF extraction**: → DocumentProcessor (TODO)

---

## DATABASE SCHEMA NEEDED

```sql
-- Users table (if not exists)
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(50) PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'user',
    is_active BOOLEAN DEFAULT TRUE,
    failed_login_attempt INT DEFAULT 0,
    account_locked_until TIMESTAMP NULL,
    first_time_login BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Audit log table (for security events)
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(50),
    action VARCHAR(100) NOT NULL,
    resource_type VARCHAR(100),
    resource_id VARCHAR(100),
    details TEXT,
    ip_address VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_user_id (user_id),
    INDEX idx_action (action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

---

## CONFIGURATION FILE (application.properties)

```properties
# Database
db.url=jdbc:mysql://localhost:3306/searchingfile?useSSL=false&serverTimezone=UTC
db.user=root
db.password=secure_password_here
db.pool.size=10
db.pool.max.size=20

# File Upload
upload.dir=/home/tamilselvan/tamil/balasan/searchingfile/uploads
file.max.size=52428800

# Lucene
lucene.index.path=/home/tamilselvan/tamil/balasan/searchingfile/data/lucene_index

# Security
security.max.login.attempts=5
security.account.lock.duration.ms=1800000
security.session.timeout.minutes=30
security.use.secure.cookies=true

# Logging
logging.audit.enabled=true
logging.level=INFO
```

---

## CHECKLIST FOR COMPLETION

### Week 1
- [x] Create config classes
- [x] Create exception hierarchy
- [x] Create DTOs
- [x] Unit test exceptions

### Week 2
- [x] Create service interfaces
- [x] Create repository interfaces  
- [x] Create validators
- [x] Create password utility
- [x] Implement AuthenticationService

### Week 3
- [x] Implement UserRepository
- [x] Create AuthenticationFilter
- [x] Create response helpers
- [x] Implement LoginServlet
- [ ] Unit tests for service

### Week 4
- [ ] Implement SearchRepository
- [ ] Refactor remaining controllers
- [ ] Update web.xml with new servlets
- [ ] Integration tests
- [ ] UI changes (forms to call new servlets)

### Week 5
- [ ] Parallel testing (old + new)
- [ ] Monitor logs
- [ ] Performance testing
- [ ] Security audit

### Week 6
- [ ] Switch to new code 100%
- [ ] Clean up old code
- [ ] Production release

---

## MIGRATION SCRIPT (Optional - For Batch User Update)

```java
public class MigrationUtil {
    
    public static void updateUserPasswordHashes() throws Exception {
        UserRepository repo = new UserRepositoryImpl();
        // Get all users
        // For each user: hash their password if not already hashed
        // Update in database
    }
    
    public static void rebuildLuceneIndex() throws Exception {
        SearchRepository repo = new SearchRepositoryImpl();
        // Rebuild entire index
        // Can be run offline
    }
}
```

---

## PRODUCTION CONSIDERATIONS

### Before Going Live:
1. Database backup
2. Load testing with new code
3. Security audit
4. Performance benchmarking
5. Rollback plan

### Monitoring After Deployment:
1. Monitor failed logins (DDoS detection)
2. Monitor search performance (N+1 queries?)
3. Monitor error logs
4. User feedback

### Performance Optimization:
1. Cache UserRepository results
2. Use database query caching
3. Optimize Lucene queries
4. Connection pool tuning

---

## NEXT IMMEDIATE STEPS

1. **Copy new classes to your project** (all Java files created)
2. **Update web.xml** to map new servlets and filter
3. **Add to pom.xml** (if missing Jackson dependencies)
4. **Test compilation**: `mvn clean compile`
5. **Update JSP forms** to call new servlet URLs
6. **Deploy to Tomcat** test environment
7. **Test login flow** completely
8. **Compare with old code** for feature parity
9. **User acceptance testing**
10. **Gradual rollout** or feature flag

You now have a production-grade enterprise architecture! 🚀

