# Lira Backend

Spring Boot 3.3 / Java 21 backend for the Lira project-workspace application, implementing
the API contract from the frontend handoff document (auth, users, projects, tasks,
notifications, dashboard, reports, readiness).

## Stack

- Java 21, Spring Boot 3.3
- Spring Web, Spring Data JPA, Spring Security
- H2 (file-based, persists to `./data/liradb`)
- Flyway migrations (`src/main/resources/db/migration`)
- JWT access + refresh tokens (jjwt)
- springdoc-openapi (Swagger UI at `/docs`)

## Running it

Requires JDK 21 and Maven (or use your IDE's built-in Maven support).

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`. Flyway runs automatically on startup and creates
+ seeds an H2 database file at `./data/liradb.mv.db` (V1__init.sql = schema, V2__seed.sql =
demo data). Delete the `data/` folder to reset to a clean seeded state.

- Swagger UI: `http://localhost:8080/docs`
- H2 console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/liradb`, user `sa`, blank password)

## Seeded demo login

All seeded users share the password `password`:

| employeeId | role             |
|------------|------------------|
| LIR-001    | Project Manager  |
| LIR-002    | Developer        |
| LIR-003    | Developer        |
| LIR-004    | UI/UX Designer   |

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"employeeId":"LIR-001","password":"password"}'
```

Use the returned `accessToken` as `Authorization: Bearer <token>` on every other endpoint.

## Configuration

Key settings live in `src/main/resources/application.yml`:

- `lira.cors.allowed-origins` — defaults to `http://localhost:4200` (the Angular dev server).
- `lira.jwt.secret` — override via the `LIRA_JWT_SECRET` env var in real deployments; never
  ship the default dev secret to production.
- `lira.jwt.access-token-minutes` / `lira.jwt.refresh-token-days` — token lifetimes.

## Project layout

```
com.lira
  auth        # login/register/refresh, RefreshToken entity
  user        # AppUser entity, /api/users*, /api/users/me
  project     # Project, ProjectMember, ProjectInvitation, /api/projects*
  task        # Task entity, /api/tasks*
  notification# Notification entity, /api/notifications*
  dashboard   # /api/dashboard aggregation
  report      # /api/reports aggregation
  readiness   # /api/readiness aggregation
  config      # SecurityConfig, OpenApiConfig
  common
    security  # JwtService, JwtAuthFilter, UserPrincipal, CurrentUser
    exception # ApiException, GlobalExceptionHandler (matches the error body contract)
    dto       # ErrorResponse
```

## Notes on the API contract

- All endpoints under `/api/**` require `Authorization: Bearer <accessToken>` except
  `/api/auth/login`, `/api/auth/register`, `/api/auth/refresh`.
- Response DTOs preserve the exact camelCase field names and enum strings specified in the
  handoff doc (`UserDto`, `ProjectDto`, `TaskDto`, `NotificationDto`, dashboard/report/readiness
  shapes) so the Angular `ApiService` can swap its mock `of(...)` calls for `HttpClient` calls
  with no DTO changes.
- Collection endpoints return `[]`, never `null`.
- Validation errors return `400` with a `fieldErrors` map; not-found returns `404`; duplicate
  employee ID / email / project code returns `409`; business-rule failures (e.g. developer not
  on the project, `dueDate` before `startDate`) return `422` — matching `GlobalExceptionHandler`.
- `progress` on `Project` and the dashboard's readiness figure are stored/derived rather than
  hardcoded, per the handoff doc's instruction not to hardcode mock fallback values.

## What's stubbed / left for you

- **Avatar upload storage** (section 10, item 8) — `avatarUrl` is a plain string column today;
  wire up actual file storage (S3, local disk, etc.) and an upload endpoint when you need it.
- **Pagination** is implemented for `/api/projects` (`page`, `size`); add it to `/api/tasks`,
  `/api/users`, `/api/notifications`, `/api/reports` as those collections grow, per section 8.
- **Audit logging** (section 10, item 8) is not implemented.
- **Admin-only enforcement** — `POST /api/users` and `PATCH /api/users/{id}` are wired up but
  not yet role-gated; add a `@PreAuthorize("hasRole('PROJECT_MANAGER')")`-style check (or
  similar) once you finalize the app's role model.
- I could not run `mvn compile` / `mvn test` in this sandbox (no network access to resolve
  Maven dependencies), so please run `mvn spring-boot:run` or `mvn test` locally as a first
  sanity check after downloading.
