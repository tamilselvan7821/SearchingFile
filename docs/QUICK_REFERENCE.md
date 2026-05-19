# Quick Reference & Common Q&A

## File Organization Quick Reference

### Where does X go?

| Task | File Location |
|------|---|
| Parse HTTP parameter | `RequestParser.getStringParameter()` |
| Format HTTP response | `ResponseBuilder.sendJsonSuccess()` |
| Validate user input | `LoginRequestValidator.validate()` |
| Hash password | `PasswordUtil.hashPassword()` |
| Check if user exists | `UserRepository.findByUsername()` |
| Authenticate user | `AuthenticationService.authenticate()` |
| Check session valid | `AuthenticationFilter` |
| Database query | `UserRepositoryImpl.findByUserId()` |
| Business logic | `AuthenticationServiceImpl` |
| Configuration value | `ApplicationProperties.DB_URL` |
| Constant | `Constants.ROLE_ADMIN` |
| Domain exception | `throw new AuthenticationException()` |
| Security headers | `ResponseBuilder.addSecurityHeaders()` |

---

## Common Tasks & Solutions

### Task 1: Add New User

```java
// Service layer
public void createUser(CreateUserRequest request) {
    // 1. Validate
    ValidationResult result = CreateUserValidator.validate(request);
    if (!result.isValid()) {
        throw new ValidationException(...);
    }
    
    // 2. Check not exists
    User existing = userRepository.findByUsername(request.getUsername());
    if (existing != null) {
        throw new ApplicationException("Username already exists", "DUPLICATE_USER");
    }
    
    // 3. Create & save
    User user = new User(generateUserId(), request.getUsername(), request.getEmail(), "user");
    user.setPasswordHash(PasswordUtil.hashPassword(request.getPassword()));
    userRepository.save(user);
}
```

### Task 2: Implement New Servlet

```java
public class MyNewServlet extends HttpServlet {
    
    private MyService service;
    
    @Override
    public void init() throws ServletException {
        this.service = ServiceFactory.getMyService();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        ResponseBuilder.addSecurityHeaders(response);
        
        try {
            // 1. Parse
            String param = RequestParser.getStringParameter(request, "param");
            
            // 2. Validate
            ValidationResult result = MyValidator.validate(param);
            if (!result.isValid()) {
                ResponseBuilder.sendJsonError(response, 400, ..., ...);
                return;
            }
            
            // 3. Process (call service)
            MyResponse result = service.doSomething(param);
            
            // 4. Return
            ResponseBuilder.sendJsonSuccess(response, ApiResponse.success(result));
            
        } catch (ApplicationException e) {
            ResponseBuilder.sendJsonError(response, 400, e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            getServletContext().log("Error", e);
            ResponseBuilder.sendJsonError(response, 500, "Internal error", "ERROR");
        }
    }
}
```

### Task 3: Add New Repository Method

```java
// Interface
public interface UserRepository {
    List<User> findAllInDepartment(String department) throws DatabaseException;
}

// Implementation
@Override
public List<User> findAllInDepartment(String department) throws DatabaseException {
    String sql = "SELECT * FROM users WHERE department = ? ORDER BY username";
    
    try {
        Connection conn = DBUtil.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, department);
        
        ResultSet rs = stmt.executeQuery();
        List<User> users = new ArrayList<>();
        
        while (rs.next()) {
            users.add(mapResultSetToUser(rs));
        }
        
        return users;
    } catch (SQLException e) {
        throw new DatabaseException("Error fetching users by department", e);
    }
}
```

### Task 4: Add New Service

```java
// 1. Create interface
public interface ReportService {
    ReportData generateReport(ReportRequest request);
}

// 2. Create implementation
public class ReportServiceImpl implements ReportService {
    private final ReportRepository reportRepository;
    
    public ReportServiceImpl(ReportRepository repository) {
        this.reportRepository = repository;
    }
    
    @Override
    public ReportData generateReport(ReportRequest request) {
        // Business logic here
    }
}

// 3. Add to ServiceFactory
public static synchronized ReportService getReportService() {
    if (reportService == null) {
        reportService = new ReportServiceImpl(new ReportRepositoryImpl());
    }
    return reportService;
}

// 4. Use in servlet
ReportService service = ServiceFactory.getReportService();
ReportData data = service.generateReport(request);
```

---

## Architecture Decision: When to Use What?

### Transaction Needed?
```
YES → Use TransactionManager in repository
NO  → Direct SQL execution is fine
```

### Need to Call Multiple Repositories?
```
YES → Call from Service layer
NO  → Can call directly from servlet
```

### Complex Business Logic?
```
YES → Create Service layer
NO  → Can do in servlet (simple servlet actions)
```

### Reusable Utility?
```
YES → Create in common/util/
NO  → Keep in servlet
```

### Configuration Value?
```
YES → Add to ApplicationProperties.java
NO  → Use Constants.java for fixed values
```

---

## Performance Optimization Tips

### Problem: Slow Search
```
Solution 1: Add database index on search column
Solution 2: Limit results with pagination
Solution 3: Cache search results (with TTL)
Solution 4: Use Lucene for full-text instead of LIKE
```

