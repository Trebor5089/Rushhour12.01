# Rush Hour – Java projekt

## 1. A projektről

Ez a projekt egy Java nyelven készült, konzolos Rush Hour logikai játék. A játék célja, hogy a piros céljárművet az akadályozó járművek megfelelő mozgatásával kijuttassuk a tábláról.

A programban a játékos egy mesterséges intelligencia ellen játszhat, különböző nehézségi szinteken.

## 2. Főbb funkciók

- Véletlenszerű pályagenerálás.
- Három mesterségesintelligencia-nehezségi szint:
    - Könnyű
    - Közepes
    - Nehéz
- A nehézségi szinttől függő pályakomplexitás.
- Két külön játéktábla használata a verseny során.
- Játékosprofil mentése és betöltése.
- Oktatóanyag új játékosok számára.
- Játékállás mentése és folytatása.
- Eredmények és ranglista kezelése.
- Korábbi győzelmek adatbázisban történő tárolása.

## 3. Felhasznált technológiák

- Java 21
- Maven
- JUnit 5
- Mockito
- SQLite
- JaCoCo
- Checkstyle
- Logback

## 4. A program futtatásához szükséges környezet

A program futtatásához az alábbiak szükségesek:

- Java Development Kit (JDK) 21
- Maven
- A projekt forráskódja vagy az elkészített JAR-fájl

## 5. A projekt fordítása és tesztelése

A projekt gyökérkönyvtárában az alábbi Maven-parancsok használhatók.

A projekt fordítása, tesztelése és ellenőrzése:

```bash
mvn clean verify
```

A parancs lefuttatja a teszteket, a lefedettségvizsgálatot és a beállított kódellenőrzéseket is.

## 6. A program indítása

A projekt IntelliJ IDEA fejlesztőkörnyezetből a `Main` osztály futtatásával indítható.

Az elkészített JAR-fájl parancssorból történő indításához:

```bash
java -jar target/ELKESZULT_JAR_NEVE.jar
```

A pontos fájlnevet a Maven által létrehozott JAR-fájl neve alapján kell megadni.

## 7. Adatok és mentések

A program a játékosprofilokat, a tutorial teljesítését, a játékállásokat és a ranglistát külön fájlokban, illetve adatbázisban tárolja.

A mentések és az adatbázis a program `data` könyvtárában találhatók.

A ranglista a játékosok győzelmeinek száma alapján rendeződik.

## 8. Tesztelés

A projekt automatikus egységteszteket tartalmaz. A tesztek a játék logikáját, a pályagenerálást, a játékállapotok kezelését, az adatmentést és a ranglista működését ellenőrzik.

A tesztek futtatása:

```bash
mvn test
```

A JaCoCo lefedettségi jelentés a következő helyen található:

```text
target/site/jacoco/index.html
```

## 9. Készítette

- Név: Bartha Róbert
- Neptun Kód: X086OH
- Tantárgy: ProgTech
- Intézmény: Nyíregházi Egyetem
- Készítés éve: 2026
