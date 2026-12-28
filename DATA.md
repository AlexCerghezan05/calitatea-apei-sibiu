# DATA — buletinele Apă-Canal Sibiu

Analiza a 10 buletine reale, făcută pe 2026-12-28, înainte de schema bazei de date și de codul
de import. Linkurile și valorile limită sunt în [`SOURCES.md`](SOURCES.md), contractul cu
sursa în C-001 (`docs/agents/CONTRACTS.md`).

## Pe scurt

- PDF-urile au text, nu sunt scanate. Apache PDFBox 3.0.8 le citește corect, cu diacritice, iar
  rândurile ies în ordinea din tabel. Nu e nevoie de OCR.
- Pagina are 125 de linkuri PDF: 123 de buletine și 2 organigrame, care trebuie ignorate.
- Data și punctul de prelevare apar doar în titlul tabelului. Coordonate nu există.
- Valoarea limită e tipărită în PDF, dar unele limite sunt text, nu numere.
- Două din cele 10 buletine au clorul liber în afara valorii limită: Săsciori (0,04 mg/l, sub
  minimul de 0,1) și Șura Mare (0,60 mg/l, peste maximul de 0,5).
- **Site-ul păstrează probabil un singur buletin pe punct de prelevare, deci istoricul se adună
  doar de la primul import. Importul programat trebuie să ruleze în producție cât mai devreme.**

## Sursa și statutul

- **Sursa:** https://www.apacansb.ro/clienti/calitatea-apei/, secțiunea „Monitorizare
  operațională” (D-002).
- **Statutul:** informații de interes public. OG 7/2023, anexa nr. 4, îi obligă pe furnizorii de
  apă să publice pe site cele mai recente rezultate ale monitorizării, nu mai vechi de un an.
  Site-ul nu afișează o licență de reutilizare; fișierele se folosesc cu sursa indicată.
- **Descărcate:** 2026-12-28, în jurul orei 11:14 (ora României).
- **Numele fișierelor:** cele originale, în subfolderele an/lună din URL. Fără subfoldere,
  `Sibiu-str.-A.-Saguna.pdf` și `Sibiu-Str.-A.-Saguna.pdf` se suprascriu pe Windows.
- **Date personale:** paginile nu conțin nume sau semnături. Metadatele originalelor conțineau
  numele unei persoane în câmpul `Author`. În copiile din repo, câmpul e umplut cu spații; restul
  octeților, textul și imaginea paginilor sunt neschimbate. De aceea fiecare fișier are două
  valori SHA-256. Importul nu trebuie să salveze acest câmp.

## Fișierele

Toate URL-urile încep cu `https://www.apacansb.ro/wp-content/uploads/`, urmat de calea de mai jos.
În repo, aceeași cale e în `data/samples/`.

| Cale | Punct de prelevare (din PDF) | Data prelevării | Încărcat pe site | Rânduri |
|---|---|---|---|---|
| `2025/02/Vestem-str.-Principala.pdf` | Veștem, str. Principală | 10.02.2025 | 14.02.2025 | 17 |
| `2025/06/Sibiu-str.-A.-Saguna.pdf` | Sibiu, str. A. Șaguna | 24.06.2025 | 27.06.2025 | 19 |
| `2026/06/Sibiu-Str.-A.-Saguna.pdf` | Sibiu, str. A. Șaguna | 22.06.2026 | 29.06.2026 | 17 |
| `2026/10/Jud.-Braov-com.-Recea-loc.-Ssciori.pdf` | Jud. Brașov, com. Recea. loc. Săsciori | 07.07.2026 | 12.10.2026 | 15 |
| `2026/10/Sura-Mare-Str.-Principala.pdf` | Șura Mare, str. Principală, jud. Sibiu | 06.10.2026 | 12.10.2026 | 17 |
| `2026/11/Jud.-Brasov-com.-Beclean-loc.-Beclean.pdf` | Jud. Brașov, com. Beclean, loc. Beclean | 10.11.2026 | 16.11.2026 | 15 |
| `2026/11/Sibiu-Cismea-Parc-Astra.pdf` | Sibiu, Cișmea Parc Astra | 20.10.2026 | 04.11.2026 | 13 |
| `2026/12/Avrig-str.-Gh.-Lazar.pdf` | Avrig, str. Gh. Lazăr | 09.06.2026 | 17.12.2026 | 19 + 15 |
| `2026/12/Jud.-Brasov-loc.-Fagaras-str.-1-Decembrie-1918.pdf` | Jud. Brașov, loc. Făgăraș, str. 1 Decembrie 1918 | 08.12.2026 | 14.12.2026 | 15 |
| `2026/12/Sibiu-str.-Lunga.pdf` | Sibiu, str. Lungă | 10.03.2026 | 17.12.2026 | 21 + 29 |

