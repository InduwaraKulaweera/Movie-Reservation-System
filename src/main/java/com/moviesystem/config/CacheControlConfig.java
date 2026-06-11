package com.moviesystem.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Filter to prevent caching of authenticated pages and validate session on each request
 * This prevents users from accessing pages via browser back button after logout
 */
@Component
public class CacheControlConfig implements Filter {

    // URIs that should be excluded from session validation
    private static final List<String> EXCLUDED_PATHS = Arrays.asList(
        "/",
        "/login",
        "/register",
        "/admin/authenticate",
        "/admin/login",
        "/logout",
        "/admin/logout"
    );

    // URI prefixes that should be excluded
    private static final List<String> EXCLUDED_PREFIXES = Arrays.asList(
        "/css/",
        "/js/",
        "/images/",
        "/static/",
        "/webjars/"
    );

    // Public client pages that don't require authentication
    private static final List<String> PUBLIC_CLIENT_PATHS = Arrays.asList(
        "/client/movies"
    );

    // Public client path prefixes
    private static final List<String> PUBLIC_CLIENT_PREFIXES = Arrays.asList(
        "/client/movies/api/",
        "/client/select-seats",
        "/client/payment",
        "/client/booking-success"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestURI = httpRequest.getRequestURI();
        
        // Check if URI is in excluded list
        boolean isExcluded = EXCLUDED_PATHS.contains(requestURI) || 
                            EXCLUDED_PREFIXES.stream().anyMatch(requestURI::startsWith);
        
        // If excluded, just continue without any checks
        if (isExcluded) {
            chain.doFilter(request, response);
            return;
        }
        
        // Apply cache control to all authenticated pages (client and admin)
        if (requestURI.startsWith("/client/") || requestURI.startsWith("/admin/")) {
            // Set headers to prevent caching
            httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            httpResponse.setHeader("Pragma", "no-cache");
            httpResponse.setDateHeader("Expires", 0);
            
            // Check if it's a public client page
            boolean isPublicClientPage = PUBLIC_CLIENT_PATHS.contains(requestURI) ||
                                         PUBLIC_CLIENT_PREFIXES.stream().anyMatch(requestURI::startsWith);
            
            // Validate session for authenticated pages
            HttpSession session = httpRequest.getSession(false);
            
            // Check if session exists and has required attributes
            if (requestURI.startsWith("/client/") && !isPublicClientPage) {
                // For client pages that require authentication (e.g., /client/bookings, /client/profile)
                if (session == null || session.getAttribute("loggedInUser") == null) {
                    // Redirect to login if session is invalid
                    if (!isAjaxRequest(httpRequest)) {
                        httpResponse.sendRedirect("/");
                        return;
                    } else {
                        httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        return;
                    }
                }
            } else if (requestURI.startsWith("/admin/")) {
                // For admin pages - check session (excluding API calls which might be for dashboard loading)
                // Allow admin API calls to proceed - they should handle their own auth
                if (!requestURI.contains("/api/")) {
                    if (session == null || session.getAttribute("isAdmin") == null) {
                        // Redirect to login if session is invalid
                        if (!isAjaxRequest(httpRequest)) {
                            httpResponse.sendRedirect("/");
                            return;
                        } else {
                            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            return;
                        }
                    } else {
                        // Check if isAdmin is actually true
                        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
                        if (!isAdmin) {
                            httpResponse.sendRedirect("/");
                            return;
                        }
                    }
                }
            }
        }
        
        chain.doFilter(request, response);
    }
    
    /**
     * Check if request is an AJAX request
     */
    private boolean isAjaxRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        return "XMLHttpRequest".equals(requestedWith);
    }
}
