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