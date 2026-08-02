package com.realestate.erp.audit;

import java.time.Instant;
import java.util.Map;

/**
 * Domain audit event payload.
 */
public record AuditEvent(
        String action,
        String resource,
        String actor,
        String details,
        Map<String, Object> metadata,
        Instant occurredAt
) {

    public static AuditEvent of(String action, String resource, String actor, String details) {
        return new AuditEvent(action, resource, actor, details, Map.of(), Instant.now());
    }
}
