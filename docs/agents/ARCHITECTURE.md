# Architecture — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
> How this repo is built, generated from the code at backfill and kept current by
> whoever changes the structure. The code wins: when this page is wrong, fix it.
<!-- graffino-agentic:end -->

## Overview
One Spring Boot 4.1 service (Java 21) with PostgreSQL 16, serving the React app and its
JSON API from one jar (D-008). Built so far: login with a server-side session, CSRF and a
login rate limit (D-005, D-006); required settings and test accounts (D-007); the API spec
(C-002); the home and login screens (DS-cas-home, DS-cas-login). Not built yet: the bulletin
import from Apă-Canal Sibiu (D-002, D-004, C-001), localities, statuses, the map, alerts.

## Parts
| Part | Path | Responsibility | Talks to |
|---|---|---|---|
| App entry | `src/main/java/ro/calitateaapei/Application.java` | starts Spring Boot | — |
| Required settings | `…/config/RequiredSettings.java` | stops the start when a required variable or the single profile (`dev`/`prod`/`test`) is missing (D-007) | environment |
| Auth | `…/auth/` (`SecurityConfig`, `AuthController`, `LoginRateLimiter`, `Account`) | JSON login/logout, CSRF cookie, BCrypt, session id change, 401/403, rate limit (D-005, D-006) | `users`, `login_attempts`, Spring Session |
| Users | `…/user/` (`UserRepository`, `Role`, `Emails`) | accounts by normalized email, role from `users.role` | `users` |
| Seed | `…/seed/AccountSeed.java` | creates the ABONAT and ADMIN test accounts if missing (D-007) | `users` |
| API routes | `…/health/`, `…/me/`, `…/admin/` | `/api/health`, `/api/me`, `/api/admin/ping` (C-002) | PostgreSQL |
| SPA routes | `…/web/SpaController.java` | answers `/login` with `index.html`, so a reload keeps the page (PATTERN-003) | static files |
| Frontend | `frontend/src/` | `App.tsx` (routes `/`, `/login`), `Header`, `HomePage`, `LoginPage`, `theme.ts`, `tokens.css`; `api.ts` is the only caller of C-002 | `/api/**` |
| Migrations | `src/main/resources/db/migration/` | V1 users, V2 Spring Session, V3 login_attempts (Flyway) | PostgreSQL |
| Tests | `src/test/java/ro/calitateaapei/` | integration tests over real HTTP against `postgres:16` in Testcontainers (PATTERN-001, PATTERN-002) | the running app |

## Data flow
Browser → React app (served from the jar's `static/`) → `frontend/src/api.ts` → `/api/**` with
the `SESSION` cookie and `X-XSRF-TOKEN` → Spring Security → controller → PostgreSQL (JDBC).
Login: `AuthController` asks `LoginRateLimiter` (429 when blocked), authenticates against
`users` (BCrypt), records the attempt, changes the session id and stores the context in the
JDBC session.

## State and storage
| What | Where | Owner | Notes |
|---|---|---|---|
| Accounts | table `users` | `user/`, `seed/` | email normalized, `password_hash` BCrypt, role `ABONAT`/`ADMIN` |
| Sessions | tables `spring_session`, `spring_session_attributes` | Spring Session JDBC | survive a redeploy (D-005) |
| Login attempts | table `login_attempts` | `LoginRateLimiter` | email, IP, time, success; nothing deletes rows yet (Q-015); IP not used (Q-013) |
| Theme choice | browser `localStorage`, key `cas-theme` | `frontend/src/theme.ts` | display preference only (DESIGN.md → Theme) |

## Configuration
| Name | Where set | Used by | Notes |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | environment / compose | `RequiredSettings` | exactly one of `dev`, `prod`; `test` only in tests |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | `.env` / environment | `application.yml` datasource | always required |
| `SEED_ABONAT_EMAIL`, `SEED_ADMIN_EMAIL` | `.env` / environment | `AccountSeed` | `dev` and `prod` |
| `SEED_ABONAT_PASSWORD`, `SEED_ADMIN_PASSWORD` | `.env` | `AccountSeed` | `dev` only, plain, hashed at start |
| `SEED_ABONAT_PASSWORD_HASH`, `SEED_ADMIN_PASSWORD_HASH` | environment | `AccountSeed` | `prod` only, BCrypt hashes |
| `APP_PORT` | `.env`, optional | `docker-compose.yml`, `frontend/vite.config.ts`, the dev run command (AGENTS.md section 2) | the app's port on the host in dev, 8081 when not set; 8080 in the container (Q-017) |
| `POSTGRES_DB` | `.env` | `docker-compose.yml` | database name for the local `db` service |
<!-- names only, never values -->

## Build, deploy, runtime
Maven builds the frontend (frontend-maven-plugin, Node from `pom.xml`) into
`target/classes/static`, then one jar. The `Dockerfile` builds that jar and runs it on
`eclipse-temurin:21-jre` as a non-root user. Locally, `docker compose up --build` runs the app
(:8081 on the host, `APP_PORT`; profile `dev`), `postgres:16` and Mailpit. CI (`.github/workflows/ci.yml`) runs Spotless,
ESLint, `tsc`, `./mvnw -B verify`, `npm audit`, OSV-Scanner and the ledger lint in one job.
Planned, not built: GitHub Actions publishes the image to ghcr.io and deploys it to an Azure VM
behind Caddy on every merge to `main` (D-003; details Q-007). See AGENTS.md sections 2 and 5.

## Boundaries
- Only `frontend/src/api.ts` calls the API; the API's shape is C-002.
- The role comes only from `users.role`, never from a request (D-005).
- The schema changes only through Flyway migrations; an applied migration is never edited.
- Time for the rate limit is the database's `now()` (D-006).
