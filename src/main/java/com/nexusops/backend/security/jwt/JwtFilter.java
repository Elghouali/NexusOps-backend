package com.nexusops.backend.security.jwt;

import com.nexusops.backend.security.tenant.TenantContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // 1. Quick Exit: If no token or wrong format, move to the next filter
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 2. Extract and Validate Token
            final String token = authHeader.substring(7);
            Claims claims = jwtUtil.extractAllClaims(token);

            if (claims != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                String email = claims.getSubject();
                String tenantId = claims.get("tenantId", String.class);
                String role = claims.get("role", String.class);

                // 3. Prepare Spring Security Authentication
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 4. Set the contexts
                SecurityContextHolder.getContext().setAuthentication(authToken);
                TenantContext.setCurrentTenant(tenantId);

                logger.info("Authenticated request for Tenant: " + tenantId);
            }

            // 5. Execute the rest of the request
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            logger.error("JWT Authentication failed: " + e.getMessage());
            // Clear context on failure to prevent unauthorized access
            SecurityContextHolder.clearContext();
            TenantContext.clear();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
        } finally {
            /*
             * CRITICAL FOR PRODUCTION:
             * This block runs even if the Controller or Service throws an exception.
             * It prevents "Thread Pollution" where Tenant A's ID stays in the thread
             * and is accidentally used by Tenant B.
             */
            TenantContext.clear();
        }
    }
}