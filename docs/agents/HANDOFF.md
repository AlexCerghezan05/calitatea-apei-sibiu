# HANDOFF — scaffold (feature/skeleton), 2026-12-12

Temporar: se șterge când scaffold-ul e gata. Planul aprobat e „Scaffold-ul aplicației
(D-001)”, cu ajustările owner-ului. Branch-ul e pe GitHub; nu s-a făcut merge în `main`.

## Unde am rămas în Sequencing
| Pas | Stare |
|---|---|
| machete DS-cas-home, DS-cas-login + tokenuri | `draft`, așteaptă confirmarea owner-ului (Q-003) |
| 1–11 | gata |
| 12 paginile frontend | **blocat** până la confirmarea machetelor |
| 13 AGENTS §2 (marcaje), ARCHITECTURE, ledger | următorul după 12 (sau înainte, dacă owner-ul vrea) |

## Teste
`./mvnw -B verify` (build complet, cu frontend): 50 de teste, 0 eșecuri, BUILD SUCCESS.
AccountSeedIT 6, HealthDbDownIT 1, HealthIT 1, LoginIT 9, LoginRateLimitIT 8, MigrationIT 4,
OpenApiIT 2, RequiredEnvIT 7, SecurityMatrixIT 12. Trec și `spotless:check`, lint-ul de
ledger, `npm run lint`, `npm run typecheck`, `npm audit --omit=dev`. Aserțiuni schimbate: 0.

## Ce urmează
1. Owner-ul confirmă machetele și tokenurile, apoi pasul 12: paginile din machete,
   `frontend/src/api.ts` (consumatorul lui C-002), tokenurile în DESIGN.md, înlocuirea
   `favicon.svg` (încă logo-ul Vite).
2. Pasul 13: rulează comenzile din AGENTS.md §2 și scoate marcajul de la cele care merg
   (`typecheck` e `tsc -b`); OSV-Scanner rămâne marcat. `docker compose up --build` nu a fost
   rulat încă. ARCHITECTURE.md de completat.
3. D-008 (Boot 4.1) și D-009 (TypeScript 6.0) sunt `proposed` și așteaptă aprobarea owner-ului.

## Abateri de la plan
- Migrări: V1 users, **V2 Spring Session** (fără ea orice cerere dădea 500), V3 login_attempts.
- `/api/me` a venit la pasul 7, nu la 9: testul de logout avea nevoie de o rută protejată.
- Fără `Clock` injectat: fereastra de rate limit folosește `now()` din PostgreSQL, iar testele
  inserează încercări vechi direct în tabel. Pattern-ul candidat „Clock injectat” nu s-a scris.
- Hikari `connection-timeout` 3000 ms, ca `/api/health` să răspundă repede cu baza căzută.
- Swagger UI stă la `/api/swagger-ui/index.html` (redirect de la `/api/docs`), deci e publică și
  acea cale; C-002 actualizat.
- Setările obligatorii sunt verificate de un `BeanFactoryPostProcessor` (`RequiredSettings`),
  înainte de orice bean, ca eroarea să numească variabila.

## Neclar
- D-006: un login reușit nu șterge eșecurile anterioare (citirea literală a regulii), de confirmat.
- Q-013 (IP în spatele lui Caddy), Q-014 (cookie-uri în producție, `XSRF-TOKEN` primește
  `Secure` doar pe HTTPS văzut de aplicație), Q-015 (cât păstrăm `login_attempts`).
- DECISIONS.md și OPEN-QUESTIONS.md au trecut de 150 de linii; lint-ul trece, dar recomandă
  împărțirea pe fișiere de topic.
- Hook-urile care trimiteau la `127.0.0.1:47167` au fost scoase din setările de utilizator
  Claude Code, la cererea owner-ului (copie: `settings.json.bak`).
