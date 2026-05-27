package io.smartmarine.medium.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

public class JwtService {

    private final JwtProperties props;
    private final SecretKey key;

    public JwtService(JwtProperties props) {
        this.props = props;
        this.key = Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(UUID userId, String username, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
            .issuer(props.getIssuer())
            .subject(userId.toString())
            .claim("username", username)
            .claim("role", role)
            .claim("type", "access")
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(props.getAccessTokenSeconds())))
            .signWith(key)
            .compact();
    }

    public String generateRefreshToken(UUID userId) {
        Instant now = Instant.now();
        return Jwts.builder()
            .issuer(props.getIssuer())
            .subject(userId.toString())
            .claim("type", "refresh")
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(props.getRefreshTokenSeconds())))
            .signWith(key)
            .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public Map<String, Object> claimsAsMap(String token) {
        Claims c = parse(token);
        return Map.of(
            "userId", c.getSubject(),
            "username", c.get("username", String.class),
            "role", c.get("role", String.class),
            "type", c.get("type", String.class)
        );
    }
}
