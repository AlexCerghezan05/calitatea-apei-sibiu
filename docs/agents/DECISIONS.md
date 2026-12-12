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
- D-005 · Autentificare: sesiune în cookie, BCrypt, CSRF
- D-006 · Rate limit la login, ținut în baza de date
- D-007 · Configurație: fără valori de rezervă, conturi de test din variabile
- D-008 · Stack, layout și verificări (Spring Boot 4.1) · _proposed_
- D-009 · TypeScript 6.0.x în frontend · _proposed_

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

## D-005 · Autentificare: sesiune în cookie, BCrypt, CSRF
- **Status:** approved
- **Rule:**
  - Login cu email și parolă: `POST /api/auth/login`, corp JSON (C-002). Emailul se
    normalizează (spații scoase, litere mici) la salvare și la login.
  - Parolele se salvează doar ca hash BCrypt.
  - Sesiunea e pe server, în PostgreSQL (Spring Session JDBC, tabele prin Flyway). Cookie-ul
    de sesiune e `HttpOnly`, `Secure`, `SameSite=Lax`. ID-ul sesiunii se schimbă la login.
    Niciun token în `localStorage` sau `sessionStorage`.
  - Protecție CSRF pe orice cerere care schimbă ceva, inclusiv login și logout: cookie
    `XSRF-TOKEN` lizibil din JS și header `X-XSRF-TOKEN` (modul SPA din Spring Security).
  - Rolul (`ABONAT`, `ADMIN`) vine doar din `users.role`, niciodată din cerere.
    Vizitatorul nu are cont.
  - Fără login: 401. Rol greșit sau CSRF lipsă: 403. Logout: `POST /api/auth/logout`
    invalidează sesiunea.
- **Why:** cerința owner-ului pentru scaffold. Sesiunea stă în baza de date pentru că fiecare
  merge pe `main` face deploy (D-003): una ținută în memorie i-ar deloga pe toți la fiecare deploy.
  `Lax`, nu `Strict`: linkurile din emailurile de alertă trebuie să deschidă site-ul cu sesiune.
- **Evidence:** cererea și răspunsurile owner-ului la planul scaffold-ului, 2026-12-10
  (întrebările 4 și 6).

## D-006 · Rate limit la login, ținut în baza de date
- **Status:** approved
- **Rule:**
  - 5 login-uri eșuate pentru același email normalizat în 15 minute → orice încercare
    următoare primește 429 cu `Retry-After` (secundele până iese din fereastră cea mai
    veche dintre eșecurile numărate), chiar și cu parola corectă.
  - Încercările stau în tabela `login_attempts` (supraviețuiesc repornirii). Încercările
    respinse cu 429 nu se salvează, deci nu prelungesc blocarea.
  - IP-ul se salvează, dar nu se blochează după el: în spatele lui Caddy ar cere încredere
    în `X-Forwarded-For` (Q-013).
  - Fereastra se măsoară cu ceasul bazei de date (`now()`).
  - Regula numără eșecurile din fereastră; un login reușit nu le șterge pe cele anterioare
    (citirea literală a regulii; de confirmat).
- **Why:** protecție la ghicirea parolelor; cerința owner-ului.
- **Evidence:** răspunsul owner-ului la întrebarea 3 din planul scaffold-ului, 2026-12-10.

## D-007 · Configurație: fără valori de rezervă, conturi de test din variabile
- **Status:** approved
- **Rule:**
  - Nicio valoare implicită în cod sau în configurație pentru setările obligatorii. Dacă
    una lipsește sau e goală, aplicația nu pornește și numește variabila.
  - Mereu obligatorii: `DB_URL`, `DB_USER`, `DB_PASSWORD`.
  - Exact un profil activ dintre `dev`, `prod` și `test` (`test` doar în teste). Fără profil
    sau cu mai multe, aplicația nu pornește.
  - `dev`: `SEED_ABONAT_EMAIL`, `SEED_ABONAT_PASSWORD`, `SEED_ADMIN_EMAIL`,
    `SEED_ADMIN_PASSWORD`, parole în clar, transformate în hash BCrypt la pornire.
  - `prod`: `SEED_ABONAT_EMAIL`, `SEED_ABONAT_PASSWORD_HASH`, `SEED_ADMIN_EMAIL`,
    `SEED_ADMIN_PASSWORD_HASH`, doar hash-uri BCrypt, niciodată parole în clar. Un hash care
    nu e BCrypt oprește pornirea.
  - Seed-ul creează câte un cont de test ABONAT și ADMIN dacă lipsește (idempotent); un cont
    care există deja nu se schimbă.
  - `.env` e în `.gitignore`; `.env.example` din repo are doar numele variabilelor.
- **Why:** niciun secret în repo și nicio pornire cu valori de test în producție. Lab 2 cere
  câte un cont de test pentru fiecare rol și în producție.
- **Evidence:** răspunsurile owner-ului la întrebarea 5, 2026-12-10, și la punctul 4, 2026-12-12
  (fără profil activ aplicația refuză să pornească; testele au profilul lor).

## D-008 · Stack, layout și verificări (Spring Boot 4.1)
- **Status:** proposed
- **Rule:** D-001, cu Spring Boot **4.1.x** (4.1.3 azi) în loc de 3, și cu versiunile
  compatibile: springdoc-openapi 3.1.x (construit pe Boot 4.1; 3.2.x e pe Boot 4.2),
  Spring Session 4.1, Testcontainers 2.x, Flyway 12. Restul lui D-001 rămâne neschimbat.
  După aprobare: D-001 → superseded-by D-008.
- **Why:** suportul OSS pentru Spring Boot 3.5 s-a încheiat la 30.06.2026; pentru 4.1 ține
  până în iulie 2027. Cu o versiune fără suport, OSV-Scanner ar raporta CVE-uri fără remediere.
- **Evidence:** owner-ul a marcat D-001 ca „outdated” la revizuirea planului, 2026-12-10, și
  a cerut Boot 4.1.x. Build-ul din 2026-12-10 merge pe 4.1.3 (`pom.xml`).

## D-009 · TypeScript 6.0.x în frontend
- **Status:** proposed
- **Rule:** TypeScript rămâne pe 6.0.x (`~6.0.3` în `frontend/package.json`) cât timp
  typescript-eslint nu suportă versiuni mai noi. Un upgrade cere întâi un typescript-eslint
  care îl acceptă.
- **Why:** typescript-eslint 8.x acceptă TypeScript `>=4.8.4 <6.1.0`, iar ESLint e obligatoriu
  (D-001). Șablonul Vite vine cu TypeScript 7 și oxlint, care ar încălca D-001.
- **Evidence:** `npm view typescript-eslint peerDependencies`, 2026-12-10; owner-ul a fost de
  acord la 2026-12-12 („notează-l ca PROPOSAL”).
