package io.smartmarine.medium.common.security;

import java.util.UUID;

public record AuthenticatedUser(UUID userId, String username, String role) {
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
