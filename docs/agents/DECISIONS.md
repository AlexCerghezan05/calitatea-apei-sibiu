# Decisions — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
> Constraints the code must obey. Status: `approved` (obey) · `proposed` (do not
> build on it) · `superseded-by <ID>` (kept to explain old code).
> Adding or changing an entry needs the user's OK (AGENTS.md → The gate).
<!-- graffino-agentic:end -->

## Index
- D-002 · Data source: Apă-Canal Sibiu only
- D-003 · Hosting and release
- D-004 · Import rules
- D-005 · Autentificare: sesiune în cookie, BCrypt, CSRF
- D-006 · Rate limit la login, ținut în baza de date
- D-007 · Configurație: fără valori de rezervă, conturi de test din variabile
- D-008 · Stack, layout și verificări (Spring Boot 4.1)
- D-009 · TypeScript 6.0.x în frontend
- D-010 · Dependabot pentru Maven, npm și GitHub Actions
- D-011 · Branch-ul `main` e protejat printr-un ruleset GitHub
- D-012 · Coordonatele punctelor de prelevare: geocodare o singură dată, cu Nominatim
- D-013 · Valorile limită au perioadă de valabilitate și articol de lege
- D-014 · Același titlu în PDF înseamnă același punct de prelevare
- D-015 · Plumb: 5 μg/l pentru probele de la 1 ianuarie 2026

---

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
  - Un login reușit resetează numărătoarea pentru acel email: se numără doar eșecurile de
    după ultimul login reușit.
- **Why:** protecție la ghicirea parolelor; cerința owner-ului.
- **Evidence:** răspunsul owner-ului la întrebarea 3 din planul scaffold-ului, 2026-12-10;
  resetarea la login reușit, decizia owner-ului din 2026-12-15.
- **Confirmed:** 2026-12-15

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
- **Confirmed:** 2026-12-28

## D-008 · Stack, layout și verificări (Spring Boot 4.1)
- **Status:** approved
- **Rule:** D-001, cu Spring Boot **4.1.x** (4.1.4 azi) în loc de 3, și cu versiunile
  compatibile: springdoc-openapi 3.1.x (construit pe Boot 4.1; 3.2.x e pe Boot 4.2),
  Spring Session 4.1, Testcontainers 2.x, Flyway 12. Restul lui D-001 rămâne neschimbat.
- **Why:** suportul OSS pentru Spring Boot 3.5 s-a încheiat la 30.06.2026; pentru 4.1 ține
  până în iulie 2027. Cu o versiune fără suport, OSV-Scanner ar raporta CVE-uri fără remediere.
- **Evidence:** owner-ul a marcat D-001 ca „outdated” la revizuirea planului, 2026-12-10, și
  a cerut Boot 4.1.x. Build-ul din 2026-12-10 merge pe 4.1.3 (`pom.xml`).
  Aprobat de owner la 2026-12-15 (D-001 → superseded-by D-008).
  2026-12-28: 4.1.3 → 4.1.4 (commit 824e7ff), pentru CVE-2026-118028 (GHSA-hjgg-fgrg-v37h):
  Tomcat 11.0.27 → 11.0.30.
- **Confirmed:** 2026-12-28

## D-009 · TypeScript 6.0.x în frontend
- **Status:** approved
- **Rule:** TypeScript rămâne pe 6.0.x (`~6.0.3` în `frontend/package.json`) cât timp
  typescript-eslint nu suportă versiuni mai noi. Un upgrade cere întâi un typescript-eslint
  care îl acceptă.
- **Why:** typescript-eslint 8.x acceptă TypeScript `>=4.8.4 <6.1.0`, iar ESLint e obligatoriu
  (D-001). Șablonul Vite vine cu TypeScript 7 și oxlint, care ar încălca D-001.
- **Evidence:** `npm view typescript-eslint peerDependencies`, 2026-12-10; owner-ul a fost de
  acord la 2026-12-12 („notează-l ca PROPOSAL”).
  Aprobat de owner la 2026-12-15.
- **Confirmed:** 2026-12-15

## D-010 · Dependabot pentru Maven, npm și GitHub Actions
- **Status:** approved
- **Rule:**
  - Alertele și actualizările de securitate Dependabot sunt pornite în setările repo-ului.
  - `.github/dependabot.yml` caută versiuni noi săptămânal, cu cel mult un PR grupat pe
    ecosistem. Maven și npm: doar versiuni patch, deci Boot rămâne pe 4.1.x și springdoc pe
    3.1.x (D-008), iar TypeScript pe 6.0.x (D-009). GitHub Actions: orice versiune nouă.
  - Fără merge automat: un merge în `main` înseamnă deploy (D-003).
- **Why:** CVE-2026-118028 a fost publicat pe 2026-11-20 și a fost văzut abia pe 2026-12-28, la
  un push făcut pentru altceva. Actualizările de securitate singure nu ajung: la Maven,
  Dependabot nu repară o dependență indirectă dacă trebuie schimbat și părintele ei (Tomcat
  vine prin Spring Boot). Versiunile patch săptămânale acoperă cazul acesta.
- **Evidence:** aprobat de owner la 2026-12-28. Documentația GitHub, citită în aceeași zi:
  https://docs.github.com/en/code-security/dependabot/dependabot-security-updates/about-dependabot-security-updates
  (dependențe indirecte) și
  https://docs.github.com/en/code-security/dependabot/working-with-dependabot/dependabot-options-reference
  (`allow.update-types` limitează doar actualizările de versiune, nu pe cele de securitate).
