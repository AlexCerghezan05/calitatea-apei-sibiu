# CONTEXT — calitatea-apei-sibiu vocabulary

<!-- graffino-agentic:begin v1 -->
> The approved terms for this project. Use each term exactly as defined, in the part
> of speech given. Never swap in a synonym; never use a word on an _Avoid_ line.
<!-- graffino-agentic:end -->

## Date și sursă

**buletin** (substantiv) — documentul PDF publicat de Apă-Canal Sibiu cu rezultatele
unei probe: punct de prelevare, dată, parametri, valori. Sursa fiecărei valori.
_Avoid:_ raport, fișă.

**punct de prelevare** (substantiv) — locul (adresă sau instalație) unde s-a luat proba.
Aparține unei localități.
_Avoid:_ stație, senzor, locație.

**localitate** (substantiv) — orașul sau comuna pentru care aplicația arată calitatea
apei; are o pagină proprie și unul sau mai multe puncte de prelevare.
_Avoid:_ oraș (pentru toate), zonă.

**parametru** (substantiv) — o mărime măsurată, cu denumirea și unitatea din dicționarul
comun de parametri.
_Avoid:_ indicator, analit.

**valoare limită** (substantiv) — limita admisă pentru un parametru de OG 7/2023
(aprobată prin Legea 96/2024).
_Avoid:_ prag, normă.

**depășire** (substantiv) — o valoare dintr-un buletin aflată în afara valorii limită a
parametrului ei. Diferența dintre o depășire singulară și una repetată: Q-006.
_Avoid:_ alertă, alarmă.

**monitorizare operațională** (substantiv) — secțiunea site-ului Apă-Canal Sibiu din care
importăm buletinele, și buletinele publicate acolo.
_Avoid:_ monitorizare (fără calificativ).

## Status

**bun** (adjectiv, status) — statusul unei localități sau al unui punct de prelevare al
cărui ultim buletin nu e mai vechi decât pragul de vechime și respectă regula pentru
depășiri (ambele: Q-006).
_Avoid:_ OK, sigur, potabil (ca status).

**date vechi** (substantiv, status) — statusul unei localități sau al unui punct de
prelevare al cărui ultim buletin e mai vechi decât pragul de vechime (Q-006). Nu înseamnă
„bun”.
_Avoid:_ expirat, inactiv.

**prag de vechime** (substantiv) — vârsta peste care ultimul buletin dă statusul „date
vechi”. Valoarea: Q-006. „Prag” se folosește doar aici, nu pentru valoarea limită.

## Roluri și alerte

**vizitator** (substantiv) — oricine folosește aplicația fără cont.
_Avoid:_ guest, anonim.

**abonat** (substantiv) — utilizatorul care s-a abonat la alerte pe email.
_Avoid:_ client, membru.

**admin** (substantiv) — utilizatorul care administrează aplicația.
_Avoid:_ administrator, operator.

**alertă** (substantiv) — emailul trimis unui abonat despre calitatea apei. Când se
trimite nu e stabilit încă.
_Avoid:_ notificare, avertizare.
