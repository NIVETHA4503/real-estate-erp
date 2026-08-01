package com.realestate.erp.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Base contract for domain events.
 */
public interface DomainEvent {

    UUID eventId();

    Instant occurredAt();

    String eventType();
}
