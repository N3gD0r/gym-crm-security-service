package org.n3gd0r.crm.crmsecurity.adapters.out.persistence;

import lombok.RequiredArgsConstructor;
import org.n3gd0r.crm.crmsecurity.application.ports.out.TokenBlacklistPort;
import org.springframework.stereotype.Repository;

import java.time.Instant;

@Repository
@RequiredArgsConstructor
public class TokenBlacklistRepository implements TokenBlacklistPort {
    private final SpringDataJpaTokenBlacklistRepository repository;

    @Override
    public void purgeExpired(Instant instant) {
        var expiredTokens = repository.findAll().stream()
                .filter(td -> td.getExpiresAt().isAfter(instant))
                .toList();
        repository.deleteAll(expiredTokens);
    }

    @Override
    public Instant get(String jti) {
        TokenData tokenData = repository.findById(jti).orElse(null);
        if (tokenData == null) {
            return null;
        }
        return tokenData.getExpiresAt();
    }

    @Override
    public void add(String jti, Instant expiresAt) {
        repository.save(new TokenData(jti, expiresAt));
    }

    @Override
    public long size() {
        return repository.count();
    }
}
