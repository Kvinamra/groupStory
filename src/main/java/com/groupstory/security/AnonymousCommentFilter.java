package com.groupstory.security;

import com.groupstory.model.User;
import com.groupstory.service.AnonymousUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class AnonymousCommentFilter extends OncePerRequestFilter {
    
    private final AnonymousUserService anonymousUserService;
    private static final int MAX_ANONYMOUS_COMMENTS = 5;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        // Check if this is a comment submission
        if (request.getRequestURI().contains("/comments") && "POST".equals(request.getMethod())) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            
            if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
                // Handle anonymous user
                User anonymousUser = anonymousUserService.getOrCreateAnonymousUser(request);
                
                if (anonymousUser.getAnonymousCommentCount() >= MAX_ANONYMOUS_COMMENTS) {
                    // Redirect to login
                    response.sendRedirect("/login?message=Please+login+to+continue");
                    return;
                }
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
