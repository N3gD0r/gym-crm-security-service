package org.n3gd0r.crm.crmsecurity.application.domain;

import lombok.RequiredArgsConstructor;
import org.n3gd0r.crm.crmcontracts.infrastructure.config.JwtProperties;
import org.n3gd0r.crm.crmsecurity.application.domain.model.AuthenticatedUser;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtTokenService {
    private final JwtEncoder encoder;
    private final JwtProperties jwtProperties;
    private final Clock clock;

    public Jwt issue(AuthenticatedUser user) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(user.username())
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.expiration()))
                .claim(jwtProperties.role(), user.role())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims));
    }
}
