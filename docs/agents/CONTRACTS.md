# Contracts — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
> Promises across a boundary. **Provided:** this repo owns the contract; the text
> lives here only. **Consumed:** a link to the provider's entry plus the fields this
> repo relies on. **External:** what we rely on from a third-party service.
> Changing a provided contract is a PROPOSAL (AGENTS.md → The gate) and the plan
> lists the consumers' files too. Status: `approved` · `proposed` · `superseded-by`.
<!-- graffino-agentic:end -->

## Index
- C-002 · API-ul HTTP al aplicației · provided
- C-001 · Apă-Canal Sibiu: water-quality bulletins · external

---

## Provided

### C-002 · API-ul HTTP al aplicației
- **Status:** approved
- **Interface:**
  - Specificația generată: `GET /api/docs/openapi.json`; Swagger UI: `/api/docs` (redirect la
    `/api/swagger-ui/index.html`), ambele publice.
  - `GET /api/health` → 200 `{"status":"UP"}` când baza de date răspunde, altfel 503
    `{"status":"DOWN"}`. Public.
  - `GET /api/auth/csrf` → 204 și setează cookie-ul `XSRF-TOKEN`. Public.
  - `POST /api/auth/login`, corp `{"email","password"}`, header `X-XSRF-TOKEN` → 200
    `{"email","role"}` și cookie-ul de sesiune `SESSION`; 401 `{"error":"invalid_credentials"}`
    (același răspuns pentru email necunoscut și parolă greșită); 403 fără CSRF; 429 cu
    `Retry-After` și `{"error":"too_many_attempts","retryAfterSeconds":N}` (D-006).
  - `POST /api/auth/logout`, header `X-XSRF-TOKEN` → 204, sesiunea invalidată.
  - `GET /api/me` → 200 `{"email","role"}`; 401 fără login.
  - `GET /api/admin/ping` → 200 `{"status":"ok"}` pentru ADMIN; 403 pentru ABONAT; 401 fără login.
  - Rolul e `ABONAT` sau `ADMIN`, stabilit de server (D-005).
- **Consumers:** `frontend/src/api.ts` (pasul 12 din scaffold, încă nescris).
- **Evidence:** planul scaffold-ului, aprobat de owner la 2026-12-10.

## Consumed

## External

### C-001 · Apă-Canal Sibiu: water-quality bulletins
- **Status:** approved
- **Interface:**
  - Page: https://www.apacansb.ro/clienti/calitatea-apei/, section „Monitorizare operațională”.
  - Content: about 120 PDF bulletins, for Sibiu, Avrig, Cisnădie, Șelimbăr, Făgăraș,
    communes of Sibiu county and a few of Brașov county.
  - Format: PDF. Layout, text versus scan, and field names: not analysed yet.
  - Publication frequency: unknown; the site states none.
  - No API, no notice of change: the page and the PDFs can change without warning.
- **Evidence:** the owner's answer to Q-001, 2026-12-10; the source named in D-002.
- **Confirmed:** 2026-12-10
