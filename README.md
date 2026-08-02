# Real Estate ERP

Enterprise-grade **Real Estate ERP** backend foundation for a multi-tenant SaaS product sold to real estate companies.

This repository contains the **production-ready platform foundation**. Business domain modules and the React frontend are deferred.

## Stack

| Layer | Technology |
|-------|------------|
| Language | Java 25 |
| Framework | Spring Boot 4.x |
| Security | Spring Security (JWT + refresh prepared, not implemented yet) |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL |
| Migrations | Flyway |
| Pooling | HikariCP |
| Cache | Spring Cache + Caffeine (Redis ready in Compose) |
| Storage port | Local FS now → S3 / Azure / MinIO later |
| API Docs | OpenAPI 3 / springdoc |
| Mapping | MapStruct |
| Build | Maven |

## Target architecture

```
React → Spring Boot REST (/api/v1) → Service → Repository → PostgreSQL
                                         ↘ Redis (cache/session later)
                                         ↘ S3/MinIO (files)
                                         ↘ Elasticsearch (search later)
```

## Multi-tenant model

- `Company` is the SaaS tenant root
- Every `BaseEntity` has optional `company` (`company_id`)
- APIs expose **UUID `publicId` only** — internal `Long id` stays private
- Soft delete uses `deletedAt` + `deletedBy` (not a boolean flag)

## Package map (`com.realestate.erp`)

```
tenant          TenantContext / holder
storage         FileStorageService (+ local impl)
email           EmailService (noop impl)
sms             SmsService (noop impl)
notification    Strategy pattern (EMAIL/SMS/WHATSAPP/PUSH)
audit           AuditLog persistence + @Auditable AOP
activity        ActivityLog (login/logout/download/…)
events          DomainEventPublisher + lifecycle events
lookup          Country / State / District / LookupValue
company         Multi-tenant company API
```

## Foundation features

1. Multi-tenant `Company` entity + `/api/v1/companies`
2. Soft delete audit trail (`deletedAt` / `deletedBy`)
3. Public UUID identifiers
4. File storage abstraction
5. Email / SMS ports
6. Notification framework (Strategy)
7. Spring domain events → audit + notification pipeline
8. Enterprise `audit_log` table
9. `activity_log` for user actions
10. `application_config` (GST, currency, SMTP, OTP, max login attempts, …)
11. Lookup tables (geo + Gender / Document Type / Payment Mode)
12. `BaseRepository<T, Long>` + `AbstractCrudService`
13. API versioning via `/api/v1`

## Quick start

```bash
docker compose up --build
```

- Health: `http://localhost:8080/api/v1/health`
- Companies: `http://localhost:8080/api/v1/companies`
- Swagger: `http://localhost:8080/api/swagger-ui.html`
- PostgreSQL: `localhost:5432`
- Redis: `localhost:6379`
- MinIO (optional profile): `docker compose --profile storage up`

## Local run

```bash
docker compose up -d postgres redis
export JAVA_HOME=/path/to/jdk-25
mvn spring-boot:run
```

```bash
mvn clean verify
```

## Security status

JWT authentication is implemented:

- `POST /api/v1/auth/login` — companyCode + username/email + password
- `POST /api/v1/auth/refresh` — rotate refresh token
- `POST /api/v1/auth/logout` — revoke refresh token
- `GET /api/v1/auth/me` — current user profile

Demo seed (Flyway V4): company `DEMO001`, user `admin` / `ChangeMe@123`

Protected APIs require `Authorization: Bearer <accessToken>`. Health, Swagger, and auth login/refresh/logout remain public.

## Next iterations

1. JWT access + refresh tokens
2. Tenant resolution filter from JWT / header
3. S3/MinIO `FileStorageService` implementation
4. SMTP / SMS provider implementations
5. Business modules (Property, Lead, Client, Deal, …)
6. React + TypeScript + MUI frontend
7. Elasticsearch search

## License

Proprietary — all rights reserved.
