package io.smartmarine.medium.auth.service;

import io.smartmarine.medium.auth.domain.RefreshToken;
import io.smartmarine.medium.auth.domain.Role;
import io.smartmarine.medium.auth.domain.UserAccount;
import io.smartmarine.medium.auth.dto.*;
import io.smartmarine.medium.auth.messaging.AuthEventPublisher;
import io.smartmarine.medium.auth.repository.RefreshTokenRepository;
import io.smartmarine.medium.auth.repository.UserAccountRepository;
import io.smartmarine.medium.common.events.UserRegisteredEvent;
import io.smartmarine.medium.common.exception.ApiException;
import io.smartmarine.medium.common.security.JwtProperties;
import io.smartmarine.medium.common.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserAccountRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final JwtProperties jwtProps;
    private final AuthEventPublisher events;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (users.existsByEmailIgnoreCase(req.email())) {
            throw ApiException.conflict("Email already registered");
        }
        if (users.existsByUsernameIgnoreCase(req.username())) {
            throw ApiException.conflict("Username already taken");
        }
        String verificationToken = UUID.randomUUID().toString().replace("-", "");
        UserAccount u = UserAccount.builder()
            .email(req.email().toLowerCase())
            .username(req.username())
            .passwordHash(encoder.encode(req.password()))
            .role(Role.USER)
            .verificationToken(verificationToken)
            .emailVerified(false)
            .build();
        u = users.save(u);

        events.publishUserRegistered(UserRegisteredEvent.builder()
            .userId(u.getId())
            .email(u.getEmail())
            .username(u.getUsername())
            .verificationToken(verificationToken)
            .occurredAt(Instant.now())
            .build());

        return issueTokens(u);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        UserAccount u = users.findByEmailIgnoreCase(req.emailOrUsername())
            .or(() -> users.findByUsernameIgnoreCase(req.emailOrUsername()))
            .orElseThrow(() -> ApiException.unauthorized("Invalid credentials"));
        if (!encoder.matches(req.password(), u.getPasswordHash())) {
            throw ApiException.unauthorized("Invalid credentials");
        }
        return issueTokens(u);
    }

    @Transactional
    public AuthResponse refresh(String refreshTokenValue) {
        RefreshToken stored = refreshTokens.findByToken(refreshTokenValue)
            .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw ApiException.unauthorized("Refresh token expired");
        }
        UserAccount u = users.findById(stored.getUserId())
            .orElseThrow(() -> ApiException.unauthorized("User not found"));
        stored.setRevoked(true);
        refreshTokens.save(stored);
        return issueTokens(u);
    }

    @Transactional
    public void logout(UUID userId) {
        refreshTokens.revokeAllForUser(userId);
    }

    @Transactional
    public void verifyEmail(String token) {
        UserAccount u = users.findByVerificationToken(token)
            .orElseThrow(() -> ApiException.badRequest("Invalid verification token"));
        u.setEmailVerified(true);
        u.setVerificationToken(null);
        users.save(u);
    }

    @Transactional
    public void forgotPassword(String email) {
        users.findByEmailIgnoreCase(email).ifPresent(u -> {
            String token = UUID.randomUUID().toString().replace("-", "");
            u.setPasswordResetToken(token);
            u.setPasswordResetExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS));
            users.save(u);
            events.publishPasswordReset(u.getEmail(), u.getUsername(), token);
        });
    }

    @Transactional
    public void resetPassword(PasswordResetRequest req) {
        UserAccount u = users.findByPasswordResetToken(req.token())
            .orElseThrow(() -> ApiException.badRequest("Invalid reset token"));
        if (u.getPasswordResetExpiresAt() == null || u.getPasswordResetExpiresAt().isBefore(Instant.now())) {
            throw ApiException.badRequest("Reset token expired");
        }
        u.setPasswordHash(encoder.encode(req.newPassword()));
        u.setPasswordResetToken(null);
        u.setPasswordResetExpiresAt(null);
        users.save(u);
        refreshTokens.revokeAllForUser(u.getId());
    }

    private AuthResponse issueTokens(UserAccount u) {
        String access = jwt.generateAccessToken(u.getId(), u.getUsername(), u.getRole().name());
        String refresh = jwt.generateRefreshToken(u.getId());
        RefreshToken rt = RefreshToken.builder()
            .userId(u.getId())
            .token(refresh)
            .expiresAt(Instant.now().plusSeconds(jwtProps.getRefreshTokenSeconds()))
            .revoked(false)
            .build();
        refreshTokens.save(rt);
        return new AuthResponse(
            u.getId(), u.getUsername(), u.getEmail(), u.getRole().name(),
            access, refresh, jwtProps.getAccessTokenSeconds()
        );
    }
}
