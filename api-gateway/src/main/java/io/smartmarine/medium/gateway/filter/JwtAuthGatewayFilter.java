package io.smartmarine.medium.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validates the Bearer JWT, then enriches the request with identity headers (X-User-Id, X-Username,
 * X-User-Role) that downstream services read via GatewayHeaderAuthFilter.
 *
 * Public paths skip authentication. Everything else requires a valid access token.
 */
@Component
public class JwtAuthGatewayFilter implements GlobalFilter, Ordered {

    private static final List<Pattern> PUBLIC_PATHS = List.of(
        Pattern.compile("^/api/auth/.*"),
        Pattern.compile("^/api/articles/?$"),
        Pattern.compile("^/api/articles/feed/global"),
        Pattern.compile("^/api/articles/feed/trending"),
        Pattern.compile("^/api/articles/[^/]+$"),
        Pattern.compile("^/api/articles/tags.*"),
        Pattern.compile("^/api/articles/search.*"),
        Pattern.compile("^/api/users/[^/]+$"),
        Pattern.compile("^/api/users/[^/]+/profile"),
        Pattern.compile("^/actuator/.*"),
        Pattern.compile("^/v3/api-docs.*"),
        Pattern.compile("^/swagger-ui.*")
    );

    private final SecretKey key;

    public JwtAuthGatewayFilter(@Value("${security.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest req = exchange.getRequest();
        String path = req.getURI().getPath();

        if (isPublic(path, req.getMethod() == null ? "" : req.getMethod().name())) {
            return chain.filter(exchange);
        }

        String authHeader = req.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return reject(exchange, "Missing bearer token");
        }
        String token = authHeader.substring(7);

        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            if (!"access".equals(claims.get("type", String.class))) {
                return reject(exchange, "Wrong token type");
            }
            ServerHttpRequest mutated = req.mutate()
                .header("X-User-Id", claims.getSubject())
                .header("X-Username", claims.get("username", String.class))
                .header("X-User-Role", claims.get("role", String.class))
                .build();
            return chain.filter(exchange.mutate().request(mutated).build());
        } catch (Exception e) {
            return reject(exchange, "Invalid token");
        }
    }

    private boolean isPublic(String path, String method) {
        // Only GETs to article/user detail endpoints are public; mutations always require auth.
        boolean isGet = "GET".equalsIgnoreCase(method);
        for (Pattern p : PUBLIC_PATHS) {
            if (p.matcher(path).matches()) {
                if (path.startsWith("/api/auth/")) return true;
                return isGet;
            }
        }
        return false;
    }

    private Mono<Void> reject(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");
        byte[] body = ("{\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
