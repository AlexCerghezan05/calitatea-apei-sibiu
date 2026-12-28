# calitatea-apei-sibiu

Calitatea apei potabile pe localități, cu alerte, pentru județul Sibiu și localitățile din
județul Brașov deservite de Apă-Canal Sibiu.

## Scope

**Ce face.** Proiectul P63 din catalogul Web Avansat: „Calitatea apei potabile pe
localități, cu alerte”. Aplicația arată pe hartă calitatea apei potabile pe localități
și străzi. Fiecare localitate are pagina ei cu parametrii, valorile, valoarea limită
(OG 7/2023, aprobată prin Legea 96/2024) și istoricul pe grafic. Utilizatorii se pot
abona la alerte pe email.

**Pentru cine.** Locuitorii din zonă: părinți, proprietari de restaurante etc.
Roluri: vizitator (fără cont), abonat, admin.

**Sursa datelor.** Buletinele publice ale Apă-Canal Sibiu, secțiunea „Monitorizare
operațională” de pe https://www.apacansb.ro/clienti/calitatea-apei/ (~120 de PDF-uri:
Sibiu, Avrig, Cisnădie, Șelimbăr, Făgăraș, comune din jud. Sibiu și câteva din jud.
Brașov). Doar această sursă, deocamdată.

**Regula principală.** „Ultima analiză” nu înseamnă „acum”. Peste un prag de vechime
statusul devine „date vechi”, nu „bun”. O depășire singulară se tratează diferit de una
repetată. Pragul și regula se stabilesc după interviu.

**Cerințe tehnice.**
- Import idempotent și programat.
- Un dicționar comun pentru denumirile și unitățile parametrilor.
- Fiecare valoare are link la PDF-ul sursă.
- Un import eșuat nu șterge datele vechi.

**Stack și hosting.** Java 21 + Spring Boot 3, PostgreSQL 16, React + TypeScript (Vite),
un singur serviciu; rulează pe o mașină virtuală Azure, cu deploy la fiecare merge pe
`main`.

**Încă nedecis.** Designul, screenshot-urile, detaliile de deploy, pragul de vechime și
regula pentru depășiri, limita pentru plumb, serviciul de email.

## Pentru cine lucrează la cod

Regulile, deciziile și întrebările deschise sunt în [`docs/agents/`](docs/agents/README.md);
agenții încep cu [`AGENTS.md`](AGENTS.md), termenii sunt în [`CONTEXT.md`](CONTEXT.md).
