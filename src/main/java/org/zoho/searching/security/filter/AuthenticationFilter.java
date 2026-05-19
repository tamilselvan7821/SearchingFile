package org.zoho.searching.security.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.zoho.searching.config.Constants;
import org.zoho.searching.security.model.AuthContext;

import java.io.IOException;
import java.util.*;

/**
 * UPGRADED Authentication & Authorization Filter
 *
 * Replaces the old AuthFilter with enterprise-grade security:
 * - Session validation on every request
 * - Request-scoped AuthContext for easy access
 * - Proper role-based authorization
 * - AJAX request detection
 * - Security headers
 * - Audit logging hooks
 *
 * URL Rules:
 * Public: /index.jsp, /login, /logout
 * Protected: /dashboard.jsp, /search, /admin (requires admin role)
 *
 * Request Flow:
 * 1. Check if URL is public → allow
 * 2. Check session exists → if not, redirect/401
 * 3. Check session not expired → if expired, invalidate & redirect
 * 4. Build AuthContext and store in request
 * 5. Pass to servlet
 * 6. On response, add security headers
 */
public class AuthenticationFilter implements Filter {

    // URLs that don't require authentication
    private static final Set<String> PUBLIC_URLS = new HashSet<>(Arrays.asList(
        "/", "/index.jsp", "/login", "/logout",
        "/css/", "/js/", "/images/"
    ));

    // URLs that require admin role
    private static final Set<String> ADMIN_URLS = new HashSet<>(Arrays.asList(
        "/admin", "/admin.jsp", "/user-management", "/system-settings"
    ));

    // Session timeout in milliseconds (30 minutes)
    private static final long SESSION_TIMEOUT_MS = 30 * 60 * 1000;

    @Override
    public void init(FilterConfig config) throws ServletException {
        // Filter initialization if needed
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String relativePath = uri.substring(contextPath.length());

        // 1. CHECK IF URL IS PUBLIC
        if (isPublicUrl(relativePath)) {
            // Allow access without session
            addSecurityHeaders(response);
            chain.doFilter(req, res);
            return;
        }

        // 2. CHECK SESSION EXISTS
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(Constants.SESSION_ATTR_USER_ID) == null) {
            handleUnauthorized(request, response);
            return;
        }

        // 3. CHECK SESSION NOT EXPIRED
        if (isSessionExpired(session)) {
            session.invalidate();
            handleSessionExpired(request, response);
            return;
        }

        // 4. BUILD AUTH CONTEXT
        String userId = (String) session.getAttribute(Constants.SESSION_ATTR_USER_ID);
        AuthContext authContext = new AuthContext(
            userId,
            (String) session.getAttribute(Constants.SESSION_ATTR_USER_NAME),
            (String) session.getAttribute(Constants.SESSION_ATTR_USER_EMAIL),
            // TODO: Get role from database or session
            session.getAttribute("userRole") != null ? (String) session.getAttribute("userRole") : "user"
        );

        request.setAttribute(Constants.SESSION_ATTR_AUTH_CONTEXT, authContext);

        // 5. CHECK AUTHORIZATION (role-based)
        if (isAdminUrl(relativePath) && !authContext.isAdmin()) {
            handleForbidden(request, response);
            return;
        }

        // 6. ADD SECURITY HEADERS
        addSecurityHeaders(response);
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        // Continue to servlet
        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {
        // Cleanup if needed
    }

    /**
     * Checks if URL is public (doesn't require authentication).
     */
    private boolean isPublicUrl(String relativePath) {
        for (String publicUrl : PUBLIC_URLS) {
            if (publicUrl.endsWith("/")) {
                // Directory-based matching (e.g., /css/)
                if (relativePath.startsWith(publicUrl)) {
                    return true;
                }
            } else {
                // Exact matching
                if (relativePath.equals(publicUrl)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks if URL requires admin role.
     */
    private boolean isAdminUrl(String relativePath) {
        for (String adminUrl : ADMIN_URLS) {
            if (relativePath.startsWith(adminUrl)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if session has expired (no activity for 30 minutes).
     */
    private boolean isSessionExpired(HttpSession session) {
        long lastAccessedTime = session.getLastAccessedTime();
        long currentTime = System.currentTimeMillis();
        return (currentTime - lastAccessedTime) > SESSION_TIMEOUT_MS;
    }

    /**
     * Handles unauthorized access (no session/expired).
     */
    private void handleUnauthorized(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String xhr = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(xhr)) {
            // AJAX request - send JSON
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"success\":false,\"error\":\"Session expired\"}");
        } else {
            // Regular request - redirect to login
            response.sendRedirect(request.getContextPath() + "/index.jsp");
        }
    }

    /**
     * Handles session expired.
     */
    private void handleSessionExpired(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String xhr = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(xhr)) {
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"success\":false,\"error\":\"Session expired\"}");
        } else {
            response.sendRedirect(request.getContextPath() + "/index.jsp?sessionExpired=true");
        }
    }

    /**
     * Handles forbidden access (insufficient permissions).
     */
    private void handleForbidden(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("text/html");
        response.getWriter().write("<html><body><h1>Access Denied</h1><p>You don't have permission to access this resource.</p></body></html>");
    }

    /**
     * Adds security headers to prevent common attacks.
     */
    private void addSecurityHeaders(HttpServletResponse response) {
        // Prevent MIME type sniffing
        response.setHeader("X-Content-Type-Options", "nosniff");

        // Prevent clickjacking
        response.setHeader("X-Frame-Options", "DENY");

        // Enable XSS filter
        response.setHeader("X-XSS-Protection", "1; mode=block");

        // Force HTTPS (if applicable)
        response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");

        // Referrer policy
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
    }
}

