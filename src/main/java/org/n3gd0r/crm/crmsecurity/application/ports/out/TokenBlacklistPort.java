package org.n3gd0r.crm.crmsecurity.application.ports.out;

import java.time.Instant;

public interface TokenBlacklistPort {
    void purgeExpired(Instant instant);

    Instant get(String jti);

    void add(String jti, Instant expiresAt);

    long size();
}
