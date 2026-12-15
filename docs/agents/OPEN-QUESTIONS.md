# Open questions — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
> Unknowns. Work that depends on an open question is out of scope until it is
> answered. Only the user answers; an agent never answers by guessing. An agent may
> write a `Proposed answer` the evidence supports; the question stays
> `investigating` until the user confirms it.
> Answered entries stay, with the answer and date, and usually become a D- or PATTERN-.
<!-- graffino-agentic:end -->

## Index
- Q-001 · What does the app do, for whom, and where does its data come from? · _answered_
- Q-002 · Which stack, and which install, build, run, test and lint commands? · _answered_
- Q-003 · What are the design tokens (colors, type, spacing, themes)? · _answered_
- Q-004 · How do we screenshot this app?
- Q-005 · Where does it run, and how is it released? · _answered_
- Q-006 · What is the age threshold for „date vechi”, and how is a single exceedance treated versus a repeated one?
- Q-007 · What are the deploy details (domain, secrets, VM size, backups, rollback)?
- Q-008 · Where do the map coordinates come from (sampling point to street or locality): the PDFs, or geocoding, and with which service?
- Q-009 · How often does the scheduled import run?
- Q-010 · Which service sends the alert emails?
- Q-011 · Are the Brașov county localities in the app?
- Q-012 · Cu ce rulăm testele de frontend și E2E?
- Q-013 · Ce IP de client salvăm în spatele lui Caddy?
- Q-014 · Ce setări au cookie-urile în producție?
- Q-015 · Cât păstrăm încercările de login (email și IP) și cine le șterge?
- Q-016 · Unde stă pe ecran comutatorul light/dark? · _answered_
- Q-017 · Pe ce port rulează aplicația în dev, când 8080 e ocupat? · _answered_
- Q-018 · Ce mesaj arată login-ul la o eroare de server sau la un răspuns neașteptat? · _answered_
- Q-019 · Pe ce teme împărțim OPEN-QUESTIONS.md? · _answered_

---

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

## Q-003 · What are the design tokens (colors, type, spacing, themes)?
- **Status:** answered
- **Blocks:** docs/design/DESIGN.md token tables; the first screen mock.
- **Who answers:** the repo owner (or the designer)
- **Answer:** (2026-12-12) Tokenurile din `docs/design/mocks/tokens.css`: light implicit, dark
  doar manual, alegerea ținută în `localStorage`; primary turcoaz `#007A85` (contrast), plus un
  accent decorativ `#14B8C4` doar fără text (picătura din logo, margini, fundalul hărții);
  statusuri verde / chihlimbar / roșu, fundal deschis + text închis, niciodată turcoaz; font de
  sistem cu cifre de lățime egală. Machetele DS-cas-home și DS-cas-login confirmate.
- **Recorded as:** docs/design/DESIGN.md (Theme, Tokens), docs/design/registry.yaml
- **Confirmed:** 2026-12-12

## Q-004 · How do we screenshot this app?
- **Status:** open
- **Blocks:** the screenshot step of /build and DESIGN.md; depends on Q-002.
- **Who answers:** the repo owner
- **Answer:**
- **Recorded as:**
- **Note:** pasul 12 (2026-12-15) a făcut capturile din `docs/design/screens/` cu Edge headless
  pilotat prin Chrome DevTools Protocol, dintr-un script Node din afara repo-ului (fără
  dependențe noi), la 1280 și 390 px; Q-012 înclină spre Playwright, care ar putea face același lucru.

## Q-005 · Where does it run, and how is it released?
- **Status:** answered
- **Blocks:** AGENTS.md section 5; ARCHITECTURE.md "Build, deploy, runtime".
- **Who answers:** the repo owner
- **Answer:** (2026-12-10) An Azure virtual machine (Ubuntu, Spain Central) with Caddy for
  HTTPS; images built in GitHub Actions and published to ghcr.io; automatic deploy on every
  merge to main. Details are planned separately (Q-007).
