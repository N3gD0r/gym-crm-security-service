package org.n3gd0r.crm.crmsecurity.application.ports.in.usecase;

import java.time.Instant;

public interface LogoutUseCase {
    void logout(String jti, String subject, String role, Instant expiresAt);
}
