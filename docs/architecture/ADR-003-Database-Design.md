# ADR-003: Database Design

| Field | Value |
|-------|-------|
| Status | Accepted |
| Date | 2026-08-02 |
| Deciders | Platform Architecture |
| Related | ADR-001, ADR-007 |

## Context

The platform needs a durable relational model that supports multi-tenancy, soft delete with auditability, safe public identifiers, and evolutionary schema management for a long-lived ERP product.

## Decision

### Platform
- **PostgreSQL** as system of record.
- **Flyway** for all schema changes (`V1__…`, `V2__…`, …).
- **HikariCP** connection pooling.
- JPA/Hibernate with `ddl-auto=validate` in non-test environments.

### Identity strategy
- Internal primary key: **`BIGINT` / `Long`** (`IDENTITY` / `BIGSERIAL`).
- External/public key: **`UUID public_id`** (unique, immutable, API-facing).
- APIs never expose internal Long IDs.

### `BaseEntity` contract
All mutable business entities inherit:

| Field | Purpose |
|-------|---------|
| `id` | Internal PK |
| `publicId` | Public UUID |
| `company` | Tenant FK (nullable for global rows) |
| `createdDate` / `createdBy` | Creation audit |
| `modifiedDate` / `modifiedBy` | Mutation audit |
| `active` | Business active flag |
| `deletedAt` / `deletedBy` | Soft delete trail |
| `version` | Optimistic locking |

### Soft delete
- Prefer `deletedAt` + `deletedBy` over boolean `deleted`.
- Unique indexes are typically **partial** (`WHERE deleted_at IS NULL`) to allow code reuse after soft delete.

### Core foundation tables
- Tenant: `company`
- Config: `application_config`
- Geo lookups: `country`, `state`, `district`
- Generic lookups: `lookup_value`
- Audit: `audit_log`
- Activity: `activity_log`
- IAM: `app_user`, `role`, `permission`, `user_role`, `role_permission`, `refresh_token`

### Access patterns
- Repositories extend `BaseRepository<T>` (`JpaRepository<T, Long>` + `JpaSpecificationExecutor`).
- Tenant/list filters via Specifications.
- Auth loads use `@EntityGraph` / JOIN FETCH to avoid N+1.

## Consequences

### Positive
- Stable public API identifiers under data migrations/merges.
- Soft-delete preserves forensic history.
- Flyway keeps environments reproducible.

### Negative / Risks
- Soft-delete complicates unique constraints (requires partial indexes).
- Developers must consistently filter `deleted_at IS NULL`.

## Alternatives Considered

| Option | Why rejected (for now) |
|--------|-------------------------|
| UUID as only PK | Larger indexes; less convenient internals |
| Hard deletes only | Poor ERP auditability |
| Liquibase | Team standardized on Flyway |
