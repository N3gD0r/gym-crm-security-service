package org.n3gd0r.crm.crmsecurity.application.domain;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.n3gd0r.crm.crmcontracts.infrastructure.config.JwtProperties;
import org.n3gd0r.crm.crmsecurity.application.domain.model.AuthenticatedUser;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.spec.SecretKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenServiceTest {
    private static final Instant NOW = Instant.now();
    private final JwtProperties properties = new JwtProperties(
            "HmacSHA256", 32, 10, "s".repeat(32), "role", Duration.ofHours(1), "gym-crm");
    private final JwtTokenService service = new JwtTokenService(
            new NimbusJwtEncoder(new ImmutableSecret<>(
                    new SecretKeySpec(properties.secret().getBytes(), "HMACSHA256"))),
            properties, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void issuesTokenWithSubjectRoleAndExpiryClaims() {
        var jwt = service.issue(new AuthenticatedUser("John.Smith", "TRAINEE"));

        var decoded = NimbusJwtDecoder.withSecretKey(
                        new SecretKeySpec(properties.secret().getBytes(), "HMACSHA256"))
                .macAlgorithm(MacAlgorithm.HS256).build()
                .decode(jwt.getTokenValue());

        assertThat(decoded.getSubject()).isEqualTo("John.Smith");
        assertThat(decoded.getClaims()).containsEntry("iss", "gym-crm");
        assertThat(decoded.getClaimAsString("role")).isEqualTo("TRAINEE");
        assertThat(decoded.getExpiresAt())
                .isEqualTo(NOW.plus(Duration.ofHours(1)).truncatedTo(ChronoUnit.SECONDS));
        assertThat(decoded.getId()).isNotBlank();
    }
}
