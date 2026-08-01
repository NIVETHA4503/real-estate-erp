# Real Estate ERP

Enterprise-grade **Real Estate ERP** backend foundation for a multi-tenant SaaS product sold to real estate companies.

This repository currently contains the **production-ready platform foundation only**. Business modules (properties, leads, deals, tenants, billing, etc.) and the React frontend are intentionally deferred.

## Stack

| Layer | Technology |
|-------|------------|
| Language | Java 25 |
| Framework | Spring Boot 4.x |
| Security | Spring Security (JWT + refresh token prepared, not implemented yet) |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL |
| Migrations | Flyway |
| Pooling | HikariCP |
| API Docs | OpenAPI 3 / springdoc (Swagger UI) |
| Mapping | MapStruct |
| Boilerplate | Lombok |
| Cache | Spring Cache + Caffeine |
| Logging | SLF4J + Logback |
| Tests | JUnit 5, Mockito |
| Build | Maven |

## Architecture

Clean / layered architecture under `com.realestate.erp`:

```
config          Cross-cutting Spring configuration
common          Request context, logging filters
controller      REST adapters (DTOs only)
service         Application service ports
service.impl    Service implementations
repository      Spring Data repositories
entity          JPA entities (never exposed via API)
dto             Request/response records
mapper          MapStruct contracts
security        Security filter chain + JWT placeholders
audit           JPA auditing + @Auditable AOP
exception       Typed exceptions + GlobalExceptionHandler
validation      Custom constraints / groups
response        ApiResponse / PageResponse wrappers
util            Pagination, sorting, dates, security helpers
constants       Shared constants
enums           Error codes and shared enums
specification   JPA Specifications for filter/sort/page
events          Domain event contracts
listener        Async event listeners
scheduler       Scheduled housekeeping hooks
```

### Design rules

- SOLID + constructor injection only (no field injection)
- Entities never leave the persistence boundary — APIs use DTOs / records
- Global exception handling with stable error codes
- UTC timezone, UTF-8 encoding
- Soft-delete + optimistic locking on `BaseEntity`

## Prerequisites

- JDK 25+
- Maven 3.9+
- Docker / Docker Compose (recommended for PostgreSQL)

## Quick start (Docker)

```bash
docker compose up --build
```

- API base: `http://localhost:8080/api`
- Health: `http://localhost:8080/api/v1/health`
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api/v3/api-docs`
- PostgreSQL: `localhost:5432` / `real_estate_erp` / `erp_user` / `erp_password`

## Local development

1. Start PostgreSQL (or use Compose service only):

```bash
docker compose up -d postgres
```

2. Run the application:

```bash
export JAVA_HOME=/path/to/jdk-25
./mvnw spring-boot:run
# or
mvn spring-boot:run
```

Active profile defaults to `dev`. Override with `SPRING_PROFILES_ACTIVE`.

## Configuration highlights

Defined in `src/main/resources/application.yml`:

- PostgreSQL datasource + Hikari pool
- Flyway migrations from `classpath:db/migration`
- JPA auditing (`createdBy` / `modifiedBy` / timestamps)
- CORS from `app.cors.*`
- JWT settings under `app.security.jwt.*` (prepared only)
- Pagination defaults under `app.pagination.*`
- Actuator + springdoc

Profiles:

- `dev` — verbose SQL / debug logging
- `prod` — hardened logging; Swagger gated by `SWAGGER_ENABLED`
- `test` — H2 in-memory, Flyway disabled

## Security status

Authentication is **not implemented** in this foundation.

Prepared already:

- Stateless Spring Security filter chain
- CORS
- Password encoder bean
- JWT properties + `JwtTokenProvider` placeholder
- JSON 401 / 403 handlers
- OpenAPI bearer scheme documentation

All endpoints are currently `permitAll` so the foundation can boot and be explored. JWT access + refresh token flows will be added in a dedicated auth module.

## Foundation features included

- `BaseEntity` (`id`, audit fields, `active`, `deleted`, `version`)
- Global exception handler + `ErrorCode` catalog
- `ApiResponse` / `PageResponse` / `ErrorDetail`
- Validation framework hooks + custom `@NullOrNotBlank`
- Pagination / sorting / filtering utilities + Specifications
- Audit aspect + async audit listener
- Request ID / correlation ID filter + MDC logging
- Health endpoint (`GET /api/v1/health`)
- Dockerfile + docker-compose

## Build & test

```bash
mvn clean verify
```

## Project layout

```
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java/com/realestate/erp/...
    │   └── resources
    │       ├── application.yml
    │       ├── application-dev.yml
    │       ├── application-prod.yml
    │       ├── application-test.yml
    │       ├── logback-spring.xml
    │       ├── db/migration/V1__foundation_schema.sql
    │       └── i18n/messages.properties
    └── test/java/com/realestate/erp/...
```

## Next iterations (not in this PR)

1. JWT authentication + refresh tokens
2. Multi-tenancy
3. Business modules (Property, Lead, Client, Deal, Accounting, …)
4. React + TypeScript + MUI frontend

## License

Proprietary — all rights reserved.
