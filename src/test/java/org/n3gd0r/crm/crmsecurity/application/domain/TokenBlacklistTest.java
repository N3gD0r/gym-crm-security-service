package org.n3gd0r.crm.crmsecurity.application.domain;

import org.junit.jupiter.api.Test;
import org.n3gd0r.crm.crmcontracts.infrastructure.config.JwtProperties;
import org.n3gd0r.crm.crmsecurity.application.ports.out.TokenBlacklistPort;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TokenBlacklistTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private final TokenBlacklistPort port = mock(TokenBlacklistPort.class);
    private final TokenBlacklist blacklist = new TokenBlacklist(
            new JwtProperties("HmacSHA256", 32, 10, "secret", "role",
                    java.time.Duration.ofHours(1), "gym-crm"),
            port, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void ignoresBlankJtiAndNullExpiry() {
        blacklist.revoke(null, NOW.plusSeconds(60));
        blacklist.revoke(" ", NOW.plusSeconds(60));
        blacklist.revoke("jti-1", null);
        verify(port, never()).add(any(), any());
    }

    @Test
    void revokesAndPurgesAboveThreshold() {
        when(port.size()).thenReturn(11L);

        blacklist.revoke("jti-1", NOW.plusSeconds(60));

        verify(port).add("jti-1", NOW.plusSeconds(60));
        verify(port).purgeExpired(NOW);
    }

    @Test
    void isRevokedOnlyWhileTokenHasNotExpired() {
        when(port.get("jti-1")).thenReturn(NOW.plusSeconds(60));
        assertThat(blacklist.isRevoked("jti-1")).isTrue();

        when(port.get("jti-1")).thenReturn(NOW.minusSeconds(1));
        assertThat(blacklist.isRevoked("jti-1")).isFalse();

        assertThat(blacklist.isRevoked(null)).isFalse();
    }
}
