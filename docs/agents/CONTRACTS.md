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
- **Consumers:** `frontend/src/api.ts`.
- **Evidence:** planul scaffold-ului, aprobat de owner la 2026-12-10.

## Consumed

## External

### C-001 · Apă-Canal Sibiu: water-quality bulletins
- **Status:** approved
- **Interface:**
  - Page: https://www.apacansb.ro/clienti/calitatea-apei/, section „Monitorizare operațională”.
  - Content (2026-12-28): 123 PDF bulletins, for Sibiu, Avrig, Cisnădie, Șelimbăr, localities of
    Sibiu county (103 together) and of Brașov county, Făgăraș included (20). The page also links
    2 organisation charts (`ORG-*.pdf`), which are not bulletins.
  - Format: in the 10 analysed, text PDFs made with Word, not scans, 1–2 pages. The table title
    holds the sampling point and the sampling date (`DD.MM.YYYY`). Columns: number, test name,
    value, unit, admitted value. Some have a second table, from the CRSP Cluj-Napoca laboratory.
    Details, value formats and known problems: `DATA.md`.
  - No coordinates. The legal limit is printed in each table; some limits are text.
  - Do not rely on: the file name, the date in the URL, the row number, a fixed title layout.
  - The page probably keeps one bulletin per sampling point, so older ones are lost to us unless
    imported. A bulletin can be republished later for the same sampling date, with more results.
  - Publication frequency: the site states none. Uploads exist for every month from February to
    December 2026; the page was last modified on 2026-12-17.
  - No API, no notice of change: the page and the PDFs can change without warning. The server sends
    `Last-Modified` and `ETag` for PDFs and answers 304 to `If-Modified-Since`.
  - The original PDFs carry a person's name in the `Author` metadata: never store it.
- **Evidence:** the owner's answer to Q-001, 2026-12-10; the source named in D-002; the analysis of
  10 bulletins and of the page, 2026-12-28 (`DATA.md`, `SOURCES.md`).
- **Confirmed:** 2026-12-28
