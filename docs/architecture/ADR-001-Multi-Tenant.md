# ADR-001: Multi-Tenant Architecture

| Field | Value |
|-------|-------|
| Status | Accepted |
| Date | 2026-08-02 |
| Deciders | Platform Architecture |
| Related | ADR-002, ADR-003, ADR-004 |

## Context

Real Estate ERP is sold as a multi-company SaaS product. Each customer (real estate company) must have isolated business data while sharing a single application deployment and PostgreSQL database. Cross-tenant data leakage is an unacceptable risk.

## Decision

Adopt a **shared-database, shared-schema, row-level tenant discriminator** model:

1. **`Company` is the tenant root** — every SaaS customer is a `Company` record.
2. **`BaseEntity.company`** (`@ManyToOne(fetch = LAZY)`, `company_id`) associates domain rows with a tenant.
3. **Request-scoped `TenantContext` / `TenantContextHolder`** carries `companyId`, `companyPublicId`, and `companyCode` after authentication.
4. **Public APIs never expose internal tenant Long IDs** — tenants and entities are addressed by UUID `publicId`.
5. **Login is tenant-scoped** — credentials require `companyCode` + username/email + password.
6. **JWT carries tenant claims** (`cid`, `ccode`) and the filter binds them to the authenticated principal.
7. **Query helpers** (`BaseSpecification.belongsToCompany`) enforce tenant filters in list/read paths.
8. **System/global rows** (lookups, default `application_config`, system roles) may have `company_id = NULL`.

```
Request → JWT Filter → TenantContextHolder → Service → Specification(company_id) → PostgreSQL
```

## Consequences

### Positive
- Simple operational model (one DB, one app).
- Fast feature delivery with standard JPA repositories.
- Clear tenant boundary in domain model and JWT.

### Negative / Risks
- Requires discipline: every new query must apply tenant filters.
- Super-admin cross-tenant access must be explicit (`ROLE_SUPER_ADMIN`).
- No physical isolation; compromised SQL access could see all tenants (mitigate with least-privilege DB roles, encryption, audits).

### Follow-ups
- Optional Hibernate `@Filter` for automatic soft tenant filtering.
- Future: schema-per-tenant or DB-per-tenant only if enterprise contracts demand stronger isolation.

## Alternatives Considered

| Option | Why rejected (for now) |
|--------|-------------------------|
| Database-per-tenant | High ops cost; weak fit for early SaaS scale |
| Schema-per-tenant | Complex migrations/Flyway story |
| Separate app instances per tenant | Poor economics for SMB customers |