### Problem: Too Many Database Connections
```
Solution: Use connection pooling (HikariCP)
Old: new Connection per request
New: Reuse from pool
```

### Problem: N+1 Query Issue
```
❌ for (String userId : userIds) {
    User user = userRepository.findByUserId(userId);  // Query in loop!
}

✅ List<User> users = userRepository.findByIds(userIds);  // Single query
```

### Problem: Large Response Times
```
Solution 1: Add caching layer
Solution 2: Use pagination
Solution 3: Async processing
Solution 4: Database query optimization
```

---

## Debugging Common Issues

### Issue: "NullPointerException in servlet"
```
Cause: User ID not in session
Fix: Check AuthenticationFilter is active in web.xml
```

### Issue: "No such table: users"
```
Cause: Database schema not created
Fix: Run schema migration SQL from resources/
```

### Issue: "Database connection refused"
```
Cause: MySQL not running or credentials wrong
Fix: Check ApplicationProperties or DBUtil
```

### Issue: "Session expires too quickly"
```
Cause: SESSION_TIMEOUT_MS in filter too short
Fix: Check ApplicationProperties.SESSION_TIMEOUT_MINUTES
```

### Issue: "Password verification fails"
```
Cause: Old passwords (plain text) in database
Fix: Run migration to hash existing passwords
```

---

## Migration Checklist

Before switching from old code to new:

### Functionality
- [ ] Login works
- [ ] Search works
- [ ] File upload works
- [ ] Logout works
- [ ] Session management works

### Security
- [ ] Password hashing (BCrypt, not plain text)
- [ ] Account lockout after failed attempts
- [ ] Session token validation
- [ ] Security headers present
- [ ] No sensitive data in logs

### Performance
- [ ] Page load time acceptable
- [ ] No N+1 queries
- [ ] Connection pooling working
- [ ] No memory leaks

### Data
- [ ] No data loss during migration
- [ ] Audit logs complete
- [ ] User permissions preserved

---

## FAQ

### Q: Can I run old and new code together?
A: Yes! New servlets can have different URL mappings:
```
Old: /login (old servlet)
New: /login-new (new servlet)
Then switch URL mappings when ready
```

### Q: How to test without database?
A: Use Mockito to mock repositories:
```java
UserRepository mockRepo = mock(UserRepository.class);
when(mockRepo.findByUsername("user")).thenReturn(user);
```

### Q: How to handle passwords that were stored in plain text?
A: Create migration script:
```java
for (User user : allUsers) {
    String newHash = PasswordUtil.hashPassword(user.getPlainTextPassword());
    userRepository.updatePasswordHash(user.getId(), newHash);
}
```

### Q: What if I need to change database schema?
A: Use migration scripts:
```sql
ALTER TABLE users ADD COLUMN new_field VARCHAR(100);
```

### Q: How to add logging?
A: Use SLF4J (already in pom.xml):
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

private static final Logger logger = LoggerFactory.getLogger(MyClass.class);
logger.info("User {} logged in", userId);
logger.error("Database error", exception);
```

### Q: How to add email confirmation for new users?
A: Create new service:
```java
EmailService.sendVerificationEmail(user.getEmail(), verificationToken);
// Verify token when user clicks link
```

### Q: Can I add API versioning?
A: Yes, in URL pattern:
```
/api/v1/login
/api/v2/login
```

### Q: How to handle file uploads securely?
A: Create DocumentService:
```java
public void uploadDocument(File file, String userId) {
    // 1. Validate file size
    // 2. Validate file type (whitelist)
    // 3. Scan for malware
    // 4. Store outside web root
    // 5. Log upload
}
```

---

## Phase Completion Timeline

| Phase | Duration | Deliverables |
|-------|----------|---|
| Configuration | 2-3 days | Config classes, exceptions, DTOs |
| Services | 3-4 days | Service interfaces & implementations |
| Repositories | 3-4 days | Repository interfaces & SQL |
| Servlets | 3-4 days | Refactored controllers |
| Security | 2-3 days | Filters, auth context |
| Testing | 5-7 days | Unit + integration tests |
| Migration | 3-5 days | Switch to new code |
| Optimization | 3-5 days | Performance tuning |

**Total: 4-6 weeks** from start to production (if part-time)

---

## References

### Design Patterns Used
- **Repository Pattern**: Abstraction over data access
- **Service Locator**: ServiceFactory for dependency discovery
- **DTO Pattern**: Data transfer between layers
- **Filter Pattern**: Security middleware
- **DAO Pattern**: Data access objects (repositories)

### SOLID Principles
- **S**ingle Responsibility: Each class has one job
- **O**pen/Closed: Open for extension, closed for modification
- **L**iskov Substitution: Implementations swap seamlessly
- **I**nterface Segregation: Small focused interfaces
- **D**ependency Inversion: Depend on abstractions, not concrete classes

### Related Concepts
- Entity vs DTO
- Layered architecture
- Separation of concerns
- Clean code principles
- Enterprise patterns

