# HANDOFF — scaffold (feature/skeleton), pauză 2026-12-12

Temporar: se șterge când scaffold-ul e gata. Planul aprobat e „Scaffold-ul aplicației
(D-001)”, cu ajustările owner-ului din 2026-12-10 (Boot 4.1, seed și în prod cu hash-uri
BCrypt, rate limit 5/15 min pe email, Spring Session JDBC, SameSite=Lax, design (a)).
Nu s-a făcut merge în `main` și nu s-a făcut push.

## Unde am rămas în Sequencing
| Pas | Stare | Commit-uri |
|---|---|---|
| — machete (design (a)) | gata, `draft`, așteaptă confirmarea | 974467e |
| 1 skeleton Boot 4.1.3 + wrapper + Spotless | gata | ee86f9a |
| 2 frontend Vite/React/TS, ESLint, tsc, construit de Maven | gata | 6b9d24d |
| 3 Dockerfile, compose (Postgres 16, Mailpit), .env.example | gata (`docker compose up` nerulat încă) | 544c87a |
| 4 V1 users | gata | 08c6db8, e9c55f0 |
| 5 /api/health | gata | b7a5b82, 9e013b8, 45ec2ea |
| 6 variabile obligatorii | **următorul** | — |
| 7–13 | neîncepute | — |

Atenție: `9e013b8` lasă build-ul roșu (Hikari `connection-timeout: 3s` nu se poate lega);
`45ec2ea` îl repară. Istoricul nu a fost rescris.

## Teste
`./mvnw -B verify -Dskip.npm -Dskip.installnodenpm` (frontend sărit, doar pentru viteză;
build-ul complet `./mvnw -B package` merge și pune frontend-ul în jar):

```
Tests run: 1, Failures: 0, Errors: 0 -- in ro.calitateaapei.HealthDbDownIT
Tests run: 1, Failures: 0, Errors: 0 -- in ro.calitateaapei.HealthIT
Tests run: 4, Failures: 0, Errors: 0 -- in ro.calitateaapei.MigrationIT
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS
```
Verificări rulate și trecute: `spotless:check`, `npm run lint`, `npm run typecheck`,
`npm audit --omit=dev` (0 vulnerabilități). Assertions schimbate: 0.

## Ce urmează
1. Pasul 6 (`RequiredEnvIT`, testul 4 actualizat după D-007): DB_* obligatorii mereu;
   `dev` → SEED_*_EMAIL + SEED_*_PASSWORD; `prod` → SEED_*_EMAIL + SEED_*_PASSWORD_HASH.
   Abordarea aleasă: un `BeanFactoryPostProcessor` care verifică variabilele înainte de orice
   bean și numește variabila lipsă. `${DB_URL}` singur nu ajunge: binder-ul Boot lasă
   placeholder-ul nerezolvat și eroarea apare abia la conectare, neclară.
2. Pașii 7–13 din plan. Migrarea pentru `login_attempts` va fi **V3** (V2 e Spring Session).
3. **Ledger-ul nu e actualizat încă:** de scris PROPOSAL-ul D-001 (3 → 4.1) ca D-008
   supersede D-001, apoi D-005, D-006, D-007 (aprobate de owner), C-002, pattern-urile
   candidate, Q-urile noi; `py -X utf8 docs/agents/tools/ledger-lint.py --fix`.
4. AGENTS.md §2: scos marcajul de la comenzile care merg (OSV-Scanner rămâne marcat);
   `typecheck` e `tsc -b` (proiectul are referințe, `tsc --noEmit` simplu nu verifică nimic).

## Abateri de la plan până acum
- **V2 = tabelele Spring Session** (copiate din spring-session-jdbc 4.1.2): fără ele orice
  cerere dădea 500; schema doar prin Flyway (D-001).
- **Hikari `connection-timeout` 3000 ms** (implicit 30000): altfel `/api/health` cu baza
  căzută răspundea după 30 s.
- **TypeScript 6.0.x, nu 7.0** (cel din șablonul Vite): typescript-eslint suportă TS < 6.1.
  Șablonul Vite vine cu oxlint; l-am înlocuit cu ESLint (D-001).
- **springdoc 3.1.1**: 3.2.x e construit pe Boot 4.2.
- Frontend-ul se construiește direct în `target/classes/static` (nu în `src/main/resources`).
- Probabil fără `Clock` injectat la rate limit: ferestrele de timp se calculează cu `now()`
  din PostgreSQL, iar testele inserează încercări vechi direct în tabel. Se confirmă la pasul 8.

## Neclar / de decis
- **Machetele** `docs/design/mocks/DS-cas-home.html`, `DS-cas-login.html` și tokenurile din
  `mocks/tokens.css` așteaptă confirmarea owner-ului (Q-003). Pasul 12 nu începe fără ea.
  Board de design: nu există; de întrebat dacă se creează unul.
- `favicon.svg` e încă logo-ul Vite: de înlocuit la pasul 12.
- **Fără profil activ**, seed-ul nu rulează și variabilele de seed nu sunt cerute. De decis
  dacă aplicația trebuie să refuze pornirea fără `dev`/`prod` (posibil Q-).
- **Trailer-ul Co-Authored-By:** setările utilizatorului au `includeCoAuthoredBy: false` și
  `attribution.commit: ""`; commit-urile de pe acest branch au totuși trailer-ul. De întrebat
  owner-ul dacă rămâne așa sau se scoate la commit-urile următoare.
- **Hook-ul PostToolUse „hook failed” fără stderr:** e configurat în setările de utilizator
  Claude Code (`~/.claude/settings.json`), nu în repo: `matcher: "*"`, comanda
  `curl.exe -s -m 2 -H Expect: -T - http://127.0.0.1:47167/post` (timeout 5 s); la fel pentru
  UserPromptSubmit (`/prompt`), PreToolUse (`/pre`), Notification (`/notify`), Stop (`/stop`).
  Trimite JSON-ul evenimentului către un serviciu local pe portul 47167. Pe acest port nu
  ascultă nimic (`netstat` gol; rulat de mână: curl exit 28), iar `-s` ascunde eroarea, de
  aici „failed” fără stderr. **Nu a blocat nimic:** un PostToolUse rulează după unealtă, iar
  un exit diferit de 2 nu blochează; toate rezultatele au ajuns. Ce program ar trebui să
  asculte pe 47167: neclar, de verificat de owner (de pornit acel program sau de scos hook-urile).
- Spotless a durat neobișnuit de mult o dată (> 5 min, apoi exit 0), pe JDK 25 local;
  de urmărit.
