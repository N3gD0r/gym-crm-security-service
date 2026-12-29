package org.n3gd0r.crm.crmsecurity.adapters.in.web.response;

import java.time.Instant;

public record TokenValidationResponse(boolean valid, String subject, String role, Instant expiresAt, String reason) {
}
