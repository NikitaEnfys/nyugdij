# Product specification

## 1. Cél

A **Nyugdíj** egy személyes Android-app, amely egy helyen segít várni és megtervezni a nyugdíjas éveket. Nem közösségi alkalmazás, nincs szüksége regisztrációra, és a lehető legtöbb funkció helyben, a telefonon működik.

## 2. Alapelv

Az alkalmazás legyen:

- egyszerű és gyorsan érthető;
- nagy, jól olvasható kezelőfelülettel használható;
- személyes és vizuális;
- offline-first;
- egyszerű APK-ként telepíthető;
- később bővíthető anélkül, hogy az első verzióhoz backend kellene.

## 3. Fő navigáció

Az első verzióban öt fő rész:

1. **Kezdőlap**
2. **Motorostúrák**
3. **Projektek**
4. **Bakancslista**
5. **Beállítások**

Mobilon az első négy fő funkció alsó navigációs sávból legyen elérhető. A Beállítások kerülhet a kezdőlap felső sarkába.

---

# 4. Kezdőlap

## Nyugdíj-visszaszámláló

A fő képernyő legfontosabb eleme.

Megjelenítendő:

- céldátum;
- hátralévő napok;
- opcionálisan év / hónap / nap bontás;
- vizuális progress indicator;
- rövid személyes üzenet.

A nyugdíj dátuma a Beállításokban legyen módosítható.

## Napi kép

Az appba előre betöltött, válogatott képek közül minden naptári naphoz tartozzon egy kép.

Első verzió:

- a képek az APK részei lehetnek;
- ugyanazon a napon mindig ugyanaz a kép jelenjen meg;
- a képre koppintva teljes képernyős nézet nyíljon;
- opcionálisan lehet képhez rövid felirat.

Későbbi lehetőség:

- saját képek importálása a telefon galériájából;
- kedvencek;
- több kép egy napra.

---

# 5. Motorostúra-tervező

Ez lesz az alkalmazás legösszetettebb modulja.

## Túra adatai

Egy túra tartalmazhatja:

- cím;
- leírás;
- kezdő- és záródátum;
- indulási hely;
- végcél;
- állapot: ötlet / tervezés alatt / kész / teljesítve;
- jegyzetek.

## Útvonal

A felhasználó térképen tudjon:

- indulási pontot megadni;
- célt megadni;
- köztes megállókat hozzáadni;
- megállók sorrendjét módosítani;
- útvonalat megjeleníteni;
- teljes távolságot látni.

Vizuális cél:

- az útvonal térképen vonalként jelenjen meg;
- legyen opcionális animáció, amely végigfut az útvonalon.

## Benzinköltség

Túránként megadható:

- motor átlagfogyasztása (l/100 km);
- üzemanyag ára;
- teljes út hossza.

Számítás:

```
szükséges üzemanyag = távolság / 100 × fogyasztás
becsült költség = szükséges üzemanyag × literár
```

A felhasználó kézzel is felülírhatja az értékeket.

## Megállók

Minden megálló lehet például:

- látnivaló;
- program;
- étkezés;
- benzinkút;
- szállás;
- egyéb.

Egy megállóhoz:

- név;
- kategória;
- cím / térképpont;
- dátum és idő opcionálisan;
- költség;
- link;
- telefonszám;
- jegyzet;
- teljesítve jelölés.

## Szállások

A túrán belül külön is áttekinthetők legyenek:

- szállás neve;
- helyszín;
- érkezés / távozás;
- ár;
- foglalási azonosító;
- kapcsolat;
- link;
- jegyzet.

Első verzióban nincs szükség közvetlen Booking/Airbnb integrációra.

---

# 6. Projektek

A nyugdíjas évek során megvalósítandó projektekhez.

## Projekt mezők

- cím;
- leírás;
- kategória;
- prioritás;
- állapot;
- tervezett kezdés;
- opcionális céldátum;
- becsült költség;
- tényleges költség;
- jegyzet.

## Projektállapotok

- Ötlet
- Tervezés
- Folyamatban
- Szünetel
- Kész

## Feladatok

Egy projekthez több checklist elem tartozhat:

- feladat neve;
- kész / nincs kész;
- opcionális jegyzet.

---

# 7. Bakancslista

Általános célok és élmények gyűjtése.

Példák:

- hely, ahová el szeretne jutni;
- motoros útvonal;
- étel, amit ki szeretne próbálni;
- esemény;
- hobbi;
- készség;
- személyes cél.

## Mezők

- cím;
- leírás;
- kategória;
- opcionális hely;
- prioritás;
- kép;
- teljesítve;
- teljesítés dátuma;
- jegyzet.

## Nézetek

- aktív célok;
- teljesített célok;
- kategória szerinti szűrés.

---

# 8. Beállítások

Első verzió:

- nyugdíj dátuma;
- név / megszólítás;
- alapértelmezett motor fogyasztása;
- alapértelmezett üzemanyagár;
- pénznem;
- mértékegység;
- sötét / világos / rendszer téma.

Később:

- adatmentés fájlba;
- visszaállítás;
- képek importálása.

---

# 9. Offline működés

Offline elérhető legyen:

- visszaszámláló;
- napi képek;
- projektek;
- bakancslista;
- korábban elmentett túraadatok;
- költségszámítás.

Internet szükséges lehet:

- új térképcsempékhez;
- útvonaltervezéshez;
- helykereséshez.

A mentett adatok internet nélkül is megmaradnak.

---

# 10. MVP

Az első működő APK akkor tekinthető MVP-nek, ha:

- megadható és megjelenik a nyugdíj dátuma;
- működik a visszaszámlálás;
- van napi kép;
- létrehozható, szerkeszthető és törölhető projekt;
- létrehozható és kipipálható bakancslista-elem;
- létrehozható motorostúra;
- a túrához megállók adhatók;
- működik a benzinköltség-számítás;
- a túra térképen megjeleníthető;
- minden fontos adat megmarad app-újraindítás után.

A fejlesztést ebben a sorrendben érdemes felépíteni.
