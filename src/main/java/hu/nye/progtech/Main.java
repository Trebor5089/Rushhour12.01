
package hu.nye.progtech;

import hu.nye.progtech.logic.AIDifficulty;
import hu.nye.progtech.logic.BoardGenerator;
import hu.nye.progtech.logic.BoardLoader;
import hu.nye.progtech.logic.CompetitionGame;
import hu.nye.progtech.logic.GameController;
import hu.nye.progtech.logic.Tutorial;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Player;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    private static final Path PALYA_FAJL = Path.of(
            "data",
            "palya.txt"
    );

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("=== RUSH HOUR JÁTÉK ===");

        String jatekosNev = jatekosNevBekerese(scanner);

        Tutorial tutorial = new Tutorial();
        tutorial.indit(scanner);

        AIDifficulty nehezseg = nehezsegValasztasa(scanner);

        Board alapTabla = palyaBetoltese();

        Player emberiJatekos = new Player(jatekosNev, false);
        Player gepiJatekos = new Player("Gép", true);

        CompetitionGame jatek = new CompetitionGame(
                alapTabla,
                emberiJatekos,
                gepiJatekos,
                nehezseg
        );

        // Ugyanazt a Scanner példányt használjuk az egész játék során.
        GameController vezerlo = new GameController(jatek, scanner);

        vezerlo.indit();
    }

    private static Board palyaBetoltese() {

        BoardLoader betolto = new BoardLoader();

        try {
            Board tabla = betolto.betolt(PALYA_FAJL);

            System.out.println(
                    "A pálya sikeresen betöltve a következő fájlból: "
                            + PALYA_FAJL
            );

            return tabla;

        } catch (IOException | IllegalArgumentException hiba) {

            System.out.println(
                    "Nem sikerült betölteni a pályát: "
                            + hiba.getMessage()
            );

            System.out.println(
                    "Alapértelmezett pálya generálása..."
            );

            BoardGenerator generalo = new BoardGenerator();

            return generalo.general(6, 12, 12);
        }
    }

    private static String jatekosNevBekerese(Scanner scanner) {

        while (true) {
            System.out.print("Add meg a játékosnevedet: ");

            String nev = scanner.nextLine().trim();

            if (!nev.isEmpty()) {
                System.out.println("Üdvözöllek, " + nev + "!");
                return nev;
            }

            System.out.println("A név nem lehet üres! Próbáld újra.\n");
        }
    }

    private static AIDifficulty nehezsegValasztasa(Scanner scanner) {

        while (true) {
            System.out.println("=== GÉP NEHÉZSÉGÉNEK KIVÁLASZTÁSA ===");
            System.out.println("1 - Könnyű");
            System.out.println("2 - Közepes");
            System.out.println("3 - Nehéz");
            System.out.print("Választás: ");

            String valasztas = scanner.nextLine().trim();

            switch (valasztas) {
                case "1":
                    System.out.println("Könnyű nehézség kiválasztva.");
                    return AIDifficulty.KONNYU;

                case "2":
                    System.out.println("Közepes nehézség kiválasztva.");
                    return AIDifficulty.KOZEPES;

                case "3":
                    System.out.println("Nehéz nehézség kiválasztva.");
                    return AIDifficulty.NEHEZ;

                default:
                    System.out.println("Érvénytelen választás! Próbáld újra.\n");
            }
        }
    }
}