- **Recorded as:** D-003; AGENTS.md section 5
- **Confirmed:** 2026-12-10

## Q-006 · What is the age threshold for „date vechi”, and how is a single exceedance treated versus a repeated one?
- **Status:** open
- **Blocks:** the status of a locality; alerts; the map colours.
- **Who answers:** the repo owner, after the interview
- **Answer:**
- **Recorded as:**

## Q-007 · What are the deploy details (domain, secrets, VM size, backups, rollback)?
- **Status:** open
- **Blocks:** the deploy workflow; ARCHITECTURE.md "Build, deploy, runtime".
- **Who answers:** the repo owner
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

## Q-010 · Which service sends the alert emails?
- **Status:** open
- **Blocks:** email alerts and subscription.
- **Who answers:** the repo owner
- **Answer:**
- **Recorded as:**

## Q-011 · Are the Brașov county localities in the app?
- **Status:** open
- **Blocks:** the import filter; the map extent.
- **Who answers:** the repo owner
- **Answer:**
- **Recorded as:**

## Q-012 · Cu ce rulăm testele de frontend și E2E?
- **Status:** open
- **Blocks:** testele automate pentru paginile din `frontend/`; testele E2E cerute de Lab 2 în CI.
- **Who answers:** owner-ul
- **Answer:**
- **Recorded as:**
- **Note:** owner-ul înclină spre Playwright (2026-12-10), care ar acoperi și screenshot-urile (Q-004).

## Q-013 · Ce IP de client salvăm în spatele lui Caddy?
- **Status:** open
- **Blocks:** coloana `ip` din `login_attempts` (D-006); orice regulă după IP.
- **Who answers:** owner-ul, odată cu detaliile de deploy (Q-007)
- **Answer:**
- **Recorded as:**
- **Note:** fără încredere în `X-Forwarded-For`, aplicația vede IP-ul lui Caddy.

## Q-014 · Ce setări au cookie-urile în producție?
- **Status:** open
- **Blocks:** cookie-urile `SESSION` și `XSRF-TOKEN` în producție (D-005).
- **Who answers:** owner-ul, odată cu domeniul (Q-007)
- **Answer:**
- **Recorded as:**
- **Note:** prefixul `__Host-`, `Domain`, și `server.forward-headers-strategy`, ca
  `XSRF-TOKEN` să primească `Secure` în spatele lui Caddy (îl pune doar pe cereri HTTPS).

## Q-015 · Cât păstrăm încercările de login (email și IP) și cine le șterge?
- **Status:** open
- **Blocks:** curățarea tabelei `login_attempts` (D-006); date personale.
- **Who answers:** owner-ul
- **Answer:**
- **Recorded as:**
- **Note:** regula are nevoie doar de ultimele 15 minute; acum nu se șterge nimic.

## Q-016 · Unde stă pe ecran comutatorul light/dark?
- **Status:** answered
- **Blocks:** alegerea manuală a temei (DESIGN.md → Theme) în pasul 12.
- **Who answers:** owner-ul
- **Answer:** (2026-12-15) un buton doar cu iconiță (soare/lună), în bara de sus, lângă
  acțiunile de cont, cu `aria-label`.
- **Recorded as:** docs/design/DESIGN.md (Theme); machetele DS-cas-home și DS-cas-login;
  `tokens.css` (`icon-button`)
- **Confirmed:** 2026-12-15
- **Note:** bara de sus are, prin decizia owner-ului, doar „Intră în cont” sau emailul +
  „Ieși din cont”; machetele comută tema doar din bara de comutare a machetei.

