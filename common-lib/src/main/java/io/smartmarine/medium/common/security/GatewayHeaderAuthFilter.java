package io.smartmarine.medium.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Reads identity headers injected by the API gateway (X-User-Id, X-Username, X-User-Role)
 * and populates Spring Security context. Downstream services trust the gateway.
 */
public class GatewayHeaderAuthFilter extends OncePerRequestFilter {

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USERNAME = "X-Username";
    public static final String HEADER_ROLE = "X-User-Role";

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
        throws ServletException, IOException {
        String userId = req.getHeader(HEADER_USER_ID);
        String username = req.getHeader(HEADER_USERNAME);
        String role = req.getHeader(HEADER_ROLE);

        if (userId != null && !userId.isBlank()) {
            try {
                AuthenticatedUser principal = new AuthenticatedUser(
                    UUID.fromString(userId),
                    username,
                    role == null ? "USER" : role
                );
                var auth = new UsernamePasswordAuthenticationToken(
                    principal, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + principal.role()))
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (IllegalArgumentException ignored) {
                // bad UUID — leave context empty
            }
        }
        chain.doFilter(req, res);
    }
}
