# Unit & Integration Testing Guide

## Testing Philosophy
- **Unit Tests**: Test business logic in isolation (mock repositories)
- **Integration Tests**: Test with real database
- **End-to-End Tests**: Test complete user workflows

---

## UNIT TESTS

### Test 1: AuthenticationService - Valid Login

```java
package org.zoho.searching.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.zoho.searching.application.service.impl.AuthenticationServiceImpl;
import org.zoho.searching.common.dto.request.LoginRequest;
import org.zoho.searching.common.dto.response.LoginResponse;
import org.zoho.searching.common.exception.AuthenticationException;
import org.zoho.searching.common.model.User;
import org.zoho.searching.common.security.PasswordUtil;
import org.zoho.searching.infrastructure.repository.UserRepository;

public class AuthenticationServiceTest {

    private AuthenticationService authService;
    private UserRepository mockUserRepository;

    @BeforeEach
    public void setUp() {
        // Create mock repository
        mockUserRepository = mock(UserRepository.class);
        
        // Inject mock into service
        authService = new AuthenticationServiceImpl(mockUserRepository);
    }

    @Test
    public void testAuthenticateWithValidCredentials() throws Exception {
        // ARRANGE
        String rawPassword = "password123";
        User mockUser = new User("usr_1", "testuser", "test@example.com", "user");
        mockUser.setPasswordHash(PasswordUtil.hashPassword(rawPassword));
        mockUser.setActive(true);
        mockUser.setFailedLoginAttempt(0);
        
        when(mockUserRepository.findByUsername("testuser")).thenReturn(mockUser);

        // ACT
        LoginRequest request = new LoginRequest("testuser", rawPassword);
        LoginResponse response = authService.authenticate(request);

        // ASSERT
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("usr_1", response.getUserId());
        assertEquals("testuser", response.getUserName());
        
        // Verify repository was called
        verify(mockUserRepository, times(1)).findByUsername("testuser");
        verify(mockUserRepository, times(1)).resetFailedAttempts("usr_1");
    }

    @Test
    public void testAuthenticateWithInvalidPassword() throws Exception {
        // ARRANGE
        User mockUser = new User("usr_1", "testuser", "test@example.com", "user");
        mockUser.setPasswordHash(PasswordUtil.hashPassword("correctPassword"));
        mockUser.setActive(true);
        mockUser.setFailedLoginAttempt(0);
        
        when(mockUserRepository.findByUsername("testuser")).thenReturn(mockUser);

        // ACT & ASSERT
        LoginRequest request = new LoginRequest("testuser", "wrongPassword");
        
        assertThrows(AuthenticationException.class, () -> {
            authService.authenticate(request);
        });
        
        // Verify failed attempt was recorded
        verify(mockUserRepository, times(1)).increaseFailAttempt("usr_1", 1);
    }

    @Test
    public void testAuthenticateWithNonexistentUser() throws Exception {
        // ARRANGE
        when(mockUserRepository.findByUsername("nonexistent")).thenReturn(null);

        // ACT & ASSERT
        LoginRequest request = new LoginRequest("nonexistent", "password");
        
        assertThrows(AuthenticationException.class, () -> {
            authService.authenticate(request);
        });
    }

    @Test
    public void testAuthenticateWithInactiveAccount() throws Exception {
        // ARRANGE
        User mockUser = new User("usr_1", "testuser", "test@example.com", "user");
        mockUser.setPasswordHash(PasswordUtil.hashPassword("password123"));
        mockUser.setActive(false);  // Blocked account
        
        when(mockUserRepository.findByUsername("testuser")).thenReturn(mockUser);

        // ACT & ASSERT
        LoginRequest request = new LoginRequest("testuser", "password123");
        
        assertThrows(AuthenticationException.class, () -> {
            authService.authenticate(request);
        });
    }

    @Test
    public void testAccountLockoutAfterFailedAttempts() throws Exception {
        // ARRANGE
        User mockUser = new User("usr_1", "testuser", "test@example.com", "user");
        mockUser.setPasswordHash(PasswordUtil.hashPassword("correctPassword"));
        mockUser.setActive(true);
        mockUser.setFailedLoginAttempt(4);  // Next attempt locks
        
        when(mockUserRepository.findByUsername("testuser")).thenReturn(mockUser);

        // ACT & ASSERT
        LoginRequest request = new LoginRequest("testuser", "wrongPassword");
        
        assertThrows(AuthenticationException.class, () -> {
            authService.authenticate(request);
        });
        
        // Verify account was locked
        verify(mockUserRepository, times(1)).lockAccountTemporarily(eq("usr_1"), any());
    }
}
```

### Test 2: LoginRequestValidator