„Încărcat pe site” este antetul `Last-Modified` al serverului.

### SHA-256 al originalelor de pe site

```text
32e117de9c95bb38f884f7492973d4f80a074f47316dc0869f4a7cebdbc68b30  2025/02/Vestem-str.-Principala.pdf
44c1987b104d0f787ef6993587623055f1a3155b178f9b47f50359118e516a27  2025/06/Sibiu-str.-A.-Saguna.pdf
78cf594cb4a2916a394c62e928c94990ed14a0c2197d31988c19601e27d6e771  2026/06/Sibiu-Str.-A.-Saguna.pdf
722cb0daf28fbdad038bdc469a3d78f856059af48d1fc1cc79f377b116566579  2026/10/Jud.-Braov-com.-Recea-loc.-Ssciori.pdf
b37081cd7f0b20eb3b860a9399992a76e6b6c64920c4747b30681587208e65b5  2026/10/Sura-Mare-Str.-Principala.pdf
81e9e2ef9ed4e74966638f419f4a8385b0b14bacaac5f7b605933440ba4dc261  2026/11/Jud.-Brasov-com.-Beclean-loc.-Beclean.pdf
6bf30eb50ff1b6495e0775549504bac298c181a45a69be075c2a1bd669a70de4  2026/11/Sibiu-Cismea-Parc-Astra.pdf
56a4abf8b3a2c5c2c396b508528ff4eda9ed85a6eb92718d58f727ac029a5999  2026/12/Avrig-str.-Gh.-Lazar.pdf
58701a0d8204e528536a1ce614461103a36f6c9b86bd0ae21b384956babcea36  2026/12/Jud.-Brasov-loc.-Fagaras-str.-1-Decembrie-1918.pdf
05a13621186f6ed5df66ad9cced787b856fc5888ebec93df1986d55223da2149  2026/12/Sibiu-str.-Lunga.pdf
```

### SHA-256 al copiilor din repo

Verificare: din `data/samples/`, `sha256sum -c` pe lista de mai jos.

```text
20823b40be5b0d472df9e10f6ebef51c4bb1231d77436ae7e4941647a0e2b1b6  2025/02/Vestem-str.-Principala.pdf
977e463bc34a164c3b73fc30e40ce490720eedd16ec9affdb29b7d13f4269a48  2025/06/Sibiu-str.-A.-Saguna.pdf
5770e4583dad86cc6bf29f16ef4b2c6ff4473ab06c5c2c1fb56d7308ddd1ff0b  2026/06/Sibiu-Str.-A.-Saguna.pdf
92ca275287efb599187082cb6fbea8dfecf0958129e6e5b8ba432f842bd0947c  2026/10/Jud.-Braov-com.-Recea-loc.-Ssciori.pdf
cfb9d47442ab2c7c30b7b0389ac5e6a990fdde391afcf9e4b320dda1a945cfe0  2026/10/Sura-Mare-Str.-Principala.pdf
91bd9a79657d6783007f17bf26fdeeec5624c0d3ff19078bb361657daca73f58  2026/11/Jud.-Brasov-com.-Beclean-loc.-Beclean.pdf
49659eb7a1c2551e74f0887afd03815dbed6f1df225f82f3b4facb43f623fa17  2026/11/Sibiu-Cismea-Parc-Astra.pdf
b9b03dde9e38546aa9848166bec6a257a0ca2aeb0dc9032f1c07ca7647e3ef35  2026/12/Avrig-str.-Gh.-Lazar.pdf
01f98c94a35b1ad246cda08e46c95c3a81d7793337dee43b4296a43327104112  2026/12/Jud.-Brasov-loc.-Fagaras-str.-1-Decembrie-1918.pdf
80bd1f89f02ea255f56c46483d0708d44b02bed3dbbd686ab972b1ace2ca1ea3  2026/12/Sibiu-str.-Lunga.pdf
```

