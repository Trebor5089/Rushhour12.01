Markdown
# Rush Hour – Java projekt

## 1. A projektről

Ez a projekt egy Java nyelven készült, konzolos Rush Hour logikai játék. A játék célja, hogy a piros céljárművet az akadályozó járművek megfelelő mozgatásával kijuttassuk a tábla jobb oldalán található kijáraton.

A programban a játékos egy mesterséges intelligencia ellen versenyezhet, különböző nehézségi szinteken.

## 2. Főbb funkciók

- Véletlenszerű, garantáltan megoldható pályagenerálás.
- Három mesterségesintelligencia-nehézségi szint:
  - Könnyű
  - Közepes
  - Nehéz
- A nehézségi szinttől függő pályakomplexitás.
- Két külön játéktábla használata a verseny során (emberi játékos és AI ellenfél).
- Betű-szám alapú koordinátamegjelenítés (`a, b, c...` oszlopok, `1..N` sorok).
- Rugalmas lépésbevitel: járműazonosító + eltolás (pl. `2`, `-1`) vagy célkoordináta (pl. `f3`, `c4`).
- Játékosprofil mentése és betöltése.
- Interaktív oktatóanyag (tutorial) új játékosok számára.
- Játékállás mentése és folytatása.
- Eredmények és Top 10 ranglista kezelése SQLite adatbázisban.

## 3. Felhasznált technológiák

- Java 21
- Maven
- JUnit 5
- Mockito
- SQLite (JDBC)
- JaCoCo
- Checkstyle
- SLF4J + Logback

## 4. A program futtatásához szükséges környezet

A program fordításához és futtatásához az alábbiak szükségesek:

- Java Development Kit (JDK) 21
- Apache Maven
- A projekt forráskódja

## 5. A projekt fordítása és tesztelése

A projekt gyökérkönyvtárában az alábbi Maven-parancsok használhatók.

A projekt fordítása, tesztelése, kódstílus-ellenőrzése és a lefedettségi riport generálása:

```bash
mvn clean verify jacoco:report
A parancs lefuttatja az egységteszteket, a Checkstyle ellenőrzést és elkészíti a JaCoCo kódlefedettségi jelentést.

6. A program indítása
A projekt IntelliJ IDEA fejlesztőkörnyezetből a hu.nye.progtech.Main osztály futtatásával indítható.

Parancssorból történő fordítás és indítás Maven segítségével:

Bash
mvn compile exec:java -Dexec.mainClass="hu.nye.progtech.Main"
(Amennyiben a mvn package paranccsal JAR-fájl készül, az a target/ mappában jön létre, és a java -jar target/<fajlnev>.jar paranccsal indítható.)

7. Játékvezérlés
A játék során a tábla oszlopai betűkkel (a–l), sorai számokkal (1–6) jelennek meg. Lépéshez először a mozgatni kívánt jármű azonosítóját kell megadni, majd az elmozdulást:

Eltolással: pozitív vagy negatív egész szám (pl. 2 jobbra/lefelé, -1 balra/felfelé).

Célkoordinátával: oszlopbetű és sorszám megadásával (pl. f3 vagy c4).

Menüparancsok játék közben:

M – Játékállás mentése és folytatás

F – Mentés és visszatérés a főmenübe

0 – Visszatérés a főmenübe mentés nélkül

8. Adatok, mentések és naplózás
Adatok és mentések (data/ mappa): A program a játékosprofilt (profil.txt), a tutorial teljesítését (tutorial.txt), a félbehagyott játékállást (mentes.txt) és a ranglista SQLite adatbázisát (rushhour.db) a data könyvtárban tárolja.

Naplózás (logs/ mappa): A program futása közbeni események az SLF4J és Logback segítségével a logs/rushhour.log fájlba kerülnek naplózásra.

9. Tesztelés és kódlefedettség
A projekt automatikus JUnit 5 egységteszteket tartalmaz (többek között Given-When-Then elnevezési konvencióval), amelyek ellenőrzik a modellosztályokat, a lépésvalidációt, a koordináta-értelmezést, a pályagenerálást, a mentést és a ranglistát.

Csak a tesztek futtatása:

Bash
mvn test
A JaCoCo lefedettségi jelentés megnyitható böngészőben a következő útvonalon:

Plaintext
target/site/jacoco/index.html
10. Készítette
Név: Bartha Róbert

Neptun-kód: X086OH

Tantárgy: Programozási technológiák (ProgTech)

Intézmény: Nyíregyházi Egyetem

Készítés éve: 2026