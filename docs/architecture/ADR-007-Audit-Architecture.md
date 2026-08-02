# ADR-007: Audit Architecture

| Field | Value |
|-------|-------|
| Status | Accepted |
| Date | 2026-08-02 |
| Deciders | Security / Platform Architecture |
| Related | ADR-001, ADR-005 |

## Context

Enterprise ERP customers require forensic trails for data changes and security-relevant user actions. A single “log table” is insufficient; data mutation history and user activity are different concerns.

## Decision

Split auditing into **two complementary stores**, plus JPA field auditing:

### 1. JPA entity auditing (`BaseEntity`)
- `createdDate`, `createdBy`, `modifiedDate`, `modifiedBy` via Spring Data JPA Auditing + `AuditorAware`.
- Soft delete captured as `deletedAt` / `deletedBy`.

### 2. Data-change audit trail — `audit_log`
Append-only records for entity mutations:

| Column | Purpose |
|--------|---------|
| `company_id` | Tenant |
| `module` | Bounded context |
| `entity_name` | Entity type |
| `operation` | CREATE/UPDATE/DELETE/… |
| `old_value` / `new_value` | JSON/text snapshots |
| `performed_by` / `performed_date` | Actor + time |
| `ip_address` | Request origin |

Sources:
- `EntityLifecycleEvent` listener → `AuditLogService`
- `@Auditable` AOP aspect for annotated use-cases

### 3. Activity log — `activity_log`
User/system actions that are not necessarily field diffs:

- Login / Logout
- Download / Upload document
- Generate report
- Other security/product activities

Captured via `ActivityLogService` (e.g., auth login/logout).

### Design rules
- Audit/activity writes are tenant-aware when context exists.
- Prefer after-commit event handling for lifecycle audits.
- Never log secrets (passwords, raw tokens) in old/new values.
- Audit tables are not soft-deleted business aggregates; they are append-oriented.

## Consequences

### Positive
- Clear separation of “what changed” vs “what did the user do”.
- Supports compliance narratives (who/when/what/where).
- Works with multi-tenant filtering.

### Negative / Risks
- Storage growth; needs retention/archival policy.
- String snapshots are flexible but not strongly typed.

### Follow-ups
- Structured JSON columns (`jsonb`), retention jobs, immutable storage tier, SIEM export.

## Alternatives Considered

| Option | Why rejected (for now) |
|--------|-------------------------|
| Single unified log table | Confuses activity and data diff queries |
| Hibernate Envers only | Heavier; less control over activity events |
| App logs as system of record | Not queryable/compliance-friendly |
