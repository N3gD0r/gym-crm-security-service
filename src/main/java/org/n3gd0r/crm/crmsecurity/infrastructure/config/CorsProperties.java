package org.n3gd0r.crm.crmsecurity.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("gym.security.cors")
public record CorsProperties(List<String> allowedOrigins) {
    public List<String> origins() {
        return allowedOrigins == null ? List.of() : allowedOrigins;
    }
}
