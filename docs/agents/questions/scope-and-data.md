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
- **Status:** investigating
- **Blocks:** the map; the punct de prelevare model.
- **Who answers:** the repo owner, after the PDF analysis
- **Proposed answer:** (2026-12-28) Geocoding, because the PDFs hold no coordinates, only a locality
  and usually a street, without a number. Each sampling point is geocoded once, checked by hand and
  kept with its precision (street or locality) in a file in the repo; the import never calls a
  geocoding service. A new point stays without coordinates, and off the map, until it is added.
  Service: OpenStreetMap Nominatim, within its usage policy
  (https://operations.osmfoundation.org/policies/nominatim/): at most 1 request per second, one
  thread, own User-Agent, results cached, attribution shown. About 123 points fit a one-time run.
- **Evidence:** `DATA.md`; the policy, read 2026-12-28.
- **Answer:**
- **Recorded as:**

## Q-009 · How often does the scheduled import run?
- **Status:** investigating
- **Blocks:** the import schedule (D-004).
- **Who answers:** the repo owner
- **Proposed answer:** (2026-12-28) Once a day. The site probably keeps a single bulletin per sampling
  point, so the history only builds up from our first import, and a bulletin replaced between two
  imports is lost. **The scheduled import must therefore run in production as early as possible,**
  before the chart and the map. A daily run is light: one page, then only new or changed PDFs
  (the server answers 304 to `If-Modified-Since`).
- **Evidence:** `DATA.md`; 123 links, one per sampling point with one sure exception (Șaguna);
  uploads in every month from February to December 2026.
- **Answer:**
- **Recorded as:**

## Q-011 · Are the Brașov county localities in the app?
- **Status:** investigating
- **Blocks:** the import filter; the map extent.
- **Who answers:** the repo owner
- **Proposed answer:** (2026-12-28) Yes, all 20 bulletins: 12 for localities in Brașov county and 8 for
  Făgăraș, which is in the same county (the owner confirmed they are treated together). They come
  from the same page, laboratory and layout, so leaving them out would need an extra filter. Each
  locality keeps its county, and the map extent covers both areas. The app's description, today
  only „județul Sibiu” (README.md), would name both.
- **Evidence:** `DATA.md`: 3 of the 10 analysed bulletins are from Brașov county.
- **Answer:**
- **Recorded as:**

## Q-020 · Which limit do we show when the bulletin and the law differ (lead: 10 or 5 μg/l)?
- **Status:** open
- **Blocks:** the valoare limită of lead in the parameter dictionary; the depășire rule for it.
- **Who answers:** the repo owner
- **Context:** the bulletins print 10 μg/l. OG 7/2023, annex 1, table B, note 6 asks for 5 μg/l from
  1 January 2026 at least at the supply point of the domestic distribution system, and allows
  10 μg/l elsewhere until 1 January 2036 (`SOURCES.md`).
- **Answer:**
- **Recorded as:**

## Q-021 · When are two links on the page the same punct de prelevare?
- **Status:** open
- **Blocks:** the punct de prelevare model; the history chart.
- **Who answers:** the repo owner
- **Context:** „Str. Șaguna” (2025) and „Str. Andrei Șaguna” (2026) are two links, but both PDFs are
  titled „Sibiu, str. A. Șaguna”. Titles have no fixed layout (`DATA.md`).
- **Answer:**
- **Recorded as:**
