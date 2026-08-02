# IAM Security Review Report

**Module:** Authentication & Authorization  
**Branch:** `feature/iam-authentication`  
**Reviewer role:** Principal Security Architect  
**Date:** 2026-08-02  
**Build gate:** `mvn clean verify` — PASS

---

## Executive summary

A full enterprise security audit was performed against the IAM module. Findings were remediated **without changing public API contracts** (same endpoints, request/response shapes, and happy-path behavior). Hardening focused on OWASP Top 10, JWT/refresh-token threats, multi-tenant isolation, operational resilience, and clean architecture.

---

## Audit checklist

| Area | Status before | Status after |
|------|---------------|--------------|
| SQL Injection | Pass (JPA parameterized) | Pass |
| XSS | Pass (JSON APIs, no HTML render) | Pass |
| CSRF | Acceptable (stateless Bearer) | Documented + confirmed |
| Broken Authentication | Partial | Hardened |
| IDOR / tenant isolation | Weak on Company APIs | Hardened |
| JWT vulnerabilities | Partial | Hardened |
| Refresh token vulnerabilities | Partial | Hardened (reuse detection) |
| HTTP security headers | Missing | Added |
| Password policy | Weak (`@Size` only) | Strong policy validator |
| Brute-force protection | Account lockout only | Lockout + IP rate limit |
| Session fixation | N/A (stateless) | Confirmed |
| Token revocation | Refresh only | Refresh + reuse family revoke |
| Rate limiting | Missing | Added (login/refresh) |
| Multi-tenant isolation | Partial | Claim binding + service checks |
| Sensitive logging | Mostly OK | Hardened (no token/hash logs) |
| Performance | Signing key rebuilt each call | Cached key + service split |
| SOLID / clean architecture | Monolithic AuthService | Split attempt/token services |
| Duplicate code | Some | Reduced |
| Transaction boundaries | OK | Safer activity logging |
| Exception handling | OK | Idempotent logout |
| Test coverage | Basic | Expanded |

---

## Findings & improvements made

### 1. OWASP / Broken Authentication
- Constant-time style login path: dummy BCrypt verify when user/company unknown (reduces user enumeration timing).
- Uniform `INVALID_CREDENTIALS` for unknown company/user/bad password.
- Company eligibility checks (inactive / suspended / expired tenants rejected).
- BCrypt strength raised to **12**.

### 2. Password policy
- Added `@StrongPassword` / `StrongPasswordValidator` (upper, lower, digit, special, 8–100).
- Applied to `LoginRequestDto` (compatible with seed password `ChangeMe@123`).

### 3. JWT hardening
- Cached HMAC signing key (`@PostConstruct`).
- Enforced **issuer + audience** validation.
- Added `nbf` and **30s clock skew**.
- Reject secrets shorter than 256 bits.
- Access-token path reloads principal from DB (authorities not trusted solely from JWT).
- JWT filter binds `cid` claim to user’s company (`TENANT_MISMATCH` path).
- Password hash **removed** from `AuthenticatedUser` security context.

### 4. Refresh token hardening
- Extracted `RefreshTokenService`.
- **Reuse detection:** presenting a revoked refresh token revokes all active tokens for that user.
- Logout uses non-reuse lookup (`findUsable`) → idempotent logout without false reuse alarms.
- Refresh tokens remain stored as SHA-256 hashes only.

### 5. Brute-force & rate limiting
- Existing account lockout retained via `LoginAttemptService` + `MAX_LOGIN_ATTEMPTS`.
- New in-memory sliding-window limiter on `/auth/login` and `/auth/refresh` (configurable; Redis recommended for multi-node).

### 6. HTTP security headers
Spring Security headers enabled:
- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- HSTS (1 year, includeSubDomains, preload)
- `Referrer-Policy: no-referrer`
- Permissions-Policy (camera/mic/geo disabled)
- Cache-Control defaults for secured responses

### 7. CSRF / Session fixation
- CSRF remains disabled (Bearer token API, no cookie session) — correct for this design.
- `SessionCreationPolicy.STATELESS` prevents server session fixation.

### 8. Multi-tenant isolation / IDOR
- JWT filter enforces company public-id claim match.
- `/auth/me` validates principal company vs DB company.
- `CompanyService` scopes get/list to current tenant unless `ROLE_SUPER_ADMIN`.

### 9. Sensitive data logging
- JWT filter logs only generic rejection (no token material).
- Lockout logs user public id only (no credentials).
- Activity logging failures no longer fail authentication transactions.

### 10. Architecture / SOLID / transactions
- Split `LoginAttemptService`, `RefreshTokenService` from `AuthServiceImpl`.
- Client IP resolution centralized in `ClientIpResolver` (X-Forwarded-For / X-Real-IP).
- Activity log wrapped to avoid TX rollback on secondary failures.

### 11. Tests added/updated
- `AuthServiceImplTest` updated for new collaborators
- `JwtTokenProviderTest` (audience)
- `AuthRateLimiterTest`
- `StrongPasswordValidatorTest`
- Existing auth controller integration flow still green

---

## Residual risks / next hardening (not blocking)

1. **Access-token denylist / short TTL + introspection** for immediate access revocation on logout-all.
2. **Redis-backed rate limiter** for horizontal scale-out.
3. **CAPTCHA / step-up MFA** after repeated failures.
4. **Rotate JWT secrets** via key versioning (`kid` header).
5. **Argon2id** evaluation as password hasher (migration plan required).
6. **Device binding / refresh token families** with explicit family IDs.
7. **WAF / API gateway** rate limits in front of the service.

---

## Verification

```bash
mvn clean verify
```

Result: **PASS**

Demo credentials unchanged:
- Company: `DEMO001`
- User: `admin` / `ChangeMe@123`
