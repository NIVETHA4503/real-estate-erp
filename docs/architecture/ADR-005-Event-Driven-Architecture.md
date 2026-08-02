# ADR-005: Event-Driven Architecture

| Field | Value |
|-------|-------|
| Status | Accepted |
| Date | 2026-08-02 |
| Deciders | Platform Architecture |
| Related | ADR-006, ADR-007 |

## Context

ERP workflows create side effects (audit rows, notifications, future integrations). Embedding all side effects directly in use-cases couples modules and complicates transactions.

## Decision

Use **Spring Application Events** as the in-process event backbone for Phase-1:

1. **`DomainEvent`** contract (`eventId`, `occurredAt`, `eventType`).
2. **`DomainEventPublisher`** wraps `ApplicationEventPublisher` so services depend on a domain port.
3. **`EntityLifecycleEvent`** published on create/update/delete from CRUD flows.
4. Listeners use **`@TransactionalEventListener(phase = AFTER_COMMIT)`** and/or **`@Async`** for post-commit side effects.
5. Example pipeline:

```
Use-case commits
  → EntityLifecycleEvent
    → AuditLogService
    → NotificationService (optional fan-out)
```

### Design rules
- Business services publish events; they do not call email/SMS providers directly.
- Listeners must be idempotent where possible.
- Failures in non-critical listeners should not silently corrupt domain state (prefer after-commit).

## Consequences

### Positive
- Keeps application services focused on domain transactions.
- Easy local reasoning; no broker required yet.
- Natural extension point to outbox/message bus later.

### Negative / Risks
- In-process only — lost on crash after commit if listener not durable.
- Not a cross-service bus.

### Follow-ups
- Transactional Outbox + Kafka/RabbitMQ when integrating external systems.
- Event versioning and dead-letter handling.

## Alternatives Considered

| Option | Why rejected (for now) |
|--------|-------------------------|
| Direct service-to-service calls for all side effects | Tight coupling |
| Kafka-first | Operational overhead before product modules exist |
| Domain events only in memory without persistence | Harder replay/audit correlation |