- **Confirmed:** 2026-12-28

## D-011 · Branch-ul `main` e protejat printr-un ruleset GitHub
- **Status:** approved
- **Rule:** ruleset-ul „Protect main” (ID 30689782) e activ pe `main`, fără excepții, nici pentru owner:
  - `main` nu se șterge și nu primește force push;
  - orice schimbare intră printr-un PR, fără aprobări obligatorii;
  - job-ul de CI `checks` (`.github/workflows/ci.yml`) trebuie să fie verde înainte de merge. Dacă
    job-ul își schimbă numele, se schimbă și ruleset-ul, altfel niciun PR nu mai poate fi integrat;
  - singura metodă de merge permisă e merge commit; squash și rebase sunt blocate.
- **Why:** un merge în `main` înseamnă deploy (D-003), deci acolo ajunge doar cod verificat de CI.
  Nu se cer aprobări pentru că owner-ul lucrează singur. Doar merge commit, ca istoricul de
  commit-uri să nu se piardă din greșeală la un merge din interfața GitHub.
- **Evidence:** cererile owner-ului, 2026-12-28; `gh api repos/{owner}/{repo}/rulesets/30689782`.
- **Confirmed:** 2026-12-28

## D-012 · Coordonatele punctelor de prelevare: geocodare o singură dată, cu Nominatim
- **Status:** approved
- **Rule:**
  - Fiecare punct de prelevare se geocodează o singură dată cu Nominatim (OpenStreetMap), în
    limitele politicii https://operations.osmfoundation.org/policies/nominatim/: cel mult o cerere
    pe secundă, User-Agent propriu, fără date personale în el.
  - Rezultatele se verifică manual și se păstrează în repo. Importul nu apelează Nominatim.
  - Harta arată vizibil atribuirea OpenStreetMap.
- **Why:** PDF-urile nu conțin coordonate, doar localitatea și de obicei strada (`DATA.md`).
- **Evidence:** răspunsul owner-ului la Q-008, 2026-12-28; aprobată de owner în aceeași zi.
- **Confirmed:** 2026-12-28

## D-013 · Valorile limită au perioadă de valabilitate și articol de lege
- **Status:** approved
- **Rule:**
  - În dicționarul de parametri (D-004), fiecare valoare limită are perioada de valabilitate
    (de la / până la) și articolul de lege citat.
  - O probă se compară cu valoarea limită valabilă la data prelevării.
  - Limita scrisă în PDF se păstrează doar ca informație; nu decide o depășire.
- **Why:** legea schimbă unele limite la date fixe (plumb, crom), iar limita din buletin poate să
  difere de lege (`SOURCES.md`). Plumbul are din 2026 două valori după loc: Q-022.
- **Evidence:** răspunsul owner-ului la Q-020, 2026-12-28; aprobată de owner în aceeași zi.
- **Confirmed:** 2026-12-28

## D-014 · Același titlu în PDF înseamnă același punct de prelevare
- **Status:** approved
- **Rule:**
  - Dacă titlul și locul de prelevare din două PDF-uri sunt identice (fără data prelevării), e
    același punct de prelevare cu două buletine, care formează istoricul.
  - Denumirea punctului de pe site devine alias al lui.
- **Why:** pagina poate avea două linkuri pentru același punct: „Str. Șaguna” și „Str. Andrei Șaguna”
  au ambele titlul „Sibiu, str. A. Șaguna” (`DATA.md`).
- **Evidence:** răspunsul owner-ului la Q-021, 2026-12-28; aprobată de owner în aceeași zi.
- **Confirmed:** 2026-12-28

## D-015 · Plumb: 5 μg/l pentru probele de la 1 ianuarie 2026
- **Status:** approved
- **Rule:**
  - Probele prelevate până la 31 decembrie 2025 se compară cu 10 μg/l, cele de la 1 ianuarie
    2026 cu 5 μg/l, oricare ar fi locul prelevării. Perioadele stau în dicționar (D-013).
  - Lângă valoarea plumbului, aplicația explică faptul că 10 μg/l rămâne limita la robinetul
    consumatorului până la 1 ianuarie 2036, cu citatul din OG 7/2023, anexa nr. 1, tabelul B,
    nota 6 (textul exact: `SOURCES.md`).
  - Se revizuiește dacă laboratorul Apă-Canal Sibiu spune unde se iau probele.
- **Why:** varianta prudentă: e mai sigură pentru consumator. Din 2026 legea are două valori, după
  loc, iar buletinele nu spun tipul locului. Datele actuale sunt sub ambele limite: singura valoare
  de plumb din cele 10 buletine analizate e <1,52 μg/l (celelalte 113 nu au fost verificate).
- **TODO:** explicația de lângă valoare apare din prima versiune care afișează plumbul, cu un test
  care verifică textul ei. De mutat în `docs/REQUIREMENTS.md` când fișierul va exista.
- **Evidence:** răspunsul owner-ului la Q-022, 2026-12-28; `SOURCES.md`; aprobată de owner, cu
  TODO-ul de mai sus, în aceeași zi.
- **Confirmed:** 2026-12-28
