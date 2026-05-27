package io.smartmarine.medium.common.security;

import io.smartmarine.medium.common.exception.ApiException;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static Optional<AuthenticatedUser> currentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Optional.empty();
        Object p = auth.getPrincipal();
        return p instanceof AuthenticatedUser u ? Optional.of(u) : Optional.empty();
    }

    public static AuthenticatedUser requireUser() {
        return currentUser().orElseThrow(() -> ApiException.unauthorized("Authentication required"));
    }
}
