# Decisions — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
> Constraints the code must obey. Status: `approved` (obey) · `proposed` (do not
> build on it) · `superseded-by <ID>` (kept to explain old code).
> Adding or changing an entry needs the user's OK (AGENTS.md → The gate).
<!-- graffino-agentic:end -->

## Index
- D-001 · Stack, layout and checks
- D-002 · Data source: Apă-Canal Sibiu only
- D-003 · Hosting and release
- D-004 · Import rules

---

## D-001 · Stack, layout and checks
- **Status:** approved
- **Rule:**
  - Backend: Java 21 + Spring Boot 3, built with Maven through the wrapper (`./mvnw`,
    `mvnw.cmd` on Windows). The Maven project lives at the repo root (`pom.xml`, `src/`).
  - Database: PostgreSQL 16. The schema changes only through Flyway migrations.
  - Frontend: React + TypeScript (Vite) in `frontend/`, with npm. Maven builds it
    (frontend-maven-plugin) and Spring Boot serves it: one service, one jar, one image.
  - Local: Docker Compose (app + Postgres).
  - Tests: JUnit 5 + Testcontainers against a real PostgreSQL 16 (no in-memory database).
  - Checks: Spotless (google-java-format) for Java; ESLint and `tsc --noEmit` for the
    frontend; vulnerable dependencies with `npm audit --omit=dev` and OSV-Scanner
    (google/osv-scanner) on `pom.xml` and `frontend/package-lock.json`, which needs no API
    key and no secret. All of them run in CI.
  - CI: GitHub Actions.
- **Why:** the stack of the owner's previous project (Q-002). The course (Lab 2) requires a
  linter in CI.
- **Evidence:** the owner's answer to Q-002 and the plan review, 2026-12-10: Spotless over
  Checkstyle, and OSV-Scanner instead of OWASP dependency-check, chosen by the owner.
- **Confirmed:** 2026-12-10

## D-002 · Data source: Apă-Canal Sibiu only
- **Status:** approved
- **Rule:** the only data source, for now, is the public bulletins of Apă-Canal Sibiu, section
  „Monitorizare operațională” of https://www.apacansb.ro/clienti/calitatea-apei/ (C-001).
  A new source needs a new decision.
- **Why:** the project brief (P63) names this source; it covers Sibiu, Avrig, Cisnădie,
  Șelimbăr, Făgăraș, communes of Sibiu county and a few of Brașov county (~120 PDFs).
- **Evidence:** the owner's answer to Q-001, 2026-12-10.
- **Confirmed:** 2026-12-10

## D-003 · Hosting and release
- **Status:** approved
- **Rule:** the app runs on an Azure virtual machine (Ubuntu, region Spain Central), behind
  Caddy for HTTPS. GitHub Actions builds the image and publishes it to ghcr.io; every merge
  to `main` deploys automatically. Details are open (Q-007).
- **Why:** the owner's chosen setup.
- **Evidence:** the owner's answer to Q-005, 2026-12-10.
- **Confirmed:** 2026-12-10

## D-004 · Import rules
- **Status:** approved
- **Rule:**
  - The import is idempotent: importing the same bulletin again duplicates nothing.
  - The import runs on a schedule (how often: Q-009).
  - Every stored value keeps the link to its source PDF.
  - Parameter names and units go through one shared parameter dictionary.
  - A failed import neither deletes nor changes the data already stored.
- **Why:** technical requirements of the project brief (P63).
- **Evidence:** the owner's answer to Q-001, 2026-12-10.
- **Confirmed:** 2026-12-10
