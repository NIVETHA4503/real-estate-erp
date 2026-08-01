package com.realestate.erp.common;

/**
 * Per-request context holder values for cross-cutting concerns.
 */
public record RequestContext(
        String requestId,
        String correlationId,
        String tenantId,
        String path
) {
}
