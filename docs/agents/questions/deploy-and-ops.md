# Open questions — Deploy and ops

## Q-005 · Where does it run, and how is it released?
- **Status:** answered
- **Blocks:** AGENTS.md section 5; ARCHITECTURE.md "Build, deploy, runtime".
- **Who answers:** the repo owner
- **Answer:** (2026-12-10) An Azure virtual machine (Ubuntu, Spain Central) with Caddy for
  HTTPS; images built in GitHub Actions and published to ghcr.io; automatic deploy on every
  merge to main. Details are planned separately (Q-007).
- **Recorded as:** D-003; AGENTS.md section 5
- **Confirmed:** 2026-12-10

## Q-007 · What are the deploy details (domain, secrets, VM size, backups, rollback)?
- **Status:** open
- **Blocks:** the deploy workflow; ARCHITECTURE.md "Build, deploy, runtime".
- **Who answers:** the repo owner
- **Answer:**
- **Recorded as:**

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
