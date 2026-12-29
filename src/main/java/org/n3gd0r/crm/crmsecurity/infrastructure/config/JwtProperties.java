package org.n3gd0r.crm.crmsecurity.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties("gym.security.jwt")
public record JwtProperties(
        String algorithm,
        int keyBytesLength,
        int purgeThreshold,
        String secret,
        String role,
        @DefaultValue("1h") Duration expiration,
        @DefaultValue("gym-crm") String issuer) {
}
