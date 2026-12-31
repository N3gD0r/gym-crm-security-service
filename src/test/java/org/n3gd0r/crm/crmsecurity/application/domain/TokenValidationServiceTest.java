package org.n3gd0r.crm.crmsecurity.application.domain;

import org.junit.jupiter.api.Test;
import org.n3gd0r.crm.crmcontracts.infrastructure.config.JwtProperties;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TokenValidationServiceTest {
    private final JwtDecoder decoder = mock(JwtDecoder.class);
    private final TokenBlacklist blacklist = mock(TokenBlacklist.class);
    private final TokenValidationService service = new TokenValidationService(
            decoder, blacklist,
            new JwtProperties("HmacSHA256", 32, 10, "secret", "role",
                    java.time.Duration.ofHours(1), "gym-crm"));

    private static Jwt jwt(String subject, String role, Instant expiresAt) {
        return new Jwt("token", Instant.now(), expiresAt,
                Map.of("alg", "HS256"), Map.of("sub", subject, "role", role, "jti", "jti-1"));
    }

    @Test
    void rejectsBlankTokensWithoutDecoding() {
        assertThat(service.validate(null).valid()).isFalse();
        assertThat(service.validate(" ").valid()).isFalse();
        verifyNoInteractions(decoder);
    }

    @Test
    void rejectsUndecodableTokens() {
        when(decoder.decode(any())).thenThrow(new BadJwtException("bad"));
        assertThat(service.validate("garbage").valid()).isFalse();
    }

    @Test
    void rejectsRevokedTokens() {
        var expiresAt = Instant.now().plus(1, ChronoUnit.HOURS);
        when(decoder.decode(any())).thenReturn(jwt("John.Smith", "TRAINEE", expiresAt));
        when(blacklist.isRevoked("jti-1")).thenReturn(true);

        assertThat(service.validate("token").valid()).isFalse();
    }

    @Test
    void acceptsFreshTokens() {
        var expiresAt = Instant.now().plus(1, ChronoUnit.HOURS);
        when(decoder.decode(any())).thenReturn(jwt("John.Smith", "TRAINEE", expiresAt));

        var result = service.validate("token");

        assertThat(result.valid()).isTrue();
        assertThat(result.subject()).isEqualTo("John.Smith");
        assertThat(result.role()).isEqualTo("TRAINEE");
        assertThat(result.expiresAt()).isEqualTo(expiresAt);
    }
}
