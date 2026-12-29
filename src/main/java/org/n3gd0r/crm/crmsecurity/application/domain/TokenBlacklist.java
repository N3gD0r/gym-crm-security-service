package org.n3gd0r.crm.crmsecurity.application.domain;

import lombok.RequiredArgsConstructor;
import org.n3gd0r.crm.crmsecurity.application.ports.out.TokenBlacklistPort;
import org.n3gd0r.crm.crmsecurity.infrastructure.config.JwtProperties;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TokenBlacklist {
    private final JwtProperties jwtProperties;
    private final TokenBlacklistPort tokenBlacklistPort;
    private final Clock clock;

    public void revoke(String jti, Instant expiresAt) {
        if (jti != null && !jti.isBlank() && expiresAt != null) {
            tokenBlacklistPort.add(jti, expiresAt);
            if (tokenBlacklistPort.size() > jwtProperties.purgeThreshold()) {
                Instant now = clock.instant();
                tokenBlacklistPort.purgeExpired(now);
            }
        }
    }

    public boolean isRevoked(String jti) {
        if (jti == null) {
            return false;
        }
        var until = tokenBlacklistPort.get(jti);
        return until != null && until.isAfter(clock.instant());
    }
}
