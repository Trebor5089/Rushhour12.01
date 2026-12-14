package hu.nye.progtech.logic;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleColor;
import hu.nye.progtech.model.VehicleOrientation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Tutorial {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(Tutorial.class);

    private final BoardPrinter megjelenito;
    private final MoveValidator ellenorzo;

    public Tutorial() {
        this.megjelenito = new BoardPrinter();
        this.ellenorzo = new MoveValidator();
    }

    public void indit(Scanner scanner) {

        if (scanner == null) {
            throw new IllegalArgumentException(
                    "A bemenet nem lehet null!"
            );
        }

        LOGGER.info("Tutorial elindítva.");

        System.out.println();
        System.out.println("==================================");
        System.out.println("       RUSH HOUR TUTORIAL");
        System.out.println("==================================");

        System.out.println();
        System.out.println("Üdvözöllek a Rush Hour játékban!");
        System.out.println("Ebben a rövid bemutatóban megismerheted");
        System.out.println("a járművek mozgatásának alapjait.");

        System.out.println();
        System.out.println("A JÁTÉK SZABÁLYAI:");
        System.out.println("- A járművek csak a saját tengelyük mentén mozoghatnak.");
        System.out.println("- A vízszintes járművek oldalirányban mozognak.");
        System.out.println("- A függőleges járművek fel és le mozoghatnak.");
        System.out.println("- A járművek nem ugorhatnak át egymáson.");
        System.out.println("- Egy lépésben több mezőt is mozgathatsz.");
        System.out.println("- A cél az A jelű piros autó kijuttatása.");

        System.out.println();
        System.out.println("A negatív elmozdulás balra vagy felfelé,");
        System.out.println("a pozitív elmozdulás jobbra vagy lefelé mozgat.");
        System.out.println();
        System.out.println("Nyomj ENTER-t a tutorial pálya megtekintéséhez!");

        if (!scanner.hasNextLine()) {
            return;
        }
        scanner.nextLine();

        Board tabla = tutorialTablaLetrehozasa();

        System.out.println();
        System.out.println("=== A TUTORIAL PÁLYA ===");
        megjelenito.megjelenit(tabla);

        System.out.println();
        System.out.println("FIGYELD MEG!");
        System.out.println("Az A jelű piros autó a 3. sorban található.");
        System.out.println("A B jelű kék jármű akadályozza a kijáratát.");
        System.out.println();
        System.out.println("A feladatod: mozgasd a B jelű járművet");
        System.out.println("egy mezővel felfelé.");
        System.out.println();
        System.out.println("Ehhez a következő adatokat kell megadnod:");
        System.out.println("Jármű azonosítója: B");
        System.out.println("Elmozdulás: -1");

        while (true) {

            System.out.println();
            System.out.print("Mozgatandó jármű azonosítója: ");

            if (!scanner.hasNextLine()) {
                return;
            }

            String azonosito = scanner.nextLine().trim();

            if (azonosito.isEmpty()) {
                System.out.println(
                        "Nem adtál meg járműazonosítót! Írd be: B"
                );
                continue;
            }

            if (!azonosito.equalsIgnoreCase("B")) {
                System.out.println(
                        "Most a B járművet kell mozgatnod!"
                );
                continue;
            }

            System.out.print("Elmozdulás: ");

            if (!scanner.hasNextLine()) {
                return;
            }

            String eltoltasSzoveg = scanner.nextLine().trim();

            int eltoltas;

            try {
                eltoltas = Integer.parseInt(eltoltasSzoveg);
            } catch (NumberFormatException hiba) {
                System.out.println(
                        "Hibás számot adtál meg! Az elmozdulás legyen -1."
                );
                continue;
            }

            if (eltoltas != -1) {
                System.out.println(
                        "Most a B járművet kell egy mezővel felfelé mozgatnod!"
                );
                continue;
            }

            Move lepes = new Move(azonosito, eltoltas);

            if (!ellenorzo.ervenyes(tabla, lepes)) {
                System.out.println("Ez a lépés nem érvényes!");
                continue;
            }

            tabla = tabla.mozgat(lepes);

            System.out.println();
            System.out.println("Sikeres lépés! A B jármű elmozdult.");
            megjelenito.megjelenit(tabla);

            break;
        }

        System.out.println();
        System.out.println("=== GRATULÁLOK! ===");
        System.out.println("Sikeresen elvégezted az első lépésedet!");
        System.out.println("Most már tudod, hogyan kell megadni egy");
        System.out.println("jármű azonosítóját és az elmozdulás mértékét.");

        System.out.println();
        System.out.println("A valódi játékban az A autót kell kijuttatnod");
        System.out.println("a tábla jobb oldalán található kijáraton.");
        System.out.println();
        System.out.println("Nyomj ENTER-t a rendes játék indításához!");

        if (!scanner.hasNextLine()) {
            return;
        }
        scanner.nextLine();

        LOGGER.info("Tutorial sikeresen befejezve.");
    }

    private Board tutorialTablaLetrehozasa() {

        List<Vehicle> jarmuvek = new ArrayList<>();

        jarmuvek.add(new Vehicle(
                "A",
                VehicleColor.PIROS,
                2,
                VehicleOrientation.VIZSZINTES,
                new Position(2, 0)
        ));

        jarmuvek.add(new Vehicle(
                "B",
                VehicleColor.KEK,
                2,
                VehicleOrientation.FUGGOLEGES,
                new Position(1, 3)
        ));

        jarmuvek.add(new Vehicle(
                "C",
                VehicleColor.ZOLD,
                3,
                VehicleOrientation.VIZSZINTES,
                new Position(4, 2)
        ));

        jarmuvek.add(new Vehicle(
                "D",
                VehicleColor.SARGA,
                2,
                VehicleOrientation.FUGGOLEGES,
                new Position(0, 7)
        ));

        return new Board(6, 8, jarmuvek);
    }
}