## Cum arată un buletin

Un PDF generat din Word, de una sau două pagini:

1. **Antetul:** laboratorul Apă-Canal Sibiu, cu acreditarea RENAR.
2. **Titlul tabelului:** punctul de prelevare și data prelevării, pe un singur rând, de exemplu
   `Sibiu, str. Lungă, 10.03.2026`. Data e mereu `ZZ.LL.AAAA`, la final.
3. **Tabelul:** număr curent, denumirea încercării, valoarea determinată, unitatea, valoarea admisă
   (în aplicație: valoare limită).
4. **Nota:** trimiterea la OG 7/2023 și HG 971/2023.
5. **Uneori, al doilea tabel:** rezultatele laboratorului CRSP Cluj-Napoca, cu același titlu și
   numerotarea reluată de la 1. În eșantion îl au Str. Lungă și Avrig.

## Parametrii găsiți

**Tabelul Apă-Canal Sibiu**

| Parametru în PDF | Unitate în PDF | Prezent în (din 10) |
|---|---|---|
| Bacterii coliforme, Escherichia coli, enterococi intestinali | ufc/100ml | 10 |
| Turbiditate | UNT | 10 |
| pH, cu temperatura de măsurare | unități pH, (°C) | 10 |
| Conductivitate electrică la 20 °C | µS/cm | 10 |
| Amoniu, azotați, nitriți, clor liber | mg/l | 10 |
| Prag de miros | - | 10 |
| Microorganisme la 22 °C și la 37 °C | ufc/ml | 9 (lipsesc la cișmea) |
| Culoare | mgPt/l | 9 (lipsește la cișmea) |
| Prag de gust | - | 9 (lipsește la cișmea) |
| Clostridium perfringens | ufc/100ml | 7 (lipsește la cele 3 din jud. Brașov) |
| Aluminiu | μg/l | 4 |
| Indice de permanganat | mgO2/l | 4 |
| Cloruri | mg/l | 3 |
| Fier total, sulfați | μg/l, respectiv mg/l | 2 |

**Tabelul CRSP Cluj-Napoca**

- În ambele buletine: pesticide total, benzo(a)piren, hidrocarburi policiclice aromatice,
  tetracloretenă, tricloretenă, suma lor, 1,2-dicloretan, trihalometani total, benzen, mercur,
  uraniu, sodiu, sumă PFAS, bisfenol A, nonilfenol.
- Doar la Str. Lungă: seleniu, arsen, nichel, cadmiu, crom, plumb, cupru, mangan, bor, stibiu,
  fluoruri, clorit, clorat, carbon organic total.
- Unități: μg/l, mg/l și ng/l (nonilfenol).

## Problemele găsite și tratarea propusă

Propunerile de mai jos nu sunt decizii. Devin reguli doar după ce le confirmi.

### Citirea valorilor

| Problemă | Exemplu | Propunere |
|---|---|---|
| Valori sub limita de cuantificare | `<0,065`, `<LOQ`, `<LOQs` | Se salvează textul original, un marcaj „sub limita de cuantificare” și, dacă există, numărul. Nu se transformă în 0. |
| Două semne diferite pentru „mai mic” | `<` în primul tabel, `˂` (U+02C2) în al doilea | Se normalizează la citire. |
| Virgula e separator zecimal | `6,349` și `<5,000` mg/l | Nu se interpretează niciodată ca mii. |
| Valori text | `niciun gust anormal`, `-` | Se salvează ca text. `-` înseamnă fără valoare, nu 0. |
| Două numere într-o celulă | pH `7,2 (24,8)` | Al doilea e temperatura de măsurare și se salvează separat. |
| Diacritice și simboluri amestecate | `ţ`/`ț`, `ş`/`ș`, `µ`/`μ` | Se normalizează înainte de căutarea în dicționar. |
| Unități scrise diferit | `µS/ cm`, `mgPt /l`, `300ng/l` | Se normalizează prin dicționarul comun (D-004). |
| Denumiri diferite | „Determinare Clostridium” (2025), „Numărarea Clostridium” (2026); PDF „azotați”, lege „nitrați” | Dicționarul ține sinonimele. O denumire necunoscută se raportează, nu se ghicește și nu se ignoră. |
| Numărul rândului nu e stabil | clorul liber e 11, 12, 13, 14 sau 15 | Parametrul se identifică după denumire, niciodată după număr. |
| Celule pe mai multe rânduri | turbiditate, culoare, gust | Textul se citește în ordinea din document. Sortarea după poziție a PDFBox și `pdftotext -layout` amestecă celulele. |

