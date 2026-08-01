package com.realestate.erp.events.payload;

import com.realestate.erp.events.DomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Generic lifecycle event published by CRUD services.
 * Listeners can create audits, send emails, and fan out notifications.
 */
public record EntityLifecycleEvent(
        UUID eventId,
        Instant occurredAt,
        String eventType,
        String module,
        String entityName,
        UUID entityPublicId,
        Long companyId,
        String operation,
        String oldValue,
        String newValue,
        String performedBy
) implements DomainEvent {

    public static EntityLifecycleEvent created(
            String module,
            String entityName,
            UUID entityPublicId,
            Long companyId,
            String newValue,
            String performedBy) {
        return new EntityLifecycleEvent(
                UUID.randomUUID(),
                Instant.now(),
                "ENTITY_CREATED",
                module,
                entityName,
                entityPublicId,
                companyId,
                "CREATE",
                null,
                newValue,
                performedBy);
    }

    public static EntityLifecycleEvent updated(
            String module,
            String entityName,
            UUID entityPublicId,
            Long companyId,
            String oldValue,
            String newValue,
            String performedBy) {
        return new EntityLifecycleEvent(
                UUID.randomUUID(),
                Instant.now(),
                "ENTITY_UPDATED",
                module,
                entityName,
                entityPublicId,
                companyId,
                "UPDATE",
                oldValue,
                newValue,
                performedBy);
    }

    public static EntityLifecycleEvent deleted(
            String module,
            String entityName,
            UUID entityPublicId,
            Long companyId,
            String oldValue,
            String performedBy) {
        return new EntityLifecycleEvent(
                UUID.randomUUID(),
                Instant.now(),
                "ENTITY_DELETED",
                module,
                entityName,
                entityPublicId,
                companyId,
                "DELETE",
                oldValue,
                null,
                performedBy);
    }
}
