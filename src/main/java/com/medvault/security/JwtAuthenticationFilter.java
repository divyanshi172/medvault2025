// File: src/main/java/com/medvault/security/JwtAuthenticationFilter.java

package com.medvault.security;

import com.medvault.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException; // ✅ 1. ADD THIS IMPORT
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtTokenProvider tokenProvider;
    @Autowired
    private CustomUserDetailsService customUserDetailsService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) 
            throws ServletException, IOException {
        
        // ✅ Add a log to see every request that passes through the filter
        log.info("JwtAuthenticationFilter running for request: {}", request.getRequestURI());

        try {
            String jwt = getJwtFromRequest(request);

            // Check if the token exists and is valid
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                
                // Get username from the token
                String username = tokenProvider.getUsernameFromToken(jwt);
                log.info("JWT is valid. Extracted username: '{}'", username);

                // ✅ 2. WRAP THE DATABASE CALL IN A TRY-CATCH
                // This is the most likely point of failure. If the user is not found, it throws an exception.
                try {
                    UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                    // Create authentication token
                    UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // ✅ THIS IS THE GOAL: Set the authentication in the Security Context
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.info("Successfully set security context for user: '{}'", username);

                } catch (UsernameNotFoundException ex) {
                    // This is a critical log. It means the user in the token doesn't exist in the DB.
                    log.error("User not found for username '{}' from JWT. Authentication failed.", username);
                    // Clear context just in case
                    SecurityContextHolder.clearContext();
                }

            } else {
                 if (!StringUtils.hasText(jwt)) {
                    log.warn("No JWT token found in Authorization header for request: {}", request.getRequestURI());
                 }
                 // If tokenProvider.validateToken returns false, it will have already logged the specific reason.
            }
        } catch (Exception e) {
            // ✅ 3. A general catch-all to ensure the filter never crashes the application
            log.error("An unexpected error occurred in JwtAuthenticationFilter", e);
        }
        
        // Continue the filter chain
        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}