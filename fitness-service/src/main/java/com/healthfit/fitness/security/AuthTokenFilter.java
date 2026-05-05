package com.healthfit.fitness.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT Authentication Filter for Fitness Service
 * Validates JWT token and sets authentication in SecurityContext
 */
@Component
@Slf4j
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String requestURI = request.getRequestURI();
        log.info("AuthTokenFilter processing request: {} {}", request.getMethod(), requestURI);
        
        try {
            // Try to get JWT from header first, then from cookie
            String jwt = jwtUtils.getJwtFromHeader(request);
            if (jwt == null) {
                jwt = jwtUtils.getJwtFromCookie(request);
            }

            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                String email = jwtUtils.getUserNameFromJwtToken(jwt);
                String userId = jwtUtils.getUserIdFromJwtToken(jwt);
                String role = jwtUtils.getRoleFromJwtToken(jwt);
                
                log.info("JWT validated successfully - Email: {}, UserId: {}, Role: {}", email, userId, role);
                
                // Create simple authentication with email as principal
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)));
                
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // Store userId in request attribute for easy access
                request.setAttribute("userId", userId);
                request.setAttribute("userRole", role);
                
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                log.info("Authentication set successfully for userId: {}", userId);
            } else {
                log.warn("No valid JWT token found for request: {}", requestURI);
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication for {}: {}", requestURI, e.getMessage(), e);
        }

        filterChain.doFilter(request, response);
    }
}
