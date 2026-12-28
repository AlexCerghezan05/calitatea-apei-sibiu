# Open questions — Design and frontend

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

## Q-012 · Cu ce rulăm testele de frontend și E2E?
- **Status:** open
- **Blocks:** testele automate pentru paginile din `frontend/`; testele E2E cerute de Lab 2 în CI.
- **Who answers:** owner-ul
- **Answer:**
- **Recorded as:**
- **Note:** owner-ul înclină spre Playwright (2026-12-10), care ar acoperi și screenshot-urile (Q-004).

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
