package org.n3gd0r.crm.crmsecurity.adapters.out.message;

import java.time.Instant;

public record EventEnvelope(
        String eventId,
        String eventType,
        String source,
        String transactionId,
        Instant occurredAt,
        Object payload) {
}
