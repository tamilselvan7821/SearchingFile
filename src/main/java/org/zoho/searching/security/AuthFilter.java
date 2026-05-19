package org.zoho.searching.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String uri = request.getRequestURI();
        String context = request.getContextPath();


        if (uri.equals(context + "/") ||
                uri.equals(context + "/index.jsp") ||
                uri.equals(context + "/login") ||
                uri.equals(context + "/search") ||
                uri.equals(context + "/upload") ||
                uri.startsWith(context + "/css/") ||
                uri.startsWith(context + "/js/") ||
                uri.startsWith(context + "/images/")) {

            chain.doFilter(req, res);
            return;
        }


        String contentType = request.getContentType();
        if (contentType != null && contentType.startsWith("multipart/")) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userid") == null) {
            String xhr = request.getHeader("X-Requested-With");

            if ("XMLHttpRequest".equals(xhr)) {
                response.setContentType("application/json");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"Session expired\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/index.jsp");
            }
            return;
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        chain.doFilter(req, res);
    }


}