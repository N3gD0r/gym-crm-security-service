package org.n3gd0r.crm.crmsecurity.application.domain.model;

import java.time.Instant;

public record ValidatedToken(boolean valid, String subject, String role, Instant expiresAt, String reason) {
    public static ValidatedToken ok(String subject, String role, Instant expiresAt) {
        return new ValidatedToken(true, subject, role, expiresAt, null);
    }

    public static ValidatedToken invalid(String reason) {
        return new ValidatedToken(false, null, null, null, reason);
    }
}
