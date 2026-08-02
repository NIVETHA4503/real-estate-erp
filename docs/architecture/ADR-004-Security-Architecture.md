# ADR-004: Security Architecture

| Field | Value |
|-------|-------|
| Status | Accepted |
| Date | 2026-08-02 |
| Deciders | Security Architecture |
| Related | ADR-001, ADR-002, ADR-007 |
| See also | `docs/SECURITY_REVIEW_IAM.md` |

## Context

Enterprise ERP data (clients, deals, documents, financials) demands defense-in-depth: authentication, authorization, tenant isolation, transport/API hardening, and auditable security events.

## Decision

Layered security model:

```
Client
  → TLS (edge)
  → Rate limit (auth endpoints)
  → Security headers
  → JWT authentication filter
  → Method security (ready) / role-permission authorities
  → Tenant-scoped services/specifications
  → Parameterized JPA (SQLi resistant)
  → Audit + activity logging
```

### Controls implemented
1. **Authentication** — JWT access + hashed refresh tokens (ADR-002).
2. **Authorization** — Spring authorities from roles (`ROLE_*`) and permissions (`IAM_*`, `COMPANY_*`); `@EnableMethodSecurity` enabled.
3. **Password security** — BCrypt(12), `@StrongPassword` policy.
4. **Brute force** — failed-attempt lockout + IP sliding-window rate limit.
5. **HTTP headers** — HSTS, `X-Frame-Options: DENY`, nosniff, referrer-policy, permissions-policy, cache-control.
6. **CSRF** — disabled for Bearer-token API (no cookie session).
7. **Tenant isolation** — JWT `cid` binding + service-level company checks.
8. **IDOR mitigation** — public UUIDs; company reads scoped to current tenant unless super-admin.
9. **Secrets** — JWT secret and DB credentials via environment variables.
10. **Logging hygiene** — no passwords/tokens/hashes in logs.

### Trust boundaries
- Untrusted: public auth endpoints, Swagger (non-prod), health.
- Trusted after JWT: authenticated APIs under `/api/v1/**`.
- Data plane: PostgreSQL; object storage port prepared (local now, S3 later).

## Consequences

### Positive
- Clear control map aligned with OWASP API/ASVS expectations for Phase-1.
- Security review artifacts live with the repo.

### Negative / Risks
- In-memory rate limiter is single-node (Redis required for multi-instance).
- Access token revocation is TTL-bound without denylist.

### Follow-ups
- Redis rate limiting, MFA, access-token denylist, secret rotation, WAF/API gateway.

## Alternatives Considered

| Option | Why rejected (for now) |
|--------|-------------------------|
| API gateway as only security layer | App must still enforce authz/tenant rules |
| mTLS service mesh first | Premature for current deployment shape |
