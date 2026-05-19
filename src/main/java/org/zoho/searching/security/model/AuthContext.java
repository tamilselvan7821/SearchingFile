package org.zoho.searching.security.model;

/**
 * Authentication context holds authenticated user information.
 * Stored in request/session to avoid querying database on each call.
 * Contains user identity, role, and permissions.
 */
public class AuthContext {
    private String userId;
    private String username;
    private String email;
    private String role;
    private boolean authenticated;
    private long authenticationTime;

    public AuthContext() {}

    public AuthContext(String userId, String username, String email, String role) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
        this.authenticated = true;
        this.authenticationTime = System.currentTimeMillis();
    }

    /**
     * Checks if user has specific role.
     */
    public boolean hasRole(String requiredRole) {
        return this.role != null && this.role.equals(requiredRole);
    }

    /**
     * Checks if user is admin.
     */
    public boolean isAdmin() {
        return this.role != null && this.role.equals("admin");
    }

    // Getters and setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }

    public long getAuthenticationTime() {
        return authenticationTime;
    }

    public void setAuthenticationTime(long authenticationTime) {
        this.authenticationTime = authenticationTime;
    }

    @Override
    public String toString() {
        return "AuthContext{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", authenticated=" + authenticated +
                '}';
    }
}

