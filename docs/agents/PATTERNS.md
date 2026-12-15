# Patterns — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
> How we build things here. Copy only `approved` entries. `candidate` = seen once or
> not yet confirmed; agents add these freely. Promotion needs the user's OK.
<!-- graffino-agentic:end -->

## Index
- PATTERN-001 · Teste de integrare pe PostgreSQL real, prin variabilele de producție · candidate
- PATTERN-002 · Matricea rol × rută într-un singur test parametrizat · candidate
- PATTERN-003 · O rută nouă de frontend se servește și de server · candidate

---

## PATTERN-001 · Teste de integrare pe PostgreSQL real, prin variabilele de producție
- **Status:** candidate
- **How:** testul extinde `IntegrationTest`: un singur container `postgres:16` pentru toată
  rularea, pornit static, iar `@DynamicPropertySource` setează `DB_URL`, `DB_USER`,
  `DB_PASSWORD`, aceleași variabile ca în producție (fără `@ServiceConnection`), ca să ruleze
  și verificarea setărilor obligatorii (D-007). Aplicația pornește pe un port aleator, iar
  testul vorbește HTTP real prin `Api` (păstrează cookie-urile și trimite `X-XSRF-TOKEN` ca
  frontend-ul). Datele fiecărui test au emailuri unice, deci tabelele nu se golesc între teste.
  Un test care oprește baza de date are containerul lui (`HealthDbDownIT`).
- **Example:** `src/test/java/ro/calitateaapei/IntegrationTest.java`,
  `src/test/java/ro/calitateaapei/Api.java`, `src/test/java/ro/calitateaapei/HealthIT.java`
- **Seen in:** scaffold, pașii 4–5 (2026-12-10).

## PATTERN-002 · Matricea rol × rută într-un singur test parametrizat
- **Status:** candidate
- **How:** fiecare rută protejată primește câte un rând pentru fiecare rol (`VIZITATOR`,
  `ABONAT`, `ADMIN`) cu codul așteptat, într-un `@ParameterizedTest` cu `@CsvSource`. Testul
  creează un cont cu rolul cerut, face login prin API (cu CSRF) și cere ruta. O rută nouă
  adaugă rândurile ei aici, ca regula de acces să fie verificată pentru toate rolurile.
- **Example:** `src/test/java/ro/calitateaapei/SecurityMatrixIT.java`
- **Seen in:** scaffold, pasul 9 (2026-12-12).

## PATTERN-003 · O rută nouă de frontend se servește și de server
- **Status:** candidate
- **How:** fiecare cale a aplicației React în afară de `/` primește un `@GetMapping` în
  `SpaController`, care face `forward:/index.html`, și un test în `SpaRoutesIT`. Fără ele,
  calea merge doar la navigarea din aplicație, iar la reîncărcare sau dintr-un link dă 404.
  Rutele `/api/**` nu trec pe aici.
- **Example:** `src/main/java/ro/calitateaapei/web/SpaController.java`,
  `src/test/java/ro/calitateaapei/SpaRoutesIT.java`, `frontend/src/App.tsx`
- **Seen in:** scaffold, pasul 12 (2026-12-15).
