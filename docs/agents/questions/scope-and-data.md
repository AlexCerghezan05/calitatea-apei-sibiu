# Open questions — Scope and data

## Q-001 · What does the app do, for whom, and where does its data come from?
- **Status:** answered
- **Blocks:** every feature; CONTEXT.md terms; CONTRACTS.md external sources.
- **Who answers:** the repo owner
- **Answer:** (2026-12-10) Project P63 of the Web Avansat catalogue, „Calitatea apei potabile
  pe localități, cu alerte”, Sibiu county. A map of drinking-water quality by locality and
  street, from the public bulletins of Apă-Canal Sibiu („Monitorizare operațională”, ~120
  PDFs). Each locality has a page with its parameters, values, the legal limit (OG 7/2023,
  approved by Legea 96/2024) and the history on a chart; users can subscribe to email
  alerts. For residents of the area (parents, restaurant owners …). Roles: visitor (no
  account), subscriber, admin. Main business rule: "the last analysis" is not "now"; past
  an age threshold the status is "date vechi", not "bun"; a single exceedance is treated
  differently from a repeated one (threshold and rule: Q-006). Technical requirements:
  idempotent and scheduled import, a shared parameter dictionary, a source-PDF link on
  every value, a failed import keeps the old data.
- **Recorded as:** README.md (Scope), CONTEXT.md, D-002, D-004, C-001
- **Confirmed:** 2026-12-10

## Q-002 · Which stack, and which install, build, run, test and lint commands?
- **Status:** answered
- **Blocks:** AGENTS.md sections 2, 3 and 6; the test-first flow; the first /build.
- **Who answers:** the repo owner
- **Answer:** (2026-12-10) Java 21 + Spring Boot 3 with Maven, PostgreSQL 16 with Flyway,
  React + TypeScript (Vite) with npm, built and served by Spring Boot as one service,
  Docker Compose locally, JUnit + Testcontainers, CI on GitHub Actions, with a linter and
  a vulnerable-dependency check in CI.
- **Recorded as:** D-001; AGENTS.md section 2 (commands planned, not run yet)
- **Confirmed:** 2026-12-10

## Q-006 · What is the age threshold for „date vechi”, and how is a single exceedance treated versus a repeated one?
- **Status:** open
- **Blocks:** the status of a locality; alerts; the map colours.
- **Who answers:** the repo owner, after the interview
- **Answer:**
- **Recorded as:**

## Q-008 · Where do the map coordinates come from (sampling point to street or locality): the PDFs, or geocoding, and with which service?
- **Status:** open
- **Blocks:** the map; the punct de prelevare model.
- **Who answers:** the repo owner, after the PDF analysis
- **Answer:**
- **Recorded as:**

## Q-009 · How often does the scheduled import run?
- **Status:** open
- **Blocks:** the import schedule (D-004).
- **Who answers:** the repo owner
- **Answer:**
- **Recorded as:**

## Q-011 · Are the Brașov county localities in the app?
- **Status:** open
- **Blocks:** the import filter; the map extent.
- **Who answers:** the repo owner
- **Answer:**
- **Recorded as:**
