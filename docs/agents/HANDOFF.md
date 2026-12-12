# HANDOFF — scaffold (feature/skeleton), pauză 2026-12-12

Temporar: se șterge când scaffold-ul e gata. Planul aprobat e „Scaffold-ul aplicației
(D-001)”, cu ajustările owner-ului. Branch-ul e pe GitHub; nu s-a făcut merge în `main`.
La cererea owner-ului, pasul 12 **nu** a început.

## Ce e gata
| Pas | Stare |
|---|---|
| machete DS-cas-home, DS-cas-login + tokenuri | **approved** 2026-12-12 (Q-003 answered); DESIGN.md completat |
| 1–11 din Sequencing | gata: skeleton Boot 4.1.3, frontend construit de Maven, compose, V1–V3, health, setări obligatorii + profil, login/sesiune/CSRF/logout, rate limit, admin + matrice, seed dev/prod, OpenAPI |
| 12 paginile frontend | neînceput (se poate începe: machetele sunt aprobate) |
| 13 AGENTS §2 (marcaje), ARCHITECTURE | neînceput |

Teste: `./mvnw -B verify` (build complet, cu frontend), 50 de teste, 0 eșecuri, BUILD SUCCESS
(ultima rulare la pasul 11, commit 8b0cb9e; de atunci s-au schimbat doar documente).
Trec și `spotless:check`, lint-ul de ledger, `npm run lint`, `npm run typecheck`,
`npm audit --omit=dev`. Aserțiuni schimbate: 0.

## CI
- `.github/workflows/ci.yml`: **nu există** încă.
- PR pentru `feature/skeleton`: **nedeschis** (`gh pr list --head feature/skeleton --state all` gol).
- `gh run list -L 3`: **nicio rulare** (fără workflow, GitHub Actions nu a rulat nimic).
- OSV-Scanner rămâne marcat „planned” în AGENTS.md §2 până îl rulează CI-ul.

## Ce urmează
1. Pasul 12: paginile din machetele aprobate (tokenuri ca variabile CSS cu aceleași nume,
   `frontend/src/api.ts` ca consumator al lui C-002, tema light implicită cu alegerea în
   `localStorage`, cheia `cas-theme`), `favicon.svg` înlocuit (încă logo-ul Vite).
   Locul comutatorului de temă e deschis (Q-016); screenshot-urile depind de Q-004.
2. Pasul 13: comenzile din AGENTS.md §2 rulate și marcajul scos la cele care merg (`typecheck`
   e `tsc -b`); `docker compose up --build` nerulat încă; ARCHITECTURE.md de completat.
3. CI (pasul următor după scaffold): `ci.yml` cu build, teste, Spotless, ESLint, tsc,
   `npm audit`, OSV-Scanner; apoi PR din `feature/skeleton`.
4. Aprobări în așteptare: D-008 (Boot 4.1) și D-009 (TypeScript 6.0) sunt `proposed`;
   D-006: un login reușit nu șterge eșecurile anterioare, de confirmat.

## Abateri de la plan
- Migrări: V1 users, **V2 Spring Session** (fără ea orice cerere dădea 500), V3 login_attempts.
- `/api/me` a venit la pasul 7, nu la 9: testul de logout avea nevoie de o rută protejată.
- Fără `Clock` injectat: rate limit-ul folosește `now()` din PostgreSQL.
- Hikari `connection-timeout` 3000 ms, ca `/api/health` să răspundă repede cu baza căzută.
- Swagger UI stă la `/api/swagger-ui/index.html` (redirect de la `/api/docs`), publică; C-002 spune.
- `9e013b8` lasă build-ul roșu (reparat în `45ec2ea`); de aici regula din AGENTS.md §4.

## Neclar
- Q-013 (IP în spatele lui Caddy), Q-014 (cookie-uri în producție), Q-015 (cât păstrăm
  `login_attempts`), Q-016 (comutatorul de temă), Q-012 (runner de teste frontend/E2E).
- DECISIONS.md și OPEN-QUESTIONS.md au trecut de 150 de linii; lint-ul trece, dar recomandă
  împărțirea pe fișiere de topic.
- Capturile de machete s-au făcut cu Edge headless, care așază pagina la minimum ~496 px lățime;
  pentru 390 px am pus pagina într-un iframe. Contează când se alege comanda de screenshot (Q-004).