```java
package org.zoho.searching.common.validation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.zoho.searching.common.dto.request.LoginRequest;

public class LoginRequestValidatorTest {

    @Test
    public void testValidRequest() {
        LoginRequest request = new LoginRequest("testuser", "password123");
        ValidationResult result = LoginRequestValidator.validate(request);
        
        assertTrue(result.isValid());
    }

    @Test
    public void testMissingUsername() {
        LoginRequest request = new LoginRequest(null, "password123");
        ValidationResult result = LoginRequestValidator.validate(request);
        
        assertFalse(result.isValid());
        assertTrue(result.hasErrors("username"));
    }

    @Test
    public void testMissingPassword() {
        LoginRequest request = new LoginRequest("testuser", null);
        ValidationResult result = LoginRequestValidator.validate(request);
        
        assertFalse(result.isValid());
        assertTrue(result.hasErrors("password"));
    }

    @Test
    public void testPasswordTooShort() {
        LoginRequest request = new LoginRequest("testuser", "short");
        ValidationResult result = LoginRequestValidator.validate(request);
        
        assertFalse(result.isValid());
        assertTrue(result.hasErrors("password"));
    }

    @Test
    public void testUsernameTooLong() {
        String longUsername = "a".repeat(256);
        LoginRequest request = new LoginRequest(longUsername, "password123");
        ValidationResult result = LoginRequestValidator.validate(request);
        
        assertFalse(result.isValid());
        assertTrue(result.hasErrors("username"));
    }

    @Test
    public void testInvalidUsernameCharacters() {
        LoginRequest request = new LoginRequest("test@user!", "password123");
        ValidationResult result = LoginRequestValidator.validate(request);
        
        assertFalse(result.isValid());
        assertTrue(result.hasErrors("username"));
    }

    @Test
    public void testMultipleErrors() {
        LoginRequest request = new LoginRequest(null, null);
        ValidationResult result = LoginRequestValidator.validate(request);
        
        assertFalse(result.isValid());
        assertEquals(2, result.getAllErrors().size());
    }
}
```

### Test 3: PasswordUtil

```java
package org.zoho.searching.common.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilTest {

    @Test
    public void testHashPassword() {
        String password = "mySecurePassword123";
        String hash = PasswordUtil.hashPassword(password);
        
        assertNotNull(hash);
        assertNotEquals(password, hash);  // Should not be plain text
        assertTrue(hash.startsWith("$2"));  // BCrypt format
    }

    @Test
    public void testVerifyPasswordCorrect() {
        String password = "mySecurePassword123";
        String hash = PasswordUtil.hashPassword(password);
        
        boolean matches = PasswordUtil.verifyPassword(password, hash);
        assertTrue(matches);
    }

    @Test
    public void testVerifyPasswordIncorrect() {
        String password = "mySecurePassword123";
        String hash = PasswordUtil.hashPassword(password);
        
        boolean matches = PasswordUtil.verifyPassword("wrongPassword", hash);
        assertFalse(matches);
    }

    @Test
    public void testHashPasswordUnique() {
        String password = "samePassword";
        String hash1 = PasswordUtil.hashPassword(password);
        String hash2 = PasswordUtil.hashPassword(password);
        
        assertNotEquals(hash1, hash2);  // BCrypt uses random salt
        assertTrue(PasswordUtil.verifyPassword(password, hash1));
        assertTrue(PasswordUtil.verifyPassword(password, hash2));
    }
}
```

---

## INTEGRATION TESTS

### Test 1: AuthenticationService with Real Database

```java
package org.zoho.searching.application.service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import org.zoho.searching.application.service.impl.AuthenticationServiceImpl;
import org.zoho.searching.common.dto.request.LoginRequest;
import org.zoho.searching.common.dto.response.LoginResponse;
import org.zoho.searching.common.exception.AuthenticationException;
import org.zoho.searching.common.model.User;
import org.zoho.searching.common.security.PasswordUtil;
import org.zoho.searching.infrastructure.repository.UserRepository;
import org.zoho.searching.infrastructure.repository.impl.UserRepositoryImpl;

/**
 * Integration test - requires test database!
 * Run ONLY with test database to avoid corrupting production data.
 */
@DisplayName("AuthenticationService Integration Tests")
public class AuthenticationServiceIntegrationTest {

    private AuthenticationService authService;
    private UserRepository userRepository;
    private static final String TEST_USER_ID = "test_usr_" + System.currentTimeMillis();

    @BeforeEach
    public void setUp() throws Exception {
        // Use real repository (with test database)
        userRepository = new UserRepositoryImpl();
        authService = new AuthenticationServiceImpl(userRepository);
        
        // Create test user
        User testUser = new User(TEST_USER_ID, "integrationTestUser", "test@integration.com", "user");
        testUser.setPasswordHash(PasswordUtil.hashPassword("testPassword123"));
        testUser.setActive(true);
        testUser.setFailedLoginAttempt(0);
        
        userRepository.save(testUser);
    }

    @AfterEach
    public void tearDown() throws Exception {
        // Clean up test data (optional)
        try {
            // Delete test user from database
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }

    @Test
    public void testCompleteLoginFlow() throws Exception {
        // ACT
        LoginRequest request = new LoginRequest("integrationTestUser", "testPassword123");
        LoginResponse response = authService.authenticate(request);

        // ASSERT
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("integrationTestUser", response.getUserName());
        
        // Verify failed attempts are reset
        User user = userRepository.findByUserId(TEST_USER_ID);
        assertEquals(0, user.getFailedLoginAttempt());
    }

    @Test
    public void testFailedLoginIncrementsCounter() throws Exception {
        // First failed attempt
        LoginRequest request1 = new LoginRequest("integrationTestUser", "wrongPassword");
        assertThrows(AuthenticationException.class, () -> authService.authenticate(request1));
        
        // Check counter incremented
        User user = userRepository.findByUserId(TEST_USER_ID);
        assertEquals(1, user.getFailedLoginAttempt());
        
        // Second failed attempt
        assertThrows(AuthenticationException.class, () -> authService.authenticate(request1));
        user = userRepository.findByUserId(TEST_USER_ID);
        assertEquals(2, user.getFailedLoginAttempt());
    }
}
```

