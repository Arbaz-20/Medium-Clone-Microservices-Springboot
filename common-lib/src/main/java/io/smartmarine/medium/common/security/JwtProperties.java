package io.smartmarine.medium.common.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {
    private String secret = "change-me-please-this-is-a-default-secret-key-min-32-chars";
    private long accessTokenSeconds = 3600;
    private long refreshTokenSeconds = 1209600;
    private String issuer = "medium-clone";
}
