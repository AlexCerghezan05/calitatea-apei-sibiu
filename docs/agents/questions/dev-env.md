# Open questions — Dev env

## Q-017 · Pe ce port rulează aplicația în dev, când 8080 e ocupat?
- **Status:** answered
- **Blocks:** modul dev din AGENTS.md §2 (proxy-ul Vite `/api` → `localhost:8080`); `docker compose up` pe mașinile unde 8080 e ocupat.
- **Who answers:** owner-ul
- **Answer:** (2026-12-15) aprobat: `APP_PORT`, implicit 8081 în dev; nu e secret și nu e obligatorie, deci D-007 nu se aplică. În container și în producție aplicația rămâne pe 8080.
- **Recorded as:** `docker-compose.yml`, `frontend/vite.config.ts`, `.env.example`, AGENTS.md secțiunea 2,
  `docs/agents/ARCHITECTURE.md` (Configuration)
- **Note:** pe mașina owner-ului, `ApplicationWebServer` (alt program, nu din proiect) ascultă pe 8080.
  Pe 2026-12-15, cu containerul oprit, `localhost:8080` a răspuns cu pagina lui de 404, iar proxy-ul
  Vite a ajuns acolo; `spring-boot:run` pe 8081 a mers.
- **Proposed answer:** în dev, aplicația pe **8081**, configurabil dintr-o singură variabilă
  opțională din `.env`, `APP_PORT`: Spring Boot citește `SERVER_PORT` (setat din `APP_PORT`) la
  `spring-boot:run`, compose publică `${APP_PORT}:8080`, iar `vite.config.ts` ia ținta proxy-ului din
  aceeași variabilă. În container aplicația rămâne pe 8080; producția nu se schimbă. De confirmat:
  dacă 8081 poate fi valoare implicită (D-007 interzice valori de rezervă doar pentru setările
  obligatorii) sau dacă `APP_PORT` devine obligatorie în `.env.example`.
- **Confirmed:** 2026-12-28

## Q-019 · Pe ce teme împărțim OPEN-QUESTIONS.md?
- **Status:** answered
- **Blocks:** nimic urgent; lint-ul avertizează (peste 150 de linii) la fiecare rulare.
- **Who answers:** owner-ul
- **Answer:** (2026-12-15) aprobat: cele cinci fișiere din `docs/agents/questions/` de mai jos, cu indexul în OPEN-QUESTIONS.md.
- **Recorded as:** `docs/agents/questions/`, cu indexul în `docs/agents/OPEN-QUESTIONS.md`
- **Proposed answer:** fișiere în `docs/agents/questions/`, iar `OPEN-QUESTIONS.md` păstrează doar
  indexul pe teme (lint-ul `--fix` îl reface): `scope-and-data.md` (Q-001, Q-002, Q-006, Q-008,
  Q-009, Q-011), `deploy-and-ops.md` (Q-005, Q-007, Q-013, Q-014, Q-015), `design-and-frontend.md`
  (Q-003, Q-004, Q-012, Q-016, Q-018), `dev-env.md` (Q-017, Q-019), `alerts.md` (Q-010). Aceeași
  împărțire, mai târziu, pentru DECISIONS.md, care e și el aproape de limită.
- **Confirmed:** 2026-12-28