## Q-017 · Pe ce port rulează aplicația în dev, când 8080 e ocupat?
- **Status:** answered
- **Blocks:** modul dev din AGENTS.md §2 (proxy-ul Vite `/api` → `localhost:8080`); `docker compose up` pe mașinile unde 8080 e ocupat.
- **Who answers:** owner-ul
- **Answer:** (2026-12-15) aprobat: `APP_PORT`, implicit 8081 în dev; nu e secret și nu e obligatorie, deci D-007 nu se aplică. În container și în producție aplicația rămâne pe 8080.
- **Recorded as:** de implementat (planificat pentru 2026-12-16)
- **Note:** pe mașina owner-ului, `ApplicationWebServer` (alt program, nu din proiect) ascultă pe 8080.
  Pe 2026-12-15, cu containerul oprit, `localhost:8080` a răspuns cu pagina lui de 404, iar proxy-ul
  Vite a ajuns acolo; `spring-boot:run` pe 8081 a mers.
- **Proposed answer:** în dev, aplicația pe **8081**, configurabil dintr-o singură variabilă
  opțională din `.env`, `APP_PORT`: Spring Boot citește `SERVER_PORT` (setat din `APP_PORT`) la
  `spring-boot:run`, compose publică `${APP_PORT}:8080`, iar `vite.config.ts` ia ținta proxy-ului din
  aceeași variabilă. În container aplicația rămâne pe 8080; producția nu se schimbă. De confirmat:
  dacă 8081 poate fi valoare implicită (D-007 interzice valori de rezervă doar pentru setările
  obligatorii) sau dacă `APP_PORT` devine obligatorie în `.env.example`.
- **Confirmed:** 2026-12-15

## Q-018 · Ce mesaj arată login-ul la o eroare de server sau la un răspuns neașteptat?
- **Status:** answered
- **Blocks:** DS-cas-login (o stare nouă în machetă, apoi în `LoginPage.tsx`).
- **Who answers:** owner-ul
- **Answer:** (2026-12-15) aprobat: două mesaje separate (rețea / server) și o singură reîncercare la 403 CSRF. Ordinea: întâi starea nouă în macheta DS-cas-login, confirmată de owner, apoi codul cu test.
- **Recorded as:** de implementat (planificat pentru 2026-12-16)
- **Note:** acum orice răspuns în afară de 200, 401 și 429 (de ex. 500, 403 la CSRF, 400) arată
  „Nu am putut contacta serverul. Verifică conexiunea și încearcă din nou.”, care e fals când
  serverul a răspuns (`frontend/src/api.ts`, rezultatul `failed`).
- **Proposed answer:** două stări separate. Eroare de rețea (`fetch` eșuează): mesajul de acum.
  Server care răspunde cu 5xx sau ceva neașteptat: „A apărut o problemă la server. Încearcă din nou
  peste câteva minute.”, cu aceeași iconiță de alertă. La 403 (token CSRF expirat), `api.ts` cere
  un token nou și reîncearcă o singură dată înainte să arate mesajul. Macheta DS-cas-login primește
  starea nouă și se aprobă înainte de cod.
- **Confirmed:** 2026-12-15

## Q-019 · Pe ce teme împărțim OPEN-QUESTIONS.md?
- **Status:** answered
- **Blocks:** nimic urgent; lint-ul avertizează (peste 150 de linii) la fiecare rulare.
- **Who answers:** owner-ul
- **Answer:** (2026-12-15) aprobat: cele cinci fișiere din `docs/agents/questions/` de mai jos, cu indexul în OPEN-QUESTIONS.md.
- **Recorded as:** de implementat (planificat pentru 2026-12-16)
- **Proposed answer:** fișiere în `docs/agents/questions/`, iar `OPEN-QUESTIONS.md` păstrează doar
  indexul pe teme (lint-ul `--fix` îl reface): `scope-and-data.md` (Q-001, Q-002, Q-006, Q-008,
  Q-009, Q-011), `deploy-and-ops.md` (Q-005, Q-007, Q-013, Q-014, Q-015), `design-and-frontend.md`
  (Q-003, Q-004, Q-012, Q-016, Q-018), `dev-env.md` (Q-017, Q-019), `alerts.md` (Q-010). Aceeași
  împărțire, mai târziu, pentru DECISIONS.md, care e și el aproape de limită.
- **Confirmed:** 2026-12-15