---

## END-TO-END TESTS

### Selenium Test (Browser Automation)

```java
package org.zoho.searching.presentation.servlet.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

public class LoginFlowE2ETest {

    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl = "http://localhost:8080/searchingfile";

    @BeforeEach
    public void setUp() {
        // Download ChromeDriver from: https://chromedriver.chromium.org/
        System.setProperty("webdriver.chrome.driver", "/path/to/chromedriver");
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, 10);
    }

    @Test
    public void testSuccessfulLogin() {
        // Navigate to login page
        driver.get(baseUrl + "/index.jsp");
        
        // Fill login form
        driver.findElement(By.id("username")).sendKeys("testuser");
        driver.findElement(By.id("password")).sendKeys("testPassword123");
        
        // Submit form
        driver.findElement(By.id("loginBtn")).click();
        
        // Wait for redirect to dashboard
        wait.until(ExpectedConditions.urlContains("/dashboard.jsp"));
        
        // Verify dashboard is loaded
        assertTrue(driver.getCurrentUrl().contains("/dashboard.jsp"));
    }

    @Test
    public void testFailedLoginShowsError() {
        driver.get(baseUrl + "/index.jsp");
        
        driver.findElement(By.id("username")).sendKeys("testuser");
        driver.findElement(By.id("password")).sendKeys("wrongPassword");
        driver.findElement(By.id("loginBtn")).click();
        
        // Wait for error message
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("errorMessage")));
        
        // Verify error is shown
        String errorText = driver.findElement(By.id("errorMessage")).getText();
        assertTrue(errorText.contains("Invalid username or password"));
    }

    @Test
    public void testLogout() {
        // Successful login first
        testSuccessfulLogin();
        
        // Click logout button
        driver.findElement(By.id("logoutBtn")).click();
        
        // Wait for redirect to login
        wait.until(ExpectedConditions.urlContains("/index.jsp"));
        
        // Verify we're back at login page
        assertTrue(driver.getCurrentUrl().contains("/index.jsp"));
    }
}
```

---

## Running Tests

### Maven Command
```bash
# Run all tests
mvn clean test

# Run specific test class
mvn test -Dtest=AuthenticationServiceTest

# Run specific test method
mvn test -Dtest=AuthenticationServiceTest#testAuthenticateWithValidCredentials

# Skip tests during build
mvn clean package -DskipTests
```

### IDE (IntelliJ IDEA)
1. Right-click test class → "Run Tests"
2. Run → Edit Configurations → Create Maven configuration with `clean test`

---

## Test Coverage

### Ideal Coverage:
- **Service Layer**: 90%+
- **Validator Layer**: 95%+
- **Repository Layer**: 80% (some DB-specific code)
- **Servlet Controllers**: 70% (HTTP handling is hard to test)

### Generate Coverage Report:
```bash
mvn clean test jacoco:report
# Report at: target/site/jacoco/index.html
```

---

## Key Testing Principles

1. **Unit Tests First** - Test business logic in isolation
2. **Mock External Dependencies** - Don't hit database in unit tests
3. **Integration Tests Second** - Test with real database but isolated
4. **E2E Tests Last** - Only for critical flows
5. **Test Success & Failure Paths** - Both happy and sad paths
6. **Use Descriptive Names** - `testAuthenticateWithValidCredentials()` not `test1()`
7. **Arrange-Act-Assert** - Clear test structure
8. **One Assertion Per Test** (usually) - Easier to debug failures

---

## Debugging Failed Tests

### Common Issues:

1. **DatabaseException in UserRepository**
   - Check database connection in DBUtil
   - Verify test database exists
   - Check SQL syntax

2. **NullPointerException in Service**
   - Mock might not be set up correctly
   - Verify `when().thenReturn()` statement
   - Check null safety

3. **Timeout in E2E Tests**
   - Increase WebDriverWait timeout
   - Check if application is running
   - Verify element IDs in JSP match test

---

## Next Steps
1. Add pom.xml dependencies for JUnit 5, Mockito, Selenium
2. Create test database with sample data
3. Run unit tests locally
4. Run integration tests on CI/CD pipeline
5. Monitor test coverage on each commit

