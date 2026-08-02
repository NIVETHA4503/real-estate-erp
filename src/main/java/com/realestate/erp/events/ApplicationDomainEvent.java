package com.realestate.erp.events;

import java.time.Instant;
import java.util.UUID;

public record ApplicationDomainEvent(
        UUID eventId,
        Instant occurredAt,
        String eventType,
        String payload
) implements DomainEvent {

    public static ApplicationDomainEvent of(String eventType, String payload) {
        return new ApplicationDomainEvent(UUID.randomUUID(), Instant.now(), eventType, payload);
    }
}
