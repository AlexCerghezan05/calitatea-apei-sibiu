# Decisions superseded — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
> Decisions that no longer apply. **Never obeyed**; read only to explain old code or a
> past choice. Each points to the entry that replaced it. `ledger-lint.py --fix`
> keeps this file in sync: superseded entries move here from `DECISIONS.md`, and
> their index lines move here from its index.
<!-- graffino-agentic:end -->

## Index
- D-001 · Stack, layout and checks · _superseded-by D-008_

---

## D-001 · Stack, layout and checks
- **Status:** superseded-by D-008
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
