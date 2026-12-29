package org.n3gd0r.crm.crmsecurity.application.domain;

import lombok.RequiredArgsConstructor;
import org.n3gd0r.crm.crmsecurity.application.domain.model.ValidatedToken;
import org.n3gd0r.crm.crmsecurity.application.ports.in.usecase.TokenValidationUseCase;
import org.n3gd0r.crm.crmsecurity.infrastructure.config.JwtProperties;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenValidationService implements TokenValidationUseCase {
    private final JwtDecoder decoder;
    private final TokenBlacklist blacklist;
    private final JwtProperties jwtProperties;

    @Override
    public ValidatedToken validate(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return ValidatedToken.invalid("token is missing");
        }
        Jwt jwt;
        try {
            jwt = decoder.decode(rawToken);
        } catch (JwtException e) {
            return ValidatedToken.invalid(humanReadable(e));
        }

        if (jwt.getId() != null && blacklist.isRevoked(jwt.getId())) {
            return ValidatedToken.invalid("token has been revoked");
        }
        String role = jwt.hasClaim(jwtProperties.role()) ? String.valueOf(jwt.getClaim(jwtProperties.role())) : null;
        return ValidatedToken.ok(jwt.getSubject(), role, jwt.getExpiresAt());
    }

    private String humanReadable(JwtException e) {
        var message = e.getMessage() == null ? "" : e.getMessage();
        return switch(message) {
            case String s when s.contains("Signature") -> "invalid token signature";
            case String s when s.contains("expiration") || s.contains("expired") -> "token is expired";
            case String s when s.contains("issuer") -> "unexpected token issuer";
            default -> "invalid token: %s".formatted(message);
        };
    }
}
