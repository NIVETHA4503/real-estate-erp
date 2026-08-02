# ADR-002: JWT Authentication

| Field | Value |
|-------|-------|
| Status | Accepted |
| Date | 2026-08-02 |
| Deciders | Security / Platform Architecture |
| Related | ADR-001, ADR-004 |

## Context

The platform needs stateless authentication suitable for a React SPA + REST API, with short-lived access credentials and rotatable long-lived sessions, while remaining horizontally scalable.

## Decision

Implement **JWT access tokens + server-tracked refresh tokens**:

### Access token
- Signed JWT (HMAC, secret ≥ 256 bits).
- Short TTL (default 15 minutes).
- Claims: `sub`, `iss`, `aud`, `uid` (user publicId), `cid` (company publicId), `ccode`, `typ=access`, `auth` (roles/permissions snapshot).
- Validated for issuer, audience, expiry, and clock skew (±30s).
- Principal is **reloaded from DB** on each request (authorities not trusted solely from JWT).

### Refresh token
- Signed JWT with `typ=refresh` + persisted **SHA-256 hash** in `refresh_token`.
- Longer TTL (default 7 days).
- Rotated on every refresh; old token revoked and linked via `replaced_by`.
- **Reuse detection**: presenting a revoked refresh token revokes all active tokens for that user.

### Endpoints
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `GET /api/v1/auth/me`

### Supporting controls
- BCrypt password hashing (strength 12).
- Account lockout after configured failed attempts.
- IP rate limiting on login/refresh.
- Stateless session policy (`SessionCreationPolicy.STATELESS`).
- CSRF disabled (Bearer tokens; no cookie session).

## Consequences

### Positive
- Stateless API scaling; no sticky sessions.
- Refresh rotation + reuse detection raises stolen-token cost.
- Multi-tenant claims enable early isolation in the filter chain.

### Negative / Risks
- Access tokens cannot be instantly revoked without a denylist (mitigate with short TTL).
- Secret management is critical (`JWT_SECRET` must be production-managed).

### Follow-ups
- Access-token denylist / `jti` blocklist for logout-all.
- Key rotation with `kid`.
- MFA / step-up authentication.

## Alternatives Considered

| Option | Why rejected (for now) |
|--------|-------------------------|
| Opaque server sessions only | Harder for SPA + multi-instance without sticky/Redis session store first |
| OAuth2/OIDC Authorization Server | Heavier for Phase-1; can wrap later |
| Cookie-based JWT | CSRF complexity for SPA; Bearer chosen intentionally |