### Valorile limită

- **Limite text:** turbiditatea, culoarea, gustul, mirosul și numărul de microorganisme au limite ca
  „acceptabilă pentru consumatori”. Aplicația nu poate calcula o depășire pentru ele. Exemplu:
  turbiditatea de 2,78 UNT din Str. Șaguna, 2025.
- **Limite cu două capete:** clorul liber (0,1–0,5) și pH-ul (6,5–9,5) pot fi depășite și în jos.
- **Plumb:** PDF-ul arată 10 μg/l. Legea cere 5 μg/l din 1 ianuarie 2026 cel puțin la punctul de
  furnizare al distribuției casnice (anexa 1, tabelul B, nota 6). Probele din 2026 se
  compară cu 5 μg/l (Q-022; D-015, propusă).
- **Răspunsul la Q-020** (D-013): limitele din dicționar au perioadă de valabilitate și
  articol de lege, iar proba se compară cu limita valabilă la data prelevării. Limita tipărită în
  buletin se păstrează doar ca informație.

### Identificarea buletinului și a punctului

- **Un buletin poate fi republicat.** Str. Lungă are proba din 10.03.2026, dar PDF-ul a fost creat
  pe 17.12.2026; la Avrig, proba e din 09.06.2026 și PDF-ul din aceeași zi, 17.12.2026. Ambele
  conțin tabelul de la Cluj, deci probabil au fost refăcute când au venit acele rezultate.
  Propunere: buletinul se identifică prin punct și data prelevării, iar SHA-256 arată dacă
  s-a schimbat conținutul. Aceeași probă republicată se completează, nu se dublează.
- **Data din URL nu e data prelevării.** Diferența ajunge la 9 luni. Pentru „date vechi” contează
  doar data din PDF.
- **Numele fișierului nu e de încredere:** `Jud.-Braov-com.-Recea-loc.-Ssciori.pdf`. Punctul se ia
  din titlul PDF-ului, iar secțiunea paginii se folosește la verificare.
- **Titlul nu are format fix:** județul apare la început, la final sau deloc, iar separatorul e uneori
  punct (`com. Recea. loc. Săsciori`).
- **Același punct poate avea două linkuri:** „Str. Șaguna” (2025) și „Str. Andrei Șaguna” (2026) au
  același titlu în PDF, deci sunt același punct cu două buletine (Q-021; D-014).
- **O notă contrazice tabelul:** la Avrig, nota spune că toți trihalometanii sunt sub limita de
  cuantificare, dar totalul e 59,69 μg/l. Se salvează valoarea din tabel; notele nu se interpretează.

### Istoricul

Pagina are, cu o excepție sigură (Șaguna), câte un link pentru fiecare punct. Când apare un buletin
nou, cel vechi dispare probabil din pagină. **Istoricul se adună deci doar de la primul import, iar
fiecare săptămână fără import în producție poate pierde definitiv buletine.** Importul programat
trebuie să ruleze în producție cât mai devreme, chiar înaintea graficului și a hărții.

Concluzia vine dintr-o singură vizită pe pagină. O confirmă sau o infirmă următoarele vizite.

### Vechimea

8 din cele 123 de buletine sunt încărcate în 2025, deci au peste un an, deși legea cere rezultate de
cel mult un an. Statusul „date vechi” va fi folosit din prima zi. Pragul rămâne de stabilit la Q-006.

## Ce nu a fost verificat

- Conținutul celorlalte 113 buletine. Pot exista scanări, alte tabele sau alți parametri.
- Ce se întâmplă pe site când un buletin e înlocuit.
- Textul HG 971/2023: portalul legislativ a refuzat descărcarea (răspuns 429).

## Cum s-a făcut analiza

Text extras cu PDFBox 3.0.8 (`export:text`), aplicație rulată separat, fără dependență în proiect.
Fiecare pagină a fost transformată în imagine și comparată cu textul. Toate cele 212 rânduri au
valoarea lângă parametrul ei. Nu există cod de import în acest pas.
