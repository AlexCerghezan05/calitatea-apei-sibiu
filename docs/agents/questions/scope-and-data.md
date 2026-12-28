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
- **Status:** answered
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
- **Answer:** (2026-12-28) Yes: geocoded once with Nominatim, within its policy (at most 1 request per
  second, own User-Agent), results kept in the repo and checked by hand, with the OpenStreetMap
  attribution visible on the map.
- **Recorded as:** D-012
- **Confirmed:** 2026-12-28

## Q-009 · How often does the scheduled import run?
- **Status:** answered
- **Blocks:** the import schedule (D-004).
- **Who answers:** the repo owner
- **Proposed answer:** (2026-12-28) Once a day. The site probably keeps a single bulletin per sampling
  point, so the history only builds up from our first import, and a bulletin replaced between two
  imports is lost. **The scheduled import must therefore run in production as early as possible,**
  before the chart and the map. A daily run is light: one page, then only new or changed PDFs
  (the server answers 304 to `If-Modified-Since`).
- **Evidence:** `DATA.md`; 123 links, one per sampling point with one sure exception (Șaguna);
  uploads in every month from February to December 2026.
- **Answer:** (2026-12-28) Daily, at a fixed hour at night, Romanian time (Europe/Bucharest). The exact
  hour is set in the import plan.
- **Recorded as:** here; D-004 points to this question
- **Confirmed:** 2026-12-28

## Q-011 · Are the Brașov county localities in the app?
- **Status:** answered
- **Blocks:** the import filter; the map extent.
- **Who answers:** the repo owner
- **Proposed answer:** (2026-12-28) Yes, all 20 bulletins: 12 for localities in Brașov county and 8 for
  Făgăraș, which is in the same county (the owner confirmed they are treated together). They come
  from the same page, laboratory and layout, so leaving them out would need an extra filter. Each
  locality keeps its county, and the map extent covers both areas. The app's description, today
  only „județul Sibiu” (README.md), would name both.
- **Evidence:** `DATA.md`: 3 of the 10 analysed bulletins are from Brașov county.
- **Answer:** (2026-12-28) Yes, all 20 bulletins from Brașov county, Făgăraș included, with the county
  shown next to the locality.
- **Recorded as:** README.md (Scope); C-001
- **Confirmed:** 2026-12-28

## Q-020 · Which limit do we show when the bulletin and the law differ (lead: 10 or 5 μg/l)?
- **Status:** answered
- **Blocks:** the valoare limită of lead in the parameter dictionary; the depășire rule for it.
- **Who answers:** the repo owner
- **Context:** the bulletins print 10 μg/l. OG 7/2023, annex 1, table B, note 6 asks for 5 μg/l from
  1 January 2026 at least at the supply point of the domestic distribution system, and allows
  10 μg/l elsewhere until 1 January 2036 (`SOURCES.md`).
- **Answer:** (2026-12-28) Limits in the dictionary have a validity period (from / to) and the cited
  article of law. A sample is compared with the limit valid on its sampling date. The limit printed
  in the PDF is kept only as information. For lead, which of the two values in force since
  1 January 2026 applies to our samples: Q-022.
- **Recorded as:** D-013; SOURCES.md
- **Confirmed:** 2026-12-28

## Q-021 · When are two links on the page the same punct de prelevare?
- **Status:** answered
- **Blocks:** the punct de prelevare model; the history chart.
- **Who answers:** the repo owner
- **Context:** „Str. Șaguna” (2025) and „Str. Andrei Șaguna” (2026) are two links, but both PDFs are
  titled „Sibiu, str. A. Șaguna”. Titles have no fixed layout (`DATA.md`).
- **Answer:** (2026-12-28) If the title and the sampling place in the PDF are identical, it is the same
  punct de prelevare with two bulletins (history); the name on the site becomes an alias.
- **Recorded as:** D-014
- **Confirmed:** 2026-12-28

## Q-022 · Which lead limit applies to our samples from 1 January 2026: 10 or 5 μg/l?
- **Status:** answered
- **Blocks:** the lead entry in the parameter dictionary; the depășire rule for lead.
- **Who answers:** the repo owner, maybe after asking the Apă-Canal Sibiu laboratory
- **Context:** since 1 January 2026 two values are in force at once, by place (OG 7/2023, annex 1,
  table B, note 6; quoted in `SOURCES.md`): 5 μg/l at least at the supply point of the domestic
  distribution system, 10 μg/l as the general maximum until 1 January 2036. The date alone
  does not choose between them, and the bulletins give a street, not the kind of place (consumer's
  tap or supply point). In the 10 analysed bulletins lead appears once, <1,52 μg/l, under both.
- **Answer:** (2026-12-28) The cautious option: 5 μg/l for samples from 1 January 2026. Next to the
  value, the app explains that 10 μg/l stays the limit at the consumer's tap until 1 January 2036,
  quoting note 6. To be reviewed if the Apă-Canal laboratory says where the samples are taken.
- **Recorded as:** D-015 (proposed)
- **Confirmed:** 2026-12-28